package dev.coinpurse.trade;

/**
 * Shared geometry of the trade menus (coordinates are relative to the top-left corner of the menu area).
 * The menu is not one big window: a goods column on the left and separate boxes on the right.
 */
public final class TradeLayout {
	public static final int WIDTH = 340;
	public static final int HEIGHT = 232;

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

	// Right side: separate boxes centered on RIGHT_CENTER.
	public static final int RIGHT_X = 172;
	public static final int RIGHT_W = 168;
	public static final int RIGHT_CENTER = RIGHT_X + RIGHT_W / 2;
	public static final int PICTURE_SIZE = 72;
	public static final int PICTURE_X = RIGHT_CENTER - PICTURE_SIZE / 2;
	public static final int PICTURE_Y = 18;

	// Seller hotbar (bottom).
	public static final int HOTBAR_X = 18;
	public static final int HOTBAR_Y = 206;

	private TradeLayout() {
	}

	public static int rowY(int row) {
		return ROWS_Y + row * ROW_H;
	}

	public static int slotY(int row) {
		return rowY(row) + 2;
	}
}
