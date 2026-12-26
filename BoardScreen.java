package dev.coinpurse.client.board;

import dev.coinpurse.board.AdView;
import dev.coinpurse.board.BoardActionPayload;
import dev.coinpurse.board.BoardConfig;
import dev.coinpurse.board.BoardHandler;
import dev.coinpurse.board.BoardLayout;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * The bulletin board menu with three pages in one screen:
 * LIST (the title row and 7 ad rows), VIEW (one ad: text, reward, accept / cancel ...)
 * and CREATE (new ad: title, text and reward slots).
 */
public class BoardScreen extends HandledScreen<BoardHandler> {
	private enum Page { LIST, VIEW, CREATE }

	private Page page = Page.LIST;
	/** Row of the ad shown on the VIEW page, or being created on the CREATE page. */
	private int row = -1;
	private String viewSignature = "";

	private TextFieldWidget titleField;
	private EditBoxWidget textBox;
	private ButtonWidget createButton;

	public BoardScreen(BoardHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = BoardLayout.WIDTH;
		this.backgroundHeight = BoardLayout.LIST_H;
	}

	private static int heightFor(Page page) {
		return switch (page) {
			case LIST -> BoardLayout.LIST_H;
			case VIEW -> BoardLayout.VIEW_H;
			case CREATE -> BoardLayout.CREATE_H;
		};
	}

	private void showPage(Page newPage, int newRow) {
		this.page = newPage;
		this.row = newRow;
		this.backgroundHeight = heightFor(newPage);
		this.clearAndInit();
	}

	@Override
	protected void init() {
		super.init();
		this.handler.setSlotsVisible(this.page == Page.CREATE);
		switch (this.page) {
			case VIEW -> initView();
			case CREATE -> initCreate();
			default -> {
			}
		}
	}

	private void send(int action) {
		ClientPlayNetworking.send(new BoardActionPayload(action, this.row, "", ""));
	}

	// ------------------------------------------------------------------ VIEW page

	private static String signature(AdView ad, boolean canDelete) {
		return ad.present() + "/" + ad.state() + "/" + ad.mine() + "/" + ad.acceptedByMe() + "/" + canDelete;
	}

	private void initView() {
		AdView ad = this.handler.ad(this.row);
		this.viewSignature = signature(ad, this.handler.canDelete());
		if (!ad.present()) {
			return;
		}

		int primaryAction = -1;
		Text primaryLabel = Text.empty();
		if (ad.mine()) {
			if (ad.state() == BoardConfig.STATE_ACCEPTED) {
				primaryAction = BoardConfig.ACTION_CONFIRM;
				primaryLabel = Text.translatable("gui.coinpurse.board.confirm");
			}
		} else if (ad.acceptedByMe()) {
			if (ad.state() == BoardConfig.STATE_ACCEPTED) {
				primaryAction = BoardConfig.ACTION_CANCEL;
				primaryLabel = Text.translatable("gui.coinpurse.board.cancel_task");
			} else if (ad.state() == BoardConfig.STATE_COMPLETED) {
				primaryAction = BoardConfig.ACTION_CLAIM;
				primaryLabel = Text.translatable("gui.coinpurse.board.claim");
			}
		} else if (ad.state() == BoardConfig.STATE_OPEN) {
			primaryAction = BoardConfig.ACTION_ACCEPT;
			primaryLabel = Text.translatable("gui.coinpurse.board.accept");
		}

		int buttonsY = this.y + 186;
		Text backLabel = Text.translatable("gui.coinpurse.board.back");
		if (primaryAction >= 0) {
			int action = primaryAction;
			this.addDrawableChild(
				ButtonWidget.builder(primaryLabel, button -> send(action)).dimensions(this.x + 34, buttonsY, 112, 20).build()
			);
			this.addDrawableChild(
				ButtonWidget.builder(backLabel, button -> showPage(Page.LIST, -1)).dimensions(this.x + 154, buttonsY, 112, 20).build()
			);
		} else {
			this.addDrawableChild(
				ButtonWidget.builder(backLabel, button -> showPage(Page.LIST, -1)).dimensions(this.x + 94, buttonsY, 112, 20).build()
			);
		}
		if (this.handler.canDelete()) {
			this.addDrawableChild(
				ButtonWidget.builder(Text.translatable("gui.coinpurse.board.delete"), button -> send(BoardConfig.ACTION_DELETE))
					.dimensions(this.x + BoardLayout.WIDTH - 56, this.y + 6, 48, 14)
					.build()
			);
		}
	}

