package dev.coinpurse;

import dev.coinpurse.trade.TradePointEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
	public static final EntityType<TradePointEntity> TRADE_POINT = Registry.register(
		Registries.ENTITY_TYPE,
		Identifier.of(CoinPurse.MOD_ID, "trade_point"),
		EntityType.Builder.create(TradePointEntity::new, SpawnGroup.MISC)
			.dimensions(0.6F, 1.95F)
			.build("trade_point")
	);

	private ModEntities() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(TRADE_POINT, MobEntity.createMobAttributes());
	}
}
