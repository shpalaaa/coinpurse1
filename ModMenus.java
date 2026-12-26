package dev.coinpurse;

import dev.coinpurse.board.BoardHandler;
import dev.coinpurse.trade.BuyerHandler;
import dev.coinpurse.trade.SellerHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModMenus {
	public static final ScreenHandlerType<SellerHandler> SELLER = Registry.register(
		Registries.SCREEN_HANDLER,
		Identifier.of(CoinPurse.MOD_ID, "trade_seller"),
		new ScreenHandlerType<>(SellerHandler::new, FeatureFlags.VANILLA_FEATURES)
	);

	public static final ScreenHandlerType<BuyerHandler> BUYER = Registry.register(
		Registries.SCREEN_HANDLER,
		Identifier.of(CoinPurse.MOD_ID, "trade_buyer"),
		new ScreenHandlerType<>(BuyerHandler::new, FeatureFlags.VANILLA_FEATURES)
	);

	public static final ScreenHandlerType<BoardHandler> BOARD = Registry.register(
		Registries.SCREEN_HANDLER,
		Identifier.of(CoinPurse.MOD_ID, "bulletin_board"),
		new ScreenHandlerType<>(BoardHandler::new, FeatureFlags.VANILLA_FEATURES)
	);

	private ModMenus() {
	}

	/** Calling this loads the class so the menu types get registered. */
	public static void register() {
	}
}
