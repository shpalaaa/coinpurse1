package dev.coinpurse.board;

import net.minecraft.inventory.Inventory;
import net.minecraft.screen.slot.Slot;

/** A slot of the board menu that is only shown (and clickable) on the "create ad" page. */
public class BoardSlot extends Slot {
	private final BoardHandler owner;

	public BoardSlot(BoardHandler owner, Inventory inventory, int index, int x, int y) {
		super(inventory, index, x, y);
		this.owner = owner;
	}

	@Override
	public boolean isEnabled() {
		return owner.areSlotsVisible();
	}
}
