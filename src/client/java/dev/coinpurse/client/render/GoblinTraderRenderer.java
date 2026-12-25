package dev.coinpurse.client.render;

import dev.coinpurse.CoinPurse;
import dev.coinpurse.trade.TradePointEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class GoblinTraderRenderer extends MobEntityRenderer<TradePointEntity, GoblinTraderModel> {
	private static final Identifier TEXTURE = Identifier.of(CoinPurse.MOD_ID, "textures/entity/goblin_trader.png");

	public GoblinTraderRenderer(EntityRendererFactory.Context context) {
		super(context, new GoblinTraderModel(context.getPart(GoblinTraderModel.LAYER)), 0.35F);
	}

	@Override
	public Identifier getTexture(TradePointEntity entity) {
		return TEXTURE;
	}
}
