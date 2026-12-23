package dev.coinpurse;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/**
 * Wallet slot. To vanilla logic it is always empty and nothing can be inserted or taken:
 * all clicks on it are handled by ScreenHandlerMixin, and the real coin count lives in CoinWallet.
 * This way vanilla actions (dragging, hotkeys, double click) cannot corrupt the count.
 */
public class CoinSlot extends Slot {
	/** Slot position in the inventory screen (above the off-hand slot). */
	public static final int X = 77;
	public static final int Y = 44;

	public CoinSlot() {
		super(new SimpleInventory(1), 0, X, Y);
	}

	@Override
	public boolean canInsert(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canTakeItems(PlayerEntity player) {
		return false;
	}

	/** A plain coin with no renaming or other component changes. */
	public static boolean isPlainCoin(ItemStack stack) {
		return stack.isOf(ModItems.COIN) && stack.getComponentChanges().isEmpty();
	}
}
