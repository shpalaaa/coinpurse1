package dev.coinpurse.client;

import dev.coinpurse.CoinSyncPayload;
import dev.coinpurse.CoinWallet;
import dev.coinpurse.ModEntities;
import dev.coinpurse.ModMenus;
import dev.coinpurse.client.render.GoblinTraderModel;
import dev.coinpurse.client.render.GoblinTraderRenderer;
import dev.coinpurse.client.trade.BuyerScreen;
import dev.coinpurse.client.trade.SellerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class CoinPurseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(
			CoinSyncPayload.ID,
			(payload, context) -> CoinWallet.setClient(payload.coins())
		);

		// The trade point is a goblin trader with its own model and texture.
		EntityModelLayerRegistry.registerModelLayer(GoblinTraderModel.LAYER, GoblinTraderModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.TRADE_POINT, GoblinTraderRenderer::new);

		HandledScreens.register(ModMenus.SELLER, SellerScreen::new);
		HandledScreens.register(ModMenus.BUYER, BuyerScreen::new);
	}
}
