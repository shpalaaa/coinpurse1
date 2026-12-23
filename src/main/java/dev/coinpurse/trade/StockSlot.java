package dev.coinpurse.trade;

import dev.coinpurse.ModItems;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/** Seller-side slot holding one goods cell. Coins cannot be sold. */
public class StockSlot extends Slot {
	public StockSlot(Inventory inventory, int index, int x, int y) {
		super(inventory, index, x, y);
	}

	@Override
	public boolean canInsert(ItemStack stack) {
		return !stack.isOf(ModItems.COIN);
	}
}
