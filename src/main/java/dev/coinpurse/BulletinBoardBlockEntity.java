package dev.coinpurse.board;

import dev.coinpurse.CoinSlot;
import dev.coinpurse.ModBlocks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * The ads of one bulletin board. A reward is taken from the author when the ad is created and kept here
 * until the task is confirmed, so a finished task can always be paid.
 */
public class BulletinBoardBlockEntity extends BlockEntity implements NamedScreenHandlerFactory {
	private static final int COMPOUND_TYPE = 10;

	private final Ad[] ads = new Ad[BoardConfig.ROWS];

	/** One ad on the board. */
	public static final class Ad {
		String title = "";
		String text = "";
		UUID poster;
		String posterName = "";
		UUID acceptor;
		String acceptorName = "";
		int state = BoardConfig.STATE_OPEN;
		final DefaultedList<ItemStack> reward = DefaultedList.ofSize(BoardConfig.REWARD_SLOTS, ItemStack.EMPTY);

		void write(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
			nbt.putString("Title", title);
			nbt.putString("Text", text);
			if (poster != null) {
				nbt.putUuid("Poster", poster);
			}
			nbt.putString("PosterName", posterName);
			if (acceptor != null) {
				nbt.putUuid("Acceptor", acceptor);
			}
			nbt.putString("AcceptorName", acceptorName);
			nbt.putInt("State", state);
			NbtCompound rewardTag = new NbtCompound();
			Inventories.writeNbt(rewardTag, reward, lookup);
			nbt.put("Reward", rewardTag);
		}

