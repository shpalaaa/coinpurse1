package dev.coinpurse;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * The player's wallet: a single number (how many coins are in the slot).
 * Stored in the player's server-side data; persists between sessions and after death.
 *
 * For other mods (shops, bank, etc.): get / add / remove.
 */
public final class CoinWallet {
	/** Stack size when taking coins out into the inventory. */
	public static final int STACK = 64;
	/** Maximum number of coins in the wallet. */
	public static final int MAX = 1_000_000_000;

	public static final AttachmentType<Integer> COINS = AttachmentRegistry.<Integer>builder()
		.persistent(Codec.INT)
		.copyOnDeath()
		.buildAndRegister(Identifier.of(CoinPurse.MOD_ID, "coins"));

	/** Client-side copy of the number (sent from the server in a packet). */
	private static volatile int clientCoins = 0;

	private CoinWallet() {
	}

	public static void init() {
	}

	/** How many coins the player has. On the client, returns the last value sent by the server. */
	public static int get(PlayerEntity player) {
		if (player.getWorld().isClient) {
			return clientCoins;
		}
		return Math.max(0, player.getAttachedOrElse(COINS, 0));
	}

	public static int getClient() {
		return clientCoins;
	}

	public static void setClient(int value) {
		clientCoins = Math.max(0, value);
	}

	public static void set(ServerPlayerEntity player, int value) {
		int clamped = Math.max(0, Math.min(MAX, value));
		player.setAttached(COINS, clamped);
		sync(player);
	}

	/** Adds coins and returns how many were actually added (capped by the maximum). */
	public static int add(ServerPlayerEntity player, int amount) {
		if (amount <= 0) {
			return 0;
		}
		int current = get(player);
		int added = Math.min(amount, MAX - current);
		if (added > 0) {
			set(player, current + added);
		}
		return Math.max(added, 0);
	}

	/** Removes coins. Returns true if the player had enough and they were removed. */
	public static boolean remove(ServerPlayerEntity player, int amount) {
		if (amount < 0) {
			return false;
		}
		int current = get(player);
		if (current < amount) {
			return false;
		}
		set(player, current - amount);
		return true;
	}

	public static void sync(ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, new CoinSyncPayload(get(player)));
	}
}
