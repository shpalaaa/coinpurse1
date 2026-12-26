package dev.coinpurse.client.board;

import dev.coinpurse.CoinPurse;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Colors and sprite drawing for the bulletin board menu (sprites: assets/coinpurse/textures/gui/sprites/board/). */
final class BoardUi {
	static final int TEXT = 0xFFE8D9B5;
	static final int GOLD = 0xFFE0B04F;
	static final int DIM = 0xFF9C8A68;
	static final int RED = 0xFFD65A4A;
	static final int GREEN = 0xFF8FBF6A;

	private BoardUi() {
	}

	private static Identifier sprite(String name) {
		return Identifier.of(CoinPurse.MOD_ID, "board/" + name);
	}

	/** Frame (nine-slice, any size): the whole window and the inner boxes. */
	static void box(DrawContext context, int x, int y, int width, int height) {
		context.drawGuiTexture(sprite("box"), x, y, width, height);
	}

	static void row(DrawContext context, int x, int y, int width, int height, boolean hovered) {
		context.drawGuiTexture(sprite(hovered ? "row_hover" : "row"), x, y, width, height);
	}

	static void titleRow(DrawContext context, int x, int y, int width, int height) {
		context.drawGuiTexture(sprite("row_title"), x, y, width, height);
	}

	/** Slot frame; (slotX, slotY) is the top-left corner of the 16x16 item area. */
	static void slotFrame(DrawContext context, int slotX, int slotY) {
		context.drawGuiTexture(sprite("slot"), slotX - 1, slotY - 1, 18, 18);
	}
}
