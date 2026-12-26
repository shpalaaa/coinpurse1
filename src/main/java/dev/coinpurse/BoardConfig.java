package dev.coinpurse.board;

/** Rules and constants of the bulletin board. */
public final class BoardConfig {
	/** Ads per board. */
	public static final int ROWS = 7;
	/** Slots for the reward when creating an ad. */
	public static final int REWARD_SLOTS = 4;
	public static final int MAX_TITLE = 32;
	public static final int MAX_TEXT = 256;
	/** Maximum number of active ads of one player on one board (protection against filling the board). */
	public static final int MAX_ADS_PER_PLAYER = 3;
	/** Permission level needed to delete someone else's ad. */
	public static final int DELETE_PERMISSION_LEVEL = 2;

	// Ad states.
	public static final int STATE_OPEN = 0;
	public static final int STATE_ACCEPTED = 1;
	/** Confirmed by the author, reward is waiting for the executor to claim it. */
	public static final int STATE_COMPLETED = 2;

	// Actions sent from the board menu to the server.
	public static final int ACTION_CREATE = 0;
	public static final int ACTION_ACCEPT = 1;
	public static final int ACTION_CANCEL = 2;
	public static final int ACTION_CONFIRM = 3;
	public static final int ACTION_CLAIM = 4;
	public static final int ACTION_DELETE = 5;

	private BoardConfig() {
	}
}
