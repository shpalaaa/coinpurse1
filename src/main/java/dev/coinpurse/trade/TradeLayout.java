package dev.coinpurse.trade;

/** Shared geometry of the trade menus (coordinates are relative to the top-left corner of the menu). */
public final class TradeLayout {
	public static final int WIDTH = 300;
	public static final int HEIGHT = 228;

	public static final int LIST_X = 8;
	public static final int LIST_Y = 22;
	public static final int LIST_W = 116;
	public static final int ROW_H = 20;

	/** Item slot inside a goods row. */
	public static final int SLOT_X = LIST_X + 3;

	public static final int HOTBAR_X = 100;
	public static final int HOTBAR_Y = 206;

	private TradeLayout() {
	}

	public static int rowY(int row) {
		return LIST_Y + row * ROW_H;
	}

	public static int slotY(int row) {
		return rowY(row) + 2;
	}
}
