package dev.coinpurse.client.mixin;

import dev.coinpurse.CoinSlot;
import dev.coinpurse.CoinWallet;
import dev.coinpurse.ModItems;
import java.text.NumberFormat;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Рисует рамку и монету в слоте-кошельке и подсказку с количеством монет. */
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
	@Shadow
	protected Slot focusedSlot;

	@Inject(method = "drawSlot", at = @At("HEAD"))
	private void coinpurse$drawWalletSlot(DrawContext context, Slot slot, CallbackInfo ci) {
		if (!(slot instanceof CoinSlot)) {
			return;
		}
		int x = slot.x;
		int y = slot.y;
		// Рамка слота в стиле ванильных: тёмный верх/лево, светлый низ/право, серая середина.
		context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
		context.fill(x, y, x + 17, y + 17, 0xFFFFFFFF);
		context.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
		if (CoinWallet.getClient() > 0) {
			context.drawItem(new ItemStack(ModItems.COIN), x, y);
		}
	}

	@Inject(method = "drawMouseoverTooltip", at = @At("HEAD"), cancellable = true)
	private void coinpurse$walletTooltip(DrawContext context, int x, int y, CallbackInfo ci) {
		if (!(this.focusedSlot instanceof CoinSlot)) {
			return;
		}
		String amount = NumberFormat.getIntegerInstance().format(CoinWallet.getClient());
		List<Text> lines = List.of(
			Text.translatable("gui.coinpurse.wallet").formatted(Formatting.GOLD),
			Text.translatable("gui.coinpurse.amount", amount).formatted(Formatting.GRAY),
			Text.translatable("gui.coinpurse.hint1").formatted(Formatting.DARK_GRAY),
			Text.translatable("gui.coinpurse.hint2").formatted(Formatting.DARK_GRAY)
		);
		context.drawTooltip(MinecraftClient.getInstance().textRenderer, lines, x, y);
		ci.cancel();
	}
}
