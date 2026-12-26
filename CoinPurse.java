package dev.coinpurse;

import dev.coinpurse.board.BoardActionPayload;
import dev.coinpurse.board.BoardHandler;
import dev.coinpurse.board.BoardStatePayload;
import dev.coinpurse.trade.TradeActionPayload;
import dev.coinpurse.trade.TradePointBaseHandler;
import dev.coinpurse.trade.TradePointCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;

public class CoinPurse implements ModInitializer {
	public static final String MOD_ID = "coinpurse";

	/** Players whose wallet must be re-sent at the end of the current tick (after a respawn). */
	private static final Set<UUID> PENDING_SYNC = new HashSet<>();

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		CoinWallet.init();
		ModEntities.register();
		ModMenus.register();
		TradePointCommand.register();

		PayloadTypeRegistry.playS2C().register(CoinSyncPayload.ID, CoinSyncPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(TradeActionPayload.ID, TradeActionPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BoardStatePayload.ID, BoardStatePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(BoardActionPayload.ID, BoardActionPayload.CODEC);

		// Actions from the bulletin board menu (create, accept, cancel, confirm, claim, delete).
		ServerPlayNetworking.registerGlobalReceiver(BoardActionPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			if (player.currentScreenHandler instanceof BoardHandler handler && handler.canUse(player)) {
				handler.handleAction(player, payload.action(), payload.index(), payload.title(), payload.text());
			}
		});

		// Actions from the trade menus (buy, set price, collect, remove). The open menu validates everything.
		ServerPlayNetworking.registerGlobalReceiver(TradeActionPayload.ID, (payload, context) -> {
			ServerPlayerEntity player = context.player();
			if (player.currentScreenHandler instanceof TradePointBaseHandler handler && handler.canUse(player)) {
				handler.handleAction(player, payload.action(), payload.index(), payload.value());
			}
		});

		// The client must learn its coin count: on join and after respawn.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CoinWallet.sync(handler.player));
		// Fabric copies the saved wallet to the new player inside AFTER_RESPAWN itself, so syncing right
		// here could send an outdated value. Sync at the end of the tick instead.
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> PENDING_SYNC.add(newPlayer.getUuid()));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (PENDING_SYNC.isEmpty()) {
				return;
			}
			for (UUID id : PENDING_SYNC) {
				ServerPlayerEntity player = server.getPlayerManager().getPlayer(id);
				if (player != null) {
					CoinWallet.sync(player);
				}
			}
			PENDING_SYNC.clear();
		});
	}
}
