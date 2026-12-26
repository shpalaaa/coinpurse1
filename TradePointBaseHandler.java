package dev.coinpurse.trade;

import dev.coinpurse.CoinWallet;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Common part of the seller and buyer menus. The goods live in the trader's inventory (synced through slots);
 * prices and earnings are synced through a property delegate (each int is split into two 16-bit halves,
 * because the vanilla property packet carries only 16 bits per value).
 */
public abstract class TradePointBaseHandler extends ScreenHandler {
	private static final int DATA_SIZE = TradeConfig.GOODS * 2 + 3;
	private static final int THEME_INDEX = TradeConfig.GOODS * 2 + 2;

	/** The trader; null on the client side. */
	protected final TradePointEntity entity;
	protected final SimpleInventory stock;
	private final PropertyDelegate data;

	protected TradePointBaseHandler(ScreenHandlerType<?> type, int syncId, TradePointEntity entity) {
		super(type, syncId);
		this.entity = entity;
		this.stock = entity != null ? entity.getStock() : new SimpleInventory(TradeConfig.GOODS);
		this.data = entity != null ? serverDelegate(entity) : new ArrayPropertyDelegate(DATA_SIZE);
		this.addProperties(this.data);
	}

	private static PropertyDelegate serverDelegate(TradePointEntity entity) {
		return new PropertyDelegate() {
			@Override
			public int get(int index) {
				if (index < TradeConfig.GOODS * 2) {
					int packed = entity.getPrice(index / 2) + 1;
					return (index % 2 == 0) ? (packed & 0xFFFF) : (packed >>> 16);
				}
				if (index == THEME_INDEX) {
					return entity.getTheme();
				}
				int earned = entity.getEarnings();
				return index == TradeConfig.GOODS * 2 ? (earned & 0xFFFF) : (earned >>> 16);
			}

			@Override
			public void set(int index, int value) {
			}

			@Override
			public int size() {
				return DATA_SIZE;
			}
		};
	}

	/** Opens the right menu: the owner gets the seller menu, everybody else the buyer menu. */
	public static void open(ServerPlayerEntity player, TradePointEntity entity) {
		boolean owner = player.getUuid().equals(entity.getOwnerId());
		Text title = entity.getCustomName() != null
			? entity.getCustomName()
			: Text.translatable("gui.coinpurse.tp.default_title");
		player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
			(syncId, inventory, p) -> owner
				? new SellerHandler(syncId, inventory, entity)
				: new BuyerHandler(syncId, inventory, entity),
			title
		));
	}

	public SimpleInventory getStock() {
		return stock;
	}

	/** Price of one item in the given cell, or -1 when it is not for sale. */
	public int getPrice(int cell) {
		int low = data.get(cell * 2) & 0xFFFF;
		int high = data.get(cell * 2 + 1) & 0xFFFF;
		return ((high << 16) | low) - 1;
	}

	public int getEarnings() {
		int low = data.get(TradeConfig.GOODS * 2) & 0xFFFF;
		int high = data.get(TradeConfig.GOODS * 2 + 1) & 0xFFFF;
		return (high << 16) | low;
	}

	/** Index of the menu theme chosen by the owner (see TradeThemes). */
	public int getTheme() {
		return data.get(THEME_INDEX);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return entity == null
			|| (!entity.isRemoved() && entity.isAlive() && player.squaredDistanceTo(entity) < 64.0);
	}

	/** Handles an action sent by the client. Runs on the server. */
	public abstract void handleAction(ServerPlayerEntity player, int action, int index, int value);

	/** Gives items to the player, splitting into stacks; whatever does not fit is dropped. */
	protected static void give(ServerPlayerEntity player, ItemStack stack) {
		while (!stack.isEmpty()) {
			int amount = Math.min(stack.getCount(), Math.max(1, stack.getMaxCount()));
			player.getInventory().offerOrDrop(stack.split(amount));
		}
	}

	protected static void say(ServerPlayerEntity player, Text text) {
		player.sendMessage(text, true);
	}

	/** Shared helper for the coin amount of the client side wallet. */
	public static int clientCoins() {
		return CoinWallet.getClient();
	}
}
