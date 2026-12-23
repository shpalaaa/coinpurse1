package dev.coinpurse.client.trade;

import dev.coinpurse.trade.SellerHandler;
import dev.coinpurse.trade.TradeActionPayload;
import dev.coinpurse.trade.TradeConfig;
import dev.coinpurse.trade.TradeLayout;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Owner menu: goods cells (drag items in from the hotbar), price field, earnings and removal of the point. */
public class SellerScreen extends TradePointScreenBase<SellerHandler> {
	private TextFieldWidget priceField;
	private ButtonWidget okButton;
	private ButtonWidget collectButton;
	private ButtonWidget removeButton;
	/** Ticks left to confirm removal after the first click on the remove button (0 = not asking). */
	private int confirmTicks = 0;

	public SellerScreen(SellerHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
	}

	@Override
	protected void init() {
		super.init();

		this.priceField = new TextFieldWidget(this.textRenderer, this.x + 150, this.y + 128, 96, 18, Text.empty());
		this.priceField.setMaxLength(9);
		this.priceField.setTextPredicate(text -> text.matches("\\d*"));
		this.priceField.setPlaceholder(Text.translatable("gui.coinpurse.tp.price_placeholder"));
		this.addDrawableChild(this.priceField);

		this.okButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.ok"), button -> applyPrice())
				.dimensions(this.x + 250, this.y + 128, 42, 18)
				.build()
		);
		this.collectButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.collect"), button ->
					ClientPlayNetworking.send(new TradeActionPayload(TradeConfig.ACTION_COLLECT, 0, 0)))
				.dimensions(this.x + 156, this.y + 170, 130, 20)
				.build()
		);
		this.removeButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.tp.remove"), button -> onRemovePressed())
				.dimensions(this.x + 8, this.y + 206, 88, 18)
				.build()
		);

		if (this.selected >= 0) {
			fillFieldFromPrice();
		}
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
			// Not a number: nothing to send.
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
		for (int row = 0; row < TradeConfig.GOODS; row++) {
			ItemStack stack = this.handler.getStock().getStack(row);
			drawRowBackground(context, row, row == this.selected, mouseX, mouseY);
			TradeUi.slotFrame(context, this.x + TradeLayout.SLOT_X, this.y + TradeLayout.slotY(row));
			if (!stack.isEmpty()) {
				drawRowText(context, row, stack, this.handler.getPrice(row));
			}
		}
		// Frames for the hotbar slots.
		for (Slot slot : this.handler.slots) {
			if (slot.id >= TradeConfig.GOODS) {
				TradeUi.slotFrame(context, this.x + slot.x, this.y + slot.y);
			}
		}

		// Short hint under the list.
		int hintX = this.x + TradeLayout.LIST_X + 2;
		context.drawText(this.textRenderer, Text.translatable("gui.coinpurse.tp.seller_hint1"), hintX, this.y + 170, TradeUi.DIM, false);
		context.drawText(this.textRenderer, Text.translatable("gui.coinpurse.tp.seller_hint2"), hintX, this.y + 181, TradeUi.DIM, false);
		context.drawText(this.textRenderer, Text.translatable("gui.coinpurse.tp.seller_hint3"), hintX, this.y + 192, TradeUi.DIM, false);

		// Picture and price of the selected good.
		int centerX = this.x + 212;
		ItemStack selectedStack = selectedStack();
		drawBigItem(context, selectedStack);
		if (selectedStack.isEmpty()) {
			drawCentered(context, Text.translatable("gui.coinpurse.tp.nothing_selected"), centerX, this.y + 104, TradeUi.DIM);
		} else {
			drawCentered(context, selectedStack.getName(), centerX, this.y + 104, TradeUi.TEXT);
			context.drawText(
				this.textRenderer, Text.translatable("gui.coinpurse.tp.set_price_label"), this.x + 150, this.y + 116, TradeUi.DIM, false
			);
		}

		// Earnings window (bottom right).
		TradeUi.panel(context, this.x + 150, this.y + 152, 142, 46);
		context.drawText(
			this.textRenderer,
			Text.translatable("gui.coinpurse.tp.earned", number(this.handler.getEarnings())),
			this.x + 156,
			this.y + 157,
			TradeUi.GOLD,
			false
		);
	}
}
