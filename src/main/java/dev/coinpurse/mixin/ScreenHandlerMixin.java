package dev.coinpurse.mixin;

import dev.coinpurse.CoinSlot;
import dev.coinpurse.CoinWallet;
import dev.coinpurse.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles clicks on the wallet (the server decides everything, the client just waits for updates):
 *  - left click with coins on the cursor: puts them all in;
 *  - left click with an empty cursor: takes out a stack (up to 64);
 *  - right click: takes out exactly one coin (repeat to keep adding to the cursor stack);
 *  - Shift+click on the slot: moves a stack straight into the inventory;
 *  - Shift+click on coins in the inventory: moves them into the wallet.
 */
@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerMixin {
	@Shadow
	protected abstract boolean insertItem(ItemStack stack, int startIndex, int endIndex, boolean fromLast);

	@Inject(method = "onSlotClick", at = @At("HEAD"), cancellable = true)
	private void coinpurse$onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player, CallbackInfo ci) {
		ScreenHandler self = (ScreenHandler) (Object) this;
		if (!(self instanceof PlayerScreenHandler)) {
			return;
		}
		if (slotIndex < 0 || slotIndex >= self.slots.size()) {
			return;
		}

		Slot slot = self.slots.get(slotIndex);

		if (slot instanceof CoinSlot) {
			// Every action on the wallet slot is handled here; vanilla logic is cancelled.
			ci.cancel();
			if (!(player instanceof ServerPlayerEntity serverPlayer)) {
				return;
			}
			int pool = CoinWallet.get(serverPlayer);

			if (actionType == SlotActionType.PICKUP) {
				ItemStack cursor = self.getCursorStack();
				if (button == 1) {
					// Right click: take exactly one coin; repeated clicks keep adding to the cursor stack.
					if (pool <= 0) {
						return;
					}
					if (cursor.isEmpty()) {
						self.setCursorStack(new ItemStack(ModItems.COIN, 1));
					} else if (CoinSlot.isPlainCoin(cursor) && cursor.getCount() < cursor.getMaxCount()) {
						cursor.increment(1);
						self.setCursorStack(cursor);
					} else {
						return;
					}
					CoinWallet.set(serverPlayer, pool - 1);
				} else if (cursor.isEmpty()) {
					// Left click with an empty cursor: take a full stack (up to 64).
					if (pool <= 0) {
						return;
					}
					int take = Math.min(pool, CoinWallet.STACK);
					CoinWallet.set(serverPlayer, pool - take);
					self.setCursorStack(new ItemStack(ModItems.COIN, take));
				} else if (CoinSlot.isPlainCoin(cursor)) {
					// Left click with coins on the cursor: put them all in.
					int give = Math.min(cursor.getCount(), CoinWallet.MAX - pool);
					if (give <= 0) {
						return;
					}
					CoinWallet.set(serverPlayer, pool + give);
					cursor.decrement(give);
					self.setCursorStack(cursor.isEmpty() ? ItemStack.EMPTY : cursor);
				}
			} else if (actionType == SlotActionType.QUICK_MOVE) {
				if (pool <= 0) {
					return;
				}
				int take = Math.min(pool, CoinWallet.STACK);
				ItemStack out = new ItemStack(ModItems.COIN, take);
				this.insertItem(out, 9, 45, false);
				int moved = take - out.getCount();
				if (moved > 0) {
					CoinWallet.set(serverPlayer, pool - moved);
				}
			}
			return;
		}

		// Shift+click on coins in the main inventory or hotbar: move them into the wallet.
		if (actionType == SlotActionType.QUICK_MOVE
			&& slotIndex >= 9 && slotIndex < 45
			&& !player.isCreative()
			&& self.slots.get(self.slots.size() - 1) instanceof CoinSlot) {
			ItemStack stack = slot.getStack();
			if (!CoinSlot.isPlainCoin(stack)) {
				return;
			}
			ci.cancel();
			if (!(player instanceof ServerPlayerEntity serverPlayer)) {
				return;
			}
			int moved = CoinWallet.add(serverPlayer, stack.getCount());
			if (moved > 0) {
				stack.decrement(moved);
				if (stack.isEmpty()) {
					slot.setStack(ItemStack.EMPTY);
				} else {
					slot.markDirty();
				}
			}
		}
	}
}
