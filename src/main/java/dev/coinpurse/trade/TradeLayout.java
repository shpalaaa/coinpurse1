package dev.coinpurse.trade;

/**
 * Shared geometry of the trade menus (coordinates are relative to the top-left corner of the menu area).
 * The menu is not one big window: a goods column on the left and separate boxes on the right.
 * Everything on the right is centered on RIGHT_CENTER and uses the same content width, the seller hotbar
 * is centered under the whole menu, and the bottom button row is shared by the left and right columns.
 */
public final class TradeLayout {
	public static final int WIDTH = 340;
	public static final int HEIGHT = 252;

	// Left column: the goods list.
	public static final int LIST_X = 0;
	public static final int LIST_PANEL_Y = 18;
	public static final int LIST_W = 128;
	public static final int ROW_H = 20;
	/** Rows start inside the panel with a 4 px padding. */
	public static final int ROWS_X = LIST_X + 4;
	public static final int ROWS_Y = LIST_PANEL_Y + 4;
	public static final int ROW_W = LIST_W - 8;
	/** Item slot inside a goods row. */
	public static final int SLOT_X = ROWS_X + 3;
	/** Height of the list panel (7 rows plus padding). */
	public static final int LIST_PANEL_H = TradeConfig.GOODS * ROW_H + 8;
	/** Extra section under the list in the buyer menu (the customer's coins). */
	public static final int COINS_SECTION_H = 28;

	// Right side: separate boxes, all centered on RIGHT_CENTER with the same content width.
	public static final int RIGHT_X = 172;
	public static final int RIGHT_W = WIDTH - RIGHT_X;
	public static final int RIGHT_CENTER = RIGHT_X + RIGHT_W / 2;
	public static final int CONTENT_W = 152;
	public static final int CONTENT_X = RIGHT_CENTER - CONTENT_W / 2;
	public static final int PICTURE_SIZE = 72;
	public static final int PICTURE_X = RIGHT_CENTER - PICTURE_SIZE / 2;
	public static final int PICTURE_Y = 18;

	// Bottom row of buttons (seller menu): theme button under the left column, remove button under the right one.
	public static final int BOTTOM_BUTTON_Y = 200;
	public static final int BOTTOM_BUTTON_H = 18;

	// Seller hotbar: centered under the whole menu (9 slots of 18 px = 162 px).
	public static final int HOTBAR_X = WIDTH / 2 - 81 + 1;
	public static final int HOTBAR_Y = 228;

	private TradeLayout() {
	}

	public static int rowY(int row) {
		return ROWS_Y + row * ROW_H;
	}

	public static int slotY(int row) {
		return rowY(row) + 2;
	}
}
