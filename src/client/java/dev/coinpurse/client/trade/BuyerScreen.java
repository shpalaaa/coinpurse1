package dev.coinpurse.client.trade;

import dev.coinpurse.CoinWallet;
import dev.coinpurse.trade.BuyerHandler;
import dev.coinpurse.trade.TradeActionPayload;
import dev.coinpurse.trade.TradeConfig;
import dev.coinpurse.trade.TradeLayout;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Customer menu. Left: the goods column with the customer's coins at the bottom.
 * Right: separate boxes with the picture, the price and the buy buttons (1 / 16 / 32 / 64).
 */
public class BuyerScreen extends TradePointScreenBase<BuyerHandler> {
	private static final int BUTTON_GAP = 4;
	private static final int BUTTON_W = (TradeLayout.CONTENT_W - BUTTON_GAP) / 2;
	private static final int BUTTON_H = 20;
	private static final int BUTTONS_Y = 148;
	private static final int PRICE_BOX_Y = 118;

	private final ButtonWidget[] buyButtons = new ButtonWidget[TradeConfig.BUY_AMOUNTS.length];

	public BuyerScreen(BuyerHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		// The buyer menu is shorter than the seller menu (no hotbar), so it is centered on its own height.
		this.backgroundHeight = 200;
	}

	@Override
	protected int listPanelHeight() {
		return TradeLayout.LIST_PANEL_H + TradeLayout.COINS_SECTION_H;
	}

	@Override
	protected void init() {
		super.init();
		int left = this.x + TradeLayout.CONTENT_X;
		for (int i = 0; i < TradeConfig.BUY_AMOUNTS.length; i++) {
			int amount = TradeConfig.BUY_AMOUNTS[i];
			int buttonX = left + (i % 2) * (BUTTON_W + BUTTON_GAP);
			int buttonY = this.y + BUTTONS_Y + (i / 2) * (BUTTON_H + BUTTON_GAP);
			this.buyButtons[i] = this.addDrawableChild(
				ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.buy", amount), button -> buy(amount))
					.dimensions(buttonX, buttonY, BUTTON_W, BUTTON_H)
					.build()
			);
		}
	}

	/** Cells that are actually for sale (an item is present and a price is set), in display order. */
	private List<Integer> forSale() {
		List<Integer> cells = new ArrayList<>();
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			if (!this.handler.getStock().getStack(i).isEmpty() && this.handler.getPrice(i) >= 0) {
				cells.add(i);
			}
		}
		return cells;
	}

	private void buy(int amount) {
		if (this.selected >= 0) {
			ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_BUY, this.selected, amount));
		}
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		if (this.selected >= 0 && !forSale().contains(this.selected)) {
			this.selected = -1;
		}
		ItemStack stack = selectedStack();
		int price = this.selected >= 0 ? this.handler.getPrice(this.selected) : -1;
		for (int i = 0; i < this.buyButtons.length; i++) {
			int amount = TradeConfig.BUY_AMOUNTS[i];
			boolean affordable = price >= 0 && (long) price * amount <= CoinWallet.getClient();
			this.buyButtons[i].active = this.selected >= 0 && !stack.isEmpty() && stack.getCount() >= amount && affordable;
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0) {
			int row = rowAt(mouseX, mouseY);
			if (row >= 0) {
				List<Integer> cells = forSale();
				if (row < cells.size()) {
					this.selected = cells.get(row);
				}
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void drawContent(DrawContext context, int mouseX, int mouseY) {
		// Goods list.
		List<Integer> cells = forSale();
		for (int row = 0; row < cells.size(); row++) {
			int cell = cells.get(row);
			ItemStack stack = this.handler.getStock().getStack(cell);
			drawRowBackground(context, row, cell == this.selected, mouseX, mouseY);
			TradeUi.slotFrame(context, theme(), this.x + TradeLayout.SLOT_X, this.y + TradeLayout.slotY(row));
			context.drawItem(stack, this.x + TradeLayout.SLOT_X, this.y + TradeLayout.slotY(row));
			drawRowText(context, row, stack, this.handler.getPrice(cell));
		}
		if (cells.isEmpty()) {
			drawCentered(
				context,
				Text.translatable("gui.coinpurse.tp.empty_shop"),
				this.x + TradeLayout.LIST_X + TradeLayout.LIST_W / 2,
				this.y + TradeLayout.ROWS_Y + 60,
				TradeUi.DIM
			);
		}

		// The customer's coins: a section at the bottom of the left column.
		int sectionTop = this.y + TradeLayout.LIST_PANEL_Y + TradeLayout.LIST_PANEL_H;
		TradeUi.divider(context, theme(), this.x + TradeLayout.LIST_X + 2, sectionTop, TradeLayout.LIST_W - 4);
		context.drawText(
			this.textRenderer,
			Text.translatable("gui.coinpurse.tp.your_coins", number(CoinWallet.getClient())),
			this.x + TradeLayout.ROWS_X + 2,
			sectionTop + 10,
			TradeUi.GOLD,
			false
		);

		// Right side: picture, name, stock, price.
		int centerX = this.x + TradeLayout.RIGHT_CENTER;
		ItemStack selectedStack = selectedStack();
		drawBigItem(context, selectedStack);
		if (selectedStack.isEmpty()) {
			drawCentered(context, Text.translatable("gui.coinpurse.tp.nothing_selected"), centerX, this.y + 104, TradeUi.DIM);
			return;
		}
		drawCentered(context, selectedStack.getName(), centerX, this.y + 94, TradeUi.TEXT);
		drawCentered(
			context, Text.translatable("gui.coinpurse.tp.stock", selectedStack.getCount()), centerX, this.y + 105, TradeUi.DIM
		);

		int price = this.handler.getPrice(this.selected);
		TradeUi.box(context, theme(), this.x + TradeLayout.CONTENT_X, this.y + PRICE_BOX_Y, TradeLayout.CONTENT_W, 22);
		Text priceText = price == 0
			? Text.translatable("gui.coinpurse.tp.price_free")
			: Text.translatable("gui.coinpurse.tp.price", number(price));
		drawCentered(context, priceText, centerX, this.y + PRICE_BOX_Y + 7, TradeUi.GOLD);
	}
}