	private Text statusText(AdView ad) {
		return switch (ad.state()) {
			case BoardConfig.STATE_OPEN -> ad.mine()
				? Text.translatable("gui.coinpurse.board.status.open_mine")
				: Text.translatable("gui.coinpurse.board.status.open_other");
			case BoardConfig.STATE_ACCEPTED -> ad.mine()
				? Text.translatable("gui.coinpurse.board.status.accepted_mine", ad.acceptorName())
				: ad.acceptedByMe()
					? Text.translatable("gui.coinpurse.board.status.accepted_me")
					: Text.translatable("gui.coinpurse.board.status.accepted_other", ad.acceptorName());
			default -> ad.mine()
				? Text.translatable("gui.coinpurse.board.status.completed_mine", ad.acceptorName())
				: ad.acceptedByMe()
					? Text.translatable("gui.coinpurse.board.status.completed_me")
					: Text.translatable("gui.coinpurse.board.status.completed_other");
		};
	}

	private void drawView(DrawContext context) {
		AdView ad = this.handler.ad(this.row);
		if (!ad.present()) {
			return;
		}
		int centerX = this.x + BoardLayout.WIDTH / 2;
		BoardUi.box(context, this.x, this.y, BoardLayout.WIDTH, BoardLayout.VIEW_H);

		context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(ad.title()), centerX, this.y + 10, BoardUi.GOLD);
		context.drawCenteredTextWithShadow(
			this.textRenderer, Text.translatable("gui.coinpurse.board.author", ad.posterName()), centerX, this.y + 22, BoardUi.DIM
		);