		static Ad read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
			Ad ad = new Ad();
			ad.title = nbt.getString("Title");
			ad.text = nbt.getString("Text");
			if (nbt.containsUuid("Poster")) {
				ad.poster = nbt.getUuid("Poster");
			}
			ad.posterName = nbt.getString("PosterName");
			if (nbt.containsUuid("Acceptor")) {
				ad.acceptor = nbt.getUuid("Acceptor");
			}
			ad.acceptorName = nbt.getString("AcceptorName");
			ad.state = nbt.getInt("State");
			Inventories.readNbt(nbt.getCompound("Reward"), ad.reward, lookup);
			return ad;
		}
	}

	public BulletinBoardBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.BULLETIN_BOARD_ENTITY, pos, state);
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable("block.coinpurse.bulletin_board");
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new BoardHandler(syncId, playerInventory, this);
	}

	// ------------------------------------------------------------------ persistence

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.writeNbt(nbt, registryLookup);
		NbtList list = new NbtList();
		for (int row = 0; row < ads.length; row++) {
			if (ads[row] != null) {
				NbtCompound tag = new NbtCompound();
				tag.putInt("Row", row);
				ads[row].write(tag, registryLookup);
				list.add(tag);
			}
		}
		nbt.put("Ads", list);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.readNbt(nbt, registryLookup);
		Arrays.fill(ads, null);
		NbtList list = nbt.getList("Ads", COMPOUND_TYPE);
		for (int i = 0; i < list.size(); i++) {
			NbtCompound tag = list.getCompound(i);
			int row = tag.getInt("Row");
			if (row >= 0 && row < ads.length) {
				ads[row] = Ad.read(tag, registryLookup);
			}
		}
	}

	// ------------------------------------------------------------------ views and syncing

	public BoardStatePayload buildPayload(ServerPlayerEntity viewer) {
		List<AdView> views = new ArrayList<>();
		for (Ad ad : ads) {
			if (ad == null) {
				views.add(AdView.EMPTY);
				continue;
			}
			boolean mine = viewer.getUuid().equals(ad.poster);
			boolean acceptedByMe = viewer.getUuid().equals(ad.acceptor);
			List<ItemStack> reward = new ArrayList<>();
			for (ItemStack stack : ad.reward) {
				if (!stack.isEmpty()) {
					reward.add(stack.copy());
				}
			}
			views.add(new AdView(true, ad.state, ad.title, ad.text, ad.posterName, ad.acceptorName, mine, acceptedByMe, reward));
		}
		return new BoardStatePayload(viewer.hasPermissionLevel(BoardConfig.DELETE_PERMISSION_LEVEL), views);
	}

	public void sendStateTo(ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, buildPayload(player));
	}

	/** Re-sends the board to everybody who currently has this board open. */
	private void changed() {
		this.markDirty();
		if (this.world == null || this.world.getServer() == null) {
			return;
		}
		for (ServerPlayerEntity player : this.world.getServer().getPlayerManager().getPlayerList()) {
			if (player.currentScreenHandler instanceof BoardHandler handler && handler.getBoard() == this) {
				sendStateTo(player);
			}
		}
	}

	// ------------------------------------------------------------------ actions

	private static void say(ServerPlayerEntity player, String key, Object... args) {
		player.sendMessage(Text.translatable(key, args), true);
	}

	private static String clean(String raw, int maxLength, boolean allowNewLines) {
		StringBuilder builder = new StringBuilder();
		for (char c : raw.toCharArray()) {
			if (c == '\u00A7') {
				continue;
			}
			if (c == '\n' && allowNewLines) {
				builder.append(c);
			} else if (c >= ' ') {
				builder.append(c);
			}
		}
		String result = builder.toString().trim();
		return result.length() > maxLength ? result.substring(0, maxLength).trim() : result;
	}

	private static void give(ServerPlayerEntity player, DefaultedList<ItemStack> reward) {
		for (ItemStack stack : reward) {
			if (!stack.isEmpty()) {
				player.getInventory().offerOrDrop(stack.copy());
			}
		}
	}

	private Ad adAt(int row) {
		return (row >= 0 && row < ads.length) ? ads[row] : null;
	}

	private ServerPlayerEntity findPlayer(UUID id) {
		MinecraftServer server = this.world != null ? this.world.getServer() : null;
		return (server != null && id != null) ? server.getPlayerManager().getPlayer(id) : null;
	}

	public void create(ServerPlayerEntity player, int row, String rawTitle, String rawText, SimpleInventory staging) {
		if (row < 0 || row >= ads.length || ads[row] != null) {
			say(player, "message.coinpurse.board.row_taken");
			return;
		}
		String title = clean(rawTitle, BoardConfig.MAX_TITLE, false);
		String text = clean(rawText, BoardConfig.MAX_TEXT, true);
		if (title.isEmpty() || text.isEmpty()) {
			say(player, "message.coinpurse.board.bad_text");
			return;
		}
		int mine = 0;
		for (Ad other : ads) {
			if (other != null && player.getUuid().equals(other.poster)) {
				mine++;
			}
		}
		if (mine >= BoardConfig.MAX_ADS_PER_PLAYER) {
			say(player, "message.coinpurse.board.limit", BoardConfig.MAX_ADS_PER_PLAYER);
			return;
		}
		// The reward may be anything, but it must contain at least one coin.
		boolean hasCoin = false;
		for (int i = 0; i < staging.size(); i++) {
			if (CoinSlot.isPlainCoin(staging.getStack(i))) {
				hasCoin = true;
			}
		}
		if (!hasCoin) {
			say(player, "message.coinpurse.board.need_coin");
			return;
		}

		Ad ad = new Ad();
		ad.title = title;
		ad.text = text;
		ad.poster = player.getUuid();
		ad.posterName = player.getName().getString();
		for (int i = 0; i < staging.size() && i < ad.reward.size(); i++) {
			ad.reward.set(i, staging.removeStack(i));
		}
		ads[row] = ad;
		changed();
		say(player, "message.coinpurse.board.created");
	}

	public void accept(ServerPlayerEntity player, int row) {
		Ad ad = adAt(row);
		if (ad == null || ad.state != BoardConfig.STATE_OPEN) {
			say(player, "message.coinpurse.board.gone");
			return;
		}
		if (player.getUuid().equals(ad.poster)) {
			say(player, "message.coinpurse.board.own_ad");
			return;
		}
		ad.state = BoardConfig.STATE_ACCEPTED;
		ad.acceptor = player.getUuid();
		ad.acceptorName = player.getName().getString();
		changed();
		say(player, "message.coinpurse.board.accepted", ad.title);
		ServerPlayerEntity poster = findPlayer(ad.poster);
		if (poster != null) {
			poster.sendMessage(Text.translatable("message.coinpurse.board.poster_accepted", ad.acceptorName, ad.title), false);
		}
	}

	/** Only the executor can cancel a task; the author cannot. */
	public void cancel(ServerPlayerEntity player, int row) {
		Ad ad = adAt(row);
		if (ad == null || ad.state != BoardConfig.STATE_ACCEPTED || !player.getUuid().equals(ad.acceptor)) {
			say(player, "message.coinpurse.board.gone");
			return;
		}
		String executor = ad.acceptorName;
		ad.state = BoardConfig.STATE_OPEN;
		ad.acceptor = null;
		ad.acceptorName = "";
		changed();
		say(player, "message.coinpurse.board.cancelled", ad.title);
		ServerPlayerEntity poster = findPlayer(ad.poster);
		if (poster != null) {
			poster.sendMessage(Text.translatable("message.coinpurse.board.poster_cancelled", executor, ad.title), false);
		}
	}

	/** The author confirms that the task is done: the reward goes to the executor. */
	public void confirm(ServerPlayerEntity player, int row) {
		Ad ad = adAt(row);
		if (ad == null || ad.state != BoardConfig.STATE_ACCEPTED || !player.getUuid().equals(ad.poster)) {
			say(player, "message.coinpurse.board.gone");
			return;
		}
		ServerPlayerEntity executor = findPlayer(ad.acceptor);
		if (executor != null) {
			give(executor, ad.reward);
			executor.sendMessage(Text.translatable("message.coinpurse.board.reward_received", ad.title), false);
			ads[row] = null;
			say(player, "message.coinpurse.board.confirmed");
		} else {
			// The executor is offline: the reward waits on the board until he claims it.
			ad.state = BoardConfig.STATE_COMPLETED;
			say(player, "message.coinpurse.board.confirmed_waiting", ad.acceptorName);
		}
		changed();
	}

	public void claim(ServerPlayerEntity player, int row) {
		Ad ad = adAt(row);
		if (ad == null || ad.state != BoardConfig.STATE_COMPLETED || !player.getUuid().equals(ad.acceptor)) {
			say(player, "message.coinpurse.board.gone");
			return;
		}
		give(player, ad.reward);
		ads[row] = null;
		changed();
		say(player, "message.coinpurse.board.claimed");
	}

	/** Administrators can delete any ad; the reward goes to the administrator, who can hand it back. */
	public void delete(ServerPlayerEntity player, int row) {
		if (!player.hasPermissionLevel(BoardConfig.DELETE_PERMISSION_LEVEL)) {
			return;
		}
		Ad ad = adAt(row);
		if (ad == null) {
			return;
		}
		give(player, ad.reward);
		ads[row] = null;
		changed();
		say(player, "message.coinpurse.board.deleted");
	}

	/** Called when the board block is broken: all escrowed rewards drop on the ground. */
	public void dropRewards() {
		if (this.world == null || this.world.isClient) {
			return;
		}
		World level = this.world;
		for (Ad ad : ads) {
			if (ad == null) {
				continue;
			}
			for (ItemStack stack : ad.reward) {
				if (!stack.isEmpty()) {
					ItemScatterer.spawn(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
				}
			}
		}
		Arrays.fill(ads, null);
	}
}
