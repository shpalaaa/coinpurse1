package dev.coinpurse.client.trade;

import net.minecraft.client.gui.DrawContext;

/** Colors and drawing helpers for the trade menus (dark wood, gold lines and parchment text). */
final class TradeUi {
	static final int GOLD_LINE = 0xFF8C6A35;
	static final int DARK_EDGE = 0xFF0F0A06;
	static final int BOX_BACKGROUND = 0xFF241A12;
	static final int ROW_SELECTED = 0xFF4A3520;
	static final int ROW_HOVER = 0xFF352619;

	static final int TEXT = 0xFFE8D9B5;
	static final int GOLD = 0xFFE0B04F;
	static final int DIM = 0xFF9C8A68;
	static final int RED = 0xFFD65A4A;

	private TradeUi() {
	}

	/** A separate framed box: dark outer edge, thin gold line, dark wood inside. */
	static void box(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, DARK_EDGE);
		context.fill(x + 1, y + 1, x + width - 1, y + height - 1, GOLD_LINE);
		context.fill(x + 2, y + 2, x + width - 2, y + height - 2, BOX_BACKGROUND);
	}

	/** A thin horizontal gold divider line. */
	static void divider(DrawContext context, int x, int y, int width) {
		context.fill(x, y, x + width, y + 1, GOLD_LINE);
	}

	/** Vanilla-style item slot frame; (slotX, slotY) is the top-left corner of the 16x16 item area. */
	static void slotFrame(DrawContext context, int slotX, int slotY) {
		context.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, 0xFF373737);
		context.fill(slotX, slotY, slotX + 17, slotY + 17, 0xFFFFFFFF);
		context.fill(slotX, slotY, slotX + 16, slotY + 16, 0xFF8B8B8B);
	}
}