		// The task text.
		BoardUi.box(context, this.x + 16, this.y + 36, 268, 84);
		List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(ad.text()), 252);
		for (int i = 0; i < lines.size() && i < 7; i++) {
			context.drawText(this.textRenderer, lines.get(i), this.x + 24, this.y + 43 + i * 10, BoardUi.TEXT, false);
		}

		// The reward.
		BoardUi.box(context, this.x + 80, this.y + 126, 140, 38);
		context.drawCenteredTextWithShadow(
			this.textRenderer, Text.translatable("gui.coinpurse.board.reward"), centerX, this.y + 131, BoardUi.DIM
		);
		drawReward(context, ad.reward(), centerX, this.y + 142);

		// Status line and the frame for the buttons.
		context.drawCenteredTextWithShadow(this.textRenderer, statusText(ad), centerX, this.y + 169, BoardUi.GREEN);
		BoardUi.box(context, this.x + 24, this.y + 180, 252, 32);
	}

	private void drawReward(DrawContext context, List<ItemStack> reward, int centerX, int top) {
		int startX = centerX - reward.size() * 9 + 1;
		for (int i = 0; i < reward.size(); i++) {
			context.drawItem(reward.get(i), startX + i * 18, top);
			context.drawItemInSlot(this.textRenderer, reward.get(i), startX + i * 18, top);
		}
	}

	// ------------------------------------------------------------------ CREATE page

	private void initCreate() {
		this.titleField = new TextFieldWidget(this.textRenderer, this.x + 12, this.y + 22, 276, 18, Text.empty());
		this.titleField.setMaxLength(BoardConfig.MAX_TITLE);
		this.titleField.setPlaceholder(Text.translatable("gui.coinpurse.board.title_placeholder"));
		this.addDrawableChild(this.titleField);

		this.textBox = new EditBoxWidget(
			this.textRenderer, this.x + 12, this.y + 46, 276, 56,
			Text.translatable("gui.coinpurse.board.text_placeholder"), Text.empty()
		);
		this.textBox.setMaxLength(BoardConfig.MAX_TEXT);
		this.addDrawableChild(this.textBox);

		this.createButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.board.create"), button -> sendCreate())
				.dimensions(this.x + 100, this.y + 120, 90, 20)
				.build()
		);
		this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.coinpurse.board.back"), button -> showPage(Page.LIST, -1))
				.dimensions(this.x + 198, this.y + 120, 90, 20)
				.build()
		);
	}

	private void sendCreate() {
		ClientPlayNetworking.send(new BoardActionPayload(
			BoardConfig.ACTION_CREATE, this.row, this.titleField.getText(), this.textBox.getText()
		));
	}

	private void drawCreate(DrawContext context) {
		int centerX = this.x + BoardLayout.WIDTH / 2;
		BoardUi.box(context, this.x, this.y, BoardLayout.WIDTH, BoardLayout.CREATE_H);
		context.drawCenteredTextWithShadow(
			this.textRenderer, Text.translatable("gui.coinpurse.board.new_title"), centerX, this.y + 8, BoardUi.GOLD
		);
		context.drawText(
			this.textRenderer, Text.translatable("gui.coinpurse.board.reward_label"), this.x + 12, this.y + 108, BoardUi.DIM, false
		);
		for (Slot slot : this.handler.slots) {
			if (slot.isEnabled()) {
				BoardUi.slotFrame(context, this.x + slot.x, this.y + slot.y);
			}
		}
	}

	// ------------------------------------------------------------------ LIST page

	private int rowAt(double mouseX, double mouseY) {
		double relX = mouseX - this.x;
		double relY = mouseY - this.y;
		if (relX < BoardLayout.ROW_X || relX >= BoardLayout.ROW_X + BoardLayout.ROW_W) {
			return -1;
		}
		for (int i = 0; i < BoardConfig.ROWS; i++) {
			int top = BoardLayout.rowY(i);
			if (relY >= top && relY < top + BoardLayout.ROW_H) {
				return i;
			}
		}
		return -1;
	}

	private void drawList(DrawContext context, int mouseX, int mouseY) {
		BoardUi.box(context, this.x, this.y, BoardLayout.WIDTH, BoardLayout.LIST_H);
		BoardUi.titleRow(context, this.x + BoardLayout.ROW_X, this.y + BoardLayout.TITLE_ROW_Y, BoardLayout.ROW_W, BoardLayout.ROW_H);
		context.drawCenteredTextWithShadow(
			this.textRenderer, this.title, this.x + BoardLayout.WIDTH / 2, this.y + BoardLayout.TITLE_ROW_Y + 8, BoardUi.GOLD
		);

		int hovered = rowAt(mouseX, mouseY);
		for (int i = 0; i < BoardConfig.ROWS; i++) {
			int left = this.x + BoardLayout.ROW_X;
			int top = this.y + BoardLayout.rowY(i);
			AdView ad = this.handler.ad(i);
			BoardUi.row(context, left, top, BoardLayout.ROW_W, BoardLayout.ROW_H, hovered == i);

			if (!ad.present()) {
				context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("+"), left + BoardLayout.ROW_W / 2, top + 8, BoardUi.DIM);
				continue;
			}

			// Reward icons on the right (up to 3), then the status tag, then the title.
			List<ItemStack> reward = ad.reward();
			int icons = Math.min(3, reward.size());
			int iconsLeft = left + BoardLayout.ROW_W - 6 - icons * 18;
			for (int k = 0; k < icons; k++) {
				context.drawItem(reward.get(k), iconsLeft + k * 18, top + 4);
			}
			int textRight = iconsLeft - 6;
			if (ad.state() != BoardConfig.STATE_OPEN) {
				Text tag = Text.translatable(
					ad.state() == BoardConfig.STATE_ACCEPTED ? "gui.coinpurse.board.tag.accepted" : "gui.coinpurse.board.tag.completed"
				);
				int tagWidth = this.textRenderer.getWidth(tag);
				context.drawText(this.textRenderer, tag, textRight - tagWidth, top + 8, BoardUi.GREEN, false);
				textRight -= tagWidth + 8;
			}
			String title = this.textRenderer.trimToWidth(ad.title(), textRight - (left + 10));
			int color = ad.state() == BoardConfig.STATE_OPEN ? BoardUi.TEXT : BoardUi.DIM;
			context.drawText(this.textRenderer, title, left + 10, top + 8, color, false);
		}
	}

	// ------------------------------------------------------------------ common

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		// Everything is drawn in drawBackground.
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		switch (this.page) {
			case LIST -> drawList(context, mouseX, mouseY);
			case VIEW -> drawView(context);
			case CREATE -> drawCreate(context);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		if (this.page == Page.LIST) {
			int hovered = rowAt(mouseX, mouseY);
			if (hovered >= 0 && !this.handler.ad(hovered).present()) {
				context.drawTooltip(this.textRenderer, Text.translatable("gui.coinpurse.board.create_tooltip"), mouseX, mouseY);
			}
		}
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		switch (this.page) {
			case VIEW -> {
				AdView ad = this.handler.ad(this.row);
				if (!ad.present()) {
					showPage(Page.LIST, -1);
				} else if (!signature(ad, this.handler.canDelete()).equals(this.viewSignature)) {
					this.clearAndInit();
				}
			}
			case CREATE -> {
				if (this.handler.ad(this.row).present()) {
					// The ad was created: back to the list.
					showPage(Page.LIST, -1);
				} else if (this.createButton != null) {
					this.createButton.active = !this.titleField.getText().isBlank()
						&& !this.textBox.getText().isBlank()
						&& this.handler.stagingHasCoin();
				}
			}
			default -> {
			}
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.page == Page.LIST && button == 0) {
			int clicked = rowAt(mouseX, mouseY);
			if (clicked >= 0) {
				showPage(this.handler.ad(clicked).present() ? Page.VIEW : Page.CREATE, clicked);
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
			if (this.page != Page.LIST) {
				showPage(Page.LIST, -1);
			} else {
				this.close();
			}
			return true;
		}
		if (this.page == Page.CREATE) {
			Element focused = this.getFocused();
			if (focused instanceof TextFieldWidget || focused instanceof EditBoxWidget) {
				// While typing, keys such as E or 1-9 must not close the menu or swap items.
				focused.keyPressed(keyCode, scanCode, modifiers);
				return true;
			}
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
