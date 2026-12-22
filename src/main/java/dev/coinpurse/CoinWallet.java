package dev.coinpurse;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Кошелёк игрока: одно число (сколько монет лежит в слоте).
 * Хранится в данных игрока на сервере, сохраняется между сессиями и после смерти.
 *
 * Для других модов (магазины, банк и т.п.): get / add / remove.
 */
public final class CoinWallet {
	/** Размер стака монет при доставании в инвентарь. */
	public static final int STACK = 64;
	/** Максимум монет в кошельке. */
	public static final int MAX = 1_000_000_000;

	public static final AttachmentType<Integer> COINS = AttachmentRegistry.<Integer>builder()
		.persistent(Codec.INT)
		.copyOnDeath()
		.buildAndRegister(Identifier.of(CoinPurse.MOD_ID, "coins"));

	/** Копия числа на стороне клиента (приходит с сервера пакетом). */
	private static volatile int clientCoins = 0;

	private CoinWallet() {
	}

	public static void init() {
	}

	/** Сколько монет у игрока. На клиенте возвращает последнее значение, присланное сервером. */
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

	/** Добавляет монеты, возвращает сколько реально добавлено (если упёрлись в максимум). */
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

	/** Списывает монеты. Возвращает true, если хватило и списано. */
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
