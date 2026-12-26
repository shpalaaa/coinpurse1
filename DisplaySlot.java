package dev.coinpurse.trade;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/** Buyer-side slot: only used so the server syncs the goods to the client. It is never shown or clickable. */
public class DisplaySlot extends Slot {
	public DisplaySlot(Inventory inventory, int index) {
		super(inventory, index, -1000, -1000);
	}

	@Override
	public boolean canInsert(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canTakeItems(PlayerEntity player) {
		return false;
	}

	@Override
	public boolean isEnabled() {
		return false;
	}
}
