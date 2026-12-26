package dev.coinpurse.board;

/** Geometry of the bulletin board menu (coordinates relative to the top-left corner of the menu). */
public final class BoardLayout {
	public static final int WIDTH = 300;
	public static final int LIST_H = 224;
	public static final int VIEW_H = 216;
	public static final int CREATE_H = 250;

	// List page: a title row and the ad rows.
	public static final int ROW_X = 8;
	public static final int ROW_W = WIDTH - 16;
	public static final int ROW_H = 24;
	public static final int TITLE_ROW_Y = 8;

	// Create page.
	public static final int STAGING_X = 12;
	public static final int STAGING_Y = 122;
	public static final int INV_X = (WIDTH - 162) / 2;
	public static final int INV_Y = 156;
	public static final int HOTBAR_Y = 214;

	private BoardLayout() {
	}

	/** Top of an ad row on the list page. */
	public static int rowY(int row) {
		return 36 + row * 26;
	}
}
