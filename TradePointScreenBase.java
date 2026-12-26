package dev.coinpurse.client.trade;

import dev.coinpurse.trade.TradeConfig;
import dev.coinpurse.trade.TradeLayout;
import dev.coinpurse.trade.TradePointBaseHandler;
import java.text.NumberFormat;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Drawing shared by the seller and buyer screens. There is no big window: the goods column is drawn on the
 * left and the picture / price boxes float separately on the right, like in the Skyrim barter menu.
 */
public abstract class TradePointScreenBase<T extends TradePointBaseHandler> extends HandledScreen<T> {
	/** Selected goods cell, or -1. */
	protected int selected = -1;

	protected TradePointScreenBase(T handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = TradeLayout.WIDTH;
		this.backgroundHeight = TradeLayout.HEIGHT;
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		// Title and labels are drawn in drawBackground.
	}

	/** Menu theme chosen by the owner of the trade point. */
	protected int theme() {
		return this.handler.getTheme();
	}

	/** Height of the left goods column. The buyer menu adds a coins section under the list. */
	protected int listPanelHeight() {
		return TradeLayout.LIST_PANEL_H;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		// Trade point name floats at the top center.
		context.drawCenteredTextWithShadow(
			this.textRenderer, this.title, this.x + this.backgroundWidth / 2, this.y + 4, TradeUi.GOLD
		);
		// Left column with the goods.
		TradeUi.box(context, theme(), this.x + TradeLayout.LIST_X, this.y + TradeLayout.LIST_PANEL_Y, TradeLayout.LIST_W, listPanelHeight());
		drawContent(context, mouseX, mouseY);
	}

	protected abstract void drawContent(DrawContext context, int mouseX, int mouseY);

	/** Row under the mouse (0-based), or -1 when the mouse is not over the goods list. */
	protected int rowAt(double mouseX, double mouseY) {
		double relX = mouseX - this.x;
		double relY = mouseY - this.y;
		if (relX < TradeLayout.ROWS_X || relX >= TradeLayout.ROWS_X + TradeLayout.ROW_W) {
			return -1;
		}
		if (relY < TradeLayout.ROWS_Y || relY >= TradeLayout.ROWS_Y + TradeConfig.GOODS * TradeLayout.ROW_H) {
			return -1;
		}
		return (int) ((relY - TradeLayout.ROWS_Y) / TradeLayout.ROW_H);
	}

	protected void drawRowBackground(DrawContext context, int row, boolean isSelected, int mouseX, int mouseY) {
		int left = this.x + TradeLayout.ROWS_X;
		int top = this.y + TradeLayout.rowY(row);
		if (isSelected) {
			TradeUi.rowSelected(context, theme(), left, top, TradeLayout.ROW_W, TradeLayout.ROW_H);
		} else if (rowAt(mouseX, mouseY) == row) {
			TradeUi.rowHover(context, theme(), left, top, TradeLayout.ROW_W, TradeLayout.ROW_H);
		}
	}

	/** Item name, stock count and price on one row of the list. */
	protected void drawRowText(DrawContext context, int row, ItemStack stack, int price) {
		int textX = this.x + TradeLayout.ROWS_X + 24;
		int top = this.y + TradeLayout.rowY(row);

		String count = "\u00D7" + stack.getCount();
		int countWidth = this.textRenderer.getWidth(count);
		String name = this.textRenderer.trimToWidth(stack.getName().getString(), TradeLayout.ROW_W - 24 - countWidth - 6);
		context.drawText(this.textRenderer, name, textX, top + 2, TradeUi.TEXT, false);
		context.drawText(
			this.textRenderer, count, this.x + TradeLayout.ROWS_X + TradeLayout.ROW_W - 3 - countWidth, top + 2, TradeUi.DIM, false
		);

		Text priceText;
		int color = TradeUi.GOLD;
		if (price < 0) {
			priceText = Text.translatable("gui.coinpurse.tp.not_set");
			color = TradeUi.RED;
		} else if (price == 0) {
			priceText = Text.translatable("gui.coinpurse.tp.price_free");
		} else {
			priceText = Text.translatable("gui.coinpurse.tp.row_price", number(price));
		}
		context.drawText(this.textRenderer, priceText, textX, top + 11, color, false);
	}

	/** The enlarged item picture in its own box on the right. */
	protected void drawBigItem(DrawContext context, ItemStack stack) {
		int boxX = this.x + TradeLayout.PICTURE_X;
		int boxY = this.y + TradeLayout.PICTURE_Y;
		TradeUi.box(context, theme(), boxX, boxY, TradeLayout.PICTURE_SIZE, TradeLayout.PICTURE_SIZE);
		if (stack.isEmpty()) {
			return;
		}
		MatrixStack matrices = context.getMatrices();
		matrices.push();
		matrices.translate(boxX + 4, boxY + 4, 0);
		matrices.scale(4.0F, 4.0F, 1.0F);
		context.drawItem(stack, 0, 0);
		matrices.pop();
	}

	protected void drawCentered(DrawContext context, Text text, int centerX, int y, int color) {
		context.drawCenteredTextWithShadow(this.textRenderer, text, centerX, y, color);
	}

	protected ItemStack selectedStack() {
		return this.selected >= 0 ? this.handler.getStock().getStack(this.selected) : ItemStack.EMPTY;
	}

	protected static String number(int value) {
		return NumberFormat.getIntegerInstance().format(value);
	}
}
