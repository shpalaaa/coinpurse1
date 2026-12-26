package dev.coinpurse.client.trade;

import dev.coinpurse.trade.SellerHandler;
import dev.coinpurse.trade.TradeActionPayload;
import dev.coinpurse.trade.TradeConfig;
import dev.coinpurse.trade.TradeLayout;
import dev.coinpurse.trade.TradeThemes;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Owner menu. Left: the goods column (drag items in from the hotbar below). Right: separate boxes with the
 * picture, the price field, the collected earnings and the remove button.
 */
public class SellerScreen extends TradePointScreenBase<SellerHandler> {
	private static final int PRICE_FIELD_Y = 120;
	private static final int OK_BUTTON_W = 44;
	private static final int FIELD_GAP = 4;
	private static final int EARNINGS_Y = 152;
	private static final int EARNINGS_H = 44;

	private TextFieldWidget priceField;
	private ButtonWidget okButton;
	private ButtonWidget collectButton;
	private ButtonWidget removeButton;
	private ButtonWidget themeButton;
	private int shownTheme = -1;
	/** Ticks left to confirm removal after the first click on the remove button (0 = not asking). */
	private int confirmTicks = 0;

	public SellerScreen(SellerHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
	}

	@Override
	protected void init() {
		super.init();

		// Whole numbers only: the field accepts digits and nothing else (no minus sign, no decimal point).
		int contentX = this.x + TradeLayout.CONTENT_X;
		int fieldWidth = TradeLayout.CONTENT_W - OK_BUTTON_W - FIELD_GAP;
		this.priceField = new TextFieldWidget(this.textRenderer, contentX, this.y + PRICE_FIELD_Y, fieldWidth, 20, Text.empty());
		this.priceField.setMaxLength(9);
		this.priceField.setTextPredicate(text -> text.matches("\\d*"));
		this.priceField.setPlaceholder(Text.translatable("gui.coinpurse.tp.price_placeholder"));
		this.addDrawableChild(this.priceField);

		this.okButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.ok"), button -> applyPrice())
				.dimensions(contentX + fieldWidth + FIELD_GAP, this.y + PRICE_FIELD_Y, OK_BUTTON_W, 20)
				.build()
		);
		this.collectButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.collect"), button ->
					ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_COLLECT, 0, 0)))
				.dimensions(contentX + 6, this.y + EARNINGS_Y + 18, TradeLayout.CONTENT_W - 12, 20)
				.build()
		);
		// Bottom row: theme button under the left column, remove button under the right column.
		this.themeButton = this.addDrawableChild(
			ButtonWidget.builder(themeLabel(this.handler.getTheme()), button -> nextTheme())
				.dimensions(this.x + TradeLayout.LIST_X, this.y + TradeLayout.BOTTOM_BUTTON_Y, TradeLayout.LIST_W, TradeLayout.BOTTOM_BUTTON_H)
				.build()
		);
		this.removeButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.remove"), button -> onRemovePressed())
				.dimensions(contentX, this.y + TradeLayout.BOTTOM_BUTTON_Y, TradeLayout.CONTENT_W, TradeLayout.BOTTOM_BUTTON_H)
				.build()
		);
		this.shownTheme = this.handler.getTheme();

		if (this.selected >= 0) {
			fillFieldFromPrice();
		}
	}

	private static Text themeLabel(int theme) {
		return Text.translatable("gui.coinpurse.tp.theme", Text.translatable("gui.coinpurse.tp.theme." + TradeThemes.id(theme)));
	}

	private void nextTheme() {
		int next = (this.handler.getTheme() + 1) % TradeThemes.count();
		ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_SET_THEME, 0, next));
	}

	private void selectCell(int cell) {
		this.selected = cell;
		fillFieldFromPrice();
	}

	private void fillFieldFromPrice() {
		int price = this.selected >= 0 ? this.handler.getPrice(this.selected) : -1;
		this.priceField.setText(price >= 0 ? String.valueOf(price) : "");
	}

	private void applyPrice() {
		if (this.selected < 0) {
			return;
		}
		String text = this.priceField.getText();
		if (text.isEmpty()) {
			return;
		}
		try {
			int price = Integer.parseInt(text);
			ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_SET_PRICE, this.selected, price));
		} catch (NumberFormatException ignored) {
			// Not a whole number: nothing to send.
		}
	}

	private void onRemovePressed() {
		if (this.confirmTicks > 0) {
			this.confirmTicks = 0;
			ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_REMOVE, 0, 0));
			return;
		}
		this.confirmTicks = 100;
		this.removeButton.setMessage(Text.translatable("gui.coinpurse.tp.remove_confirm"));
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();

		if (this.selected >= 0 && this.handler.getStock().getStack(this.selected).isEmpty()) {
			this.selected = -1;
			this.priceField.setText("");
		}
		boolean hasSelection = this.selected >= 0;
		this.priceField.visible = hasSelection;
		this.okButton.visible = hasSelection;
		this.okButton.active = hasSelection && !this.priceField.getText().isEmpty();
		this.collectButton.active = this.handler.getEarnings() > 0;

		if (this.shownTheme != this.handler.getTheme()) {
			this.shownTheme = this.handler.getTheme();
			this.themeButton.setMessage(themeLabel(this.shownTheme));
		}

		if (this.confirmTicks > 0) {
			this.confirmTicks--;
			if (this.confirmTicks == 0) {
				this.removeButton.setMessage(Text.translatable("gui.coinpurse.tp.remove"));
			}
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0) {
			int row = rowAt(mouseX, mouseY);
			if (row >= 0 && row < TradeConfig.GOODS) {
				if (!this.handler.getStock().getStack(row).isEmpty()) {
					selectCell(row);
				}
				double relX = mouseX - this.x;
				boolean onSlot = relX >= TradeLayout.SLOT_X - 1 && relX < TradeLayout.SLOT_X + 17;
				if (!onSlot) {
					// Clicking the name area only selects the row; clicks on the item slot work like in vanilla.
					return true;
				}
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
			this.close();
			return true;
		}
		if (this.priceField != null && this.priceField.visible && this.priceField.isFocused()) {
			if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
				applyPrice();
				return true;
			}
			// While typing a price, keys such as E or 1-9 must not close the menu or swap items.
			this.priceField.keyPressed(keyCode, scanCode, modifiers);
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	protected void drawContent(DrawContext context, int mouseX, int mouseY) {
		int theme = theme();

		// Goods cells.
		for (int row = 0; row < TradeConfig.GOODS; row++) {
			ItemStack stack = this.handler.getStock().getStack(row);
			drawRowBackground(context, row, row == this.selected, mouseX, mouseY);
			TradeUi.slotFrame(context, theme, this.x + TradeLayout.SLOT_X, this.y + TradeLayout.slotY(row));
			if (!stack.isEmpty()) {
				drawRowText(context, row, stack, this.handler.getPrice(row));
			}
		}

		// Short hint under the list.
		int hintX = this.x + 2;
		int hintY = this.y + TradeLayout.LIST_PANEL_Y + TradeLayout.LIST_PANEL_H + 4;
		context.drawText(this.textRenderer, Text.translatable("gui.coinpurse.tp.seller_hint1"), hintX, hintY, TradeUi.DIM, false);
		context.drawText(this.textRenderer, Text.translatable("gui.coinpurse.tp.seller_hint2"), hintX, hintY + 11, TradeUi.DIM, false);

		// Hotbar in its own box, centered at the bottom of the menu.
		TradeUi.box(context, theme, this.x + TradeLayout.HOTBAR_X - 5, this.y + TradeLayout.HOTBAR_Y - 5, 9 * 18 + 8, 26);
		for (Slot slot : this.handler.slots) {
			if (slot.id >= TradeConfig.GOODS) {
				TradeUi.slotFrame(context, theme, this.x + slot.x, this.y + slot.y);
			}
		}

		// Right side: picture, name, price label.
		int centerX = this.x + TradeLayout.RIGHT_CENTER;
		ItemStack selectedStack = selectedStack();
		drawBigItem(context, selectedStack);
		if (selectedStack.isEmpty()) {
			drawCentered(context, Text.translatable("gui.coinpurse.tp.nothing_selected"), centerX, this.y + 104, TradeUi.DIM);
		} else {
			drawCentered(context, selectedStack.getName(), centerX, this.y + 94, TradeUi.TEXT);
			context.drawText(
				this.textRenderer,
				Text.translatable("gui.coinpurse.tp.set_price_label"),
				this.x + TradeLayout.CONTENT_X,
				this.y + PRICE_FIELD_Y - 12,
				TradeUi.DIM,
				false
			);
		}

		// Earnings: a small box on the right.
		TradeUi.box(context, theme, this.x + TradeLayout.CONTENT_X, this.y + EARNINGS_Y, TradeLayout.CONTENT_W, EARNINGS_H);
		context.drawText(
			this.textRenderer,
			Text.translatable("gui.coinpurse.tp.earned", number(this.handler.getEarnings())),
			this.x + TradeLayout.CONTENT_X + 8,
			this.y + EARNINGS_Y + 6,
			TradeUi.GOLD,
			false
		);
	}
}
