package dev.coinpurse;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/**
 * Слот-кошелёк. Для ванильной логики он всегда пустой и в него ничего нельзя положить/взять:
 * все клики по нему обрабатывает ScreenHandlerMixin, а реальное число монет лежит в CoinWallet.
 * Так ванильные действия (перетаскивание, горячие клавиши, двойной клик) не могут сломать счёт.
 */
public class CoinSlot extends Slot {
	/** Позиция слота в окне инвентаря (над слотом левой руки). */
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

	/** Обычная монета без переименований и прочих изменений. */
	public static boolean isPlainCoin(ItemStack stack) {
		return stack.isOf(ModItems.COIN) && stack.getComponentChanges().isEmpty();
	}
}
