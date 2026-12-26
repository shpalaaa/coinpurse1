package dev.coinpurse.trade;

/** Tunable rules and layout constants of trade points. */
public final class TradeConfig {
	/** Number of goods cells in one trade point. */
	public static final int GOODS = 7;
	/** Maximum number of trade points owned by one player. */
	public static final int MAX_SHOPS_PER_PLAYER = 10;
	/** Cooldown between creating two trade points (real time, 10 minutes). */
	public static final long CREATE_COOLDOWN_MS = 10L * 60L * 1000L;
	/** Maximum price of one item. */
	public static final int MAX_PRICE = 100_000_000;
	public static final int MAX_NAME_LENGTH = 32;
	/** Quantities offered by the buy buttons. */
	public static final int[] BUY_AMOUNTS = {1, 16, 32, 64};

	// Actions sent from the client menus to the server.
	public static final int ACTION_BUY = 0;
	public static final int ACTION_SET_PRICE = 1;
	public static final int ACTION_COLLECT = 2;
	public static final int ACTION_REMOVE = 3;
	public static final int ACTION_SET_THEME = 4;

	private TradeConfig() {
	}
}
