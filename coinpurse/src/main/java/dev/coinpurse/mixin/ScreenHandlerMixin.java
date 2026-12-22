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
 * Обработка кликов по кошельку (всё решает сервер, клиент просто ждёт обновления):
 *  - клик по слоту с монетами на курсоре: ЛКМ кладёт все, ПКМ кладёт одну;
 *  - клик по слоту пустой рукой: ЛКМ достаёт стак (до 64), ПКМ достаёт половину стака;
 *  - Shift+клик по слоту: достаёт стак сразу в инвентарь;
 *  - Shift+клик по монетам в инвентаре: кладёт их в кошелёк.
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
			// Любое действие со слотом-кошельком обрабатываем сами, ванильную логику отменяем.
			ci.cancel();
			if (!(player instanceof ServerPlayerEntity serverPlayer)) {
				return;
			}
			int pool = CoinWallet.get(serverPlayer);

			if (actionType == SlotActionType.PICKUP) {
				ItemStack cursor = self.getCursorStack();
				if (cursor.isEmpty()) {
					if (pool <= 0) {
						return;
					}
					int stackSize = Math.min(pool, CoinWallet.STACK);
					int take = button == 0 ? stackSize : (stackSize + 1) / 2;
					CoinWallet.set(serverPlayer, pool - take);
					self.setCursorStack(new ItemStack(ModItems.COIN, take));
				} else if (CoinSlot.isPlainCoin(cursor)) {
					int give = button == 0 ? cursor.getCount() : 1;
					give = Math.min(give, CoinWallet.MAX - pool);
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

		// Shift+клик по монетам в основном инвентаре или хотбаре: кладём в кошелёк.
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
