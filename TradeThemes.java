package dev.coinpurse.trade;

/**
 * Visual themes of the trade menus. The owner of a trade point picks one; customers see the same theme.
 * Each theme has its own folder of sprites: assets/coinpurse/textures/gui/sprites/trade/<id>/
 */
public final class TradeThemes {
	public static final String[] IDS = {"wood", "stone", "forest"};

	private TradeThemes() {
	}

	public static int count() {
		return IDS.length;
	}

	/** Folder name of a theme; out-of-range values fall back to the first theme. */
	public static String id(int theme) {
		return (theme >= 0 && theme < IDS.length) ? IDS[theme] : IDS[0];
	}
}
