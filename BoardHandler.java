package dev.coinpurse.board;

import dev.coinpurse.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Menu of the bulletin board. It always holds the reward staging slots and the player's inventory
 * (needed on the "create ad" page); on the other pages the slots are simply hidden.
 */
public class BoardHandler extends ScreenHandler {
	private static final int PLAYER_SLOTS = 36;

	/** The board (null on the client side). */
	private final BulletinBoardBlockEntity board;
	private final SimpleInventory staging = new SimpleInventory(BoardConfig.REWARD_SLOTS);

	// Client side state, filled from BoardStatePayload.
	private List<AdView> ads = new ArrayList<>();
	private boolean canDelete;
	private boolean slotsVisible;

	/** Client-side constructor. */
	public BoardHandler(int syncId, PlayerInventory playerInventory) {
		this(syncId, playerInventory, null);
	}

	public BoardHandler(int syncId, PlayerInventory playerInventory, BulletinBoardBlockEntity board) {
		super(ModMenus.BOARD, syncId);
		this.board = board;

		for (int i = 0; i < BoardConfig.REWARD_SLOTS; i++) {
			this.addSlot(new BoardSlot(this, staging, i, BoardLayout.STAGING_X + i * 18, BoardLayout.STAGING_Y));
		}
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new BoardSlot(
					this, playerInventory, 9 + row * 9 + col, BoardLayout.INV_X + col * 18, BoardLayout.INV_Y + row * 18
				));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new BoardSlot(this, playerInventory, col, BoardLayout.INV_X + col * 18, BoardLayout.HOTBAR_Y));
		}
	}

	public BulletinBoardBlockEntity getBoard() {
		return board;
	}

	public SimpleInventory getStaging() {
		return staging;
	}

	public boolean areSlotsVisible() {
		return slotsVisible;
	}

	public void setSlotsVisible(boolean visible) {
		this.slotsVisible = visible;
	}

	public void setView(boolean canDelete, List<AdView> ads) {
		this.canDelete = canDelete;
		this.ads = new ArrayList<>(ads);
	}

	public boolean canDelete() {
		return canDelete;
	}

	/** The ad in the given row as seen by this player (an empty view if there is none). */
	public AdView ad(int row) {
		return (row >= 0 && row < ads.size()) ? ads.get(row) : AdView.EMPTY;
	}

	public boolean stagingHasCoin() {
		for (int i = 0; i < staging.size(); i++) {
			if (dev.coinpurse.CoinSlot.isPlainCoin(staging.getStack(i))) {
				return true;
			}
		}
		return false;
	}

	/** Handles an action sent by the client. Runs on the server. */
	public void handleAction(ServerPlayerEntity player, int action, int row, String title, String text) {
		if (board == null || row < 0 || row >= BoardConfig.ROWS) {
			return;
		}
		switch (action) {
			case BoardConfig.ACTION_CREATE -> board.create(player, row, title, text, staging);
			case BoardConfig.ACTION_ACCEPT -> board.accept(player, row);
			case BoardConfig.ACTION_CANCEL -> board.cancel(player, row);
			case BoardConfig.ACTION_CONFIRM -> board.confirm(player, row);
			case BoardConfig.ACTION_CLAIM -> board.claim(player, row);
			case BoardConfig.ACTION_DELETE -> board.delete(player, row);
			default -> {
			}
		}
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasStack()) {
			ItemStack original = slot.getStack();
			result = original.copy();
			if (slotIndex < BoardConfig.REWARD_SLOTS) {
				if (!this.insertItem(original, BoardConfig.REWARD_SLOTS, BoardConfig.REWARD_SLOTS + PLAYER_SLOTS, true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.insertItem(original, 0, BoardConfig.REWARD_SLOTS, false)) {
				return ItemStack.EMPTY;
			}
			if (original.isEmpty()) {
				slot.setStack(ItemStack.EMPTY);
			} else {
				slot.markDirty();
			}
		}
		return result;
	}

	@Override
	public void onClosed(PlayerEntity player) {
		super.onClosed(player);
		// Whatever was put into the reward slots but not used for an ad goes back to the player.
		this.dropInventory(player, staging);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return board == null
			|| (!board.isRemoved() && player.squaredDistanceTo(Vec3d.ofCenter(board.getPos())) <= 64.0);
	}
}
