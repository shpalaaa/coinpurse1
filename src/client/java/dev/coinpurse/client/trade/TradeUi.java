package dev.coinpurse.client.trade;

import dev.coinpurse.CoinPurse;
import dev.coinpurse.trade.TradeThemes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Text colors and sprite drawing for the trade menus. The look of the boxes, slots and rows comes from PNG
 * sprites of the chosen theme: assets/coinpurse/textures/gui/sprites/trade/&lt;theme&gt;/
 */
final class TradeUi {
	static final int TEXT = 0xFFE8D9B5;
	static final int GOLD = 0xFFE0B04F;
	static final int DIM = 0xFF9C8A68;
	static final int RED = 0xFFD65A4A;

	private TradeUi() {
	}

	private static Identifier sprite(int theme, String name) {
		return Identifier.of(CoinPurse.MOD_ID, "trade/" + TradeThemes.id(theme) + "/" + name);
	}

	/** A separate framed box (nine-slice sprite, stretches to any size). */
	static void box(DrawContext context, int theme, int x, int y, int width, int height) {
		context.drawGuiTexture(sprite(theme, "box"), x, y, width, height);
	}

	/** A thin horizontal divider line. */
	static void divider(DrawContext context, int theme, int x, int y, int width) {
		context.drawGuiTexture(sprite(theme, "divider"), x, y, width, 1);
	}

	/** Item slot frame; (slotX, slotY) is the top-left corner of the 16x16 item area. */
	static void slotFrame(DrawContext context, int theme, int slotX, int slotY) {
		context.drawGuiTexture(sprite(theme, "slot"), slotX - 1, slotY - 1, 18, 18);
	}

	static void rowSelected(DrawContext context, int theme, int x, int y, int width, int height) {
		context.drawGuiTexture(sprite(theme, "row_selected"), x, y, width, height);
	}

	static void rowHover(DrawContext context, int theme, int x, int y, int width, int height) {
		context.drawGuiTexture(sprite(theme, "row_hover"), x, y, width, height);
	}
}
