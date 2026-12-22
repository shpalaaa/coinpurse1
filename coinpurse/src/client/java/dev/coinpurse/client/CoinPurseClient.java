package dev.coinpurse.client;

import dev.coinpurse.CoinSyncPayload;
import dev.coinpurse.CoinWallet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class CoinPurseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(
			CoinSyncPayload.ID,
			(payload, context) -> CoinWallet.setClient(payload.coins())
		);
	}
}
