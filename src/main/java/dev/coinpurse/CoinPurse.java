package dev.coinpurse;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class CoinPurse implements ModInitializer {
	public static final String MOD_ID = "coinpurse";

	@Override
	public void onInitialize() {
		ModItems.register();
		CoinWallet.init();

		PayloadTypeRegistry.playS2C().register(CoinSyncPayload.ID, CoinSyncPayload.CODEC);

		// Клиент должен узнать, сколько у него монет: при входе и после возрождения.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CoinWallet.sync(handler.player));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> CoinWallet.sync(newPlayer));
	}
}
