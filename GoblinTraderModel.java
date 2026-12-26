package dev.coinpurse.client.render;

import dev.coinpurse.CoinPurse;
import dev.coinpurse.trade.TradePointEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Goblin trader: 24 model pixels tall (1.5 blocks), big head, long ears and nose, a hood, a vest,
 * a coin pouch on the belt and a backpack. Texture: assets/coinpurse/textures/entity/goblin_trader.png (64x64).
 * Feet are at y = 24, the top of the head at y = 0.
 */
public class GoblinTraderModel extends EntityModel<TradePointEntity> {
	public static final EntityModelLayer LAYER =
		new EntityModelLayer(Identifier.of(CoinPurse.MOD_ID, "goblin_trader"), "main");

	private final ModelPart root;
	private final ModelPart head;

	public GoblinTraderModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		// Head with the hood, the nose and two big ears (all turn together with the head).
		ModelPartData head = root.addChild(
			"head",
			ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
			ModelTransform.pivot(0.0F, 8.0F, 0.0F)
		);
		head.addChild(
			"cap",
			ModelPartBuilder.create().uv(32, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 4.0F, 8.0F, new Dilation(0.5F)),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		head.addChild(
			"nose",
			ModelPartBuilder.create().uv(24, 29).cuboid(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		head.addChild(
			"right_ear",
			ModelPartBuilder.create().uv(12, 29).cuboid(-5.0F, -1.5F, -0.5F, 5.0F, 3.0F, 1.0F),
			ModelTransform.of(-4.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.35F)
		);
		head.addChild(
			"left_ear",
			ModelPartBuilder.create().uv(12, 29).mirrored().cuboid(0.0F, -1.5F, -0.5F, 5.0F, 3.0F, 1.0F),
			ModelTransform.of(4.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.35F)
		);

		// Body with the vest, the backpack and the pouch.
		ModelPartData body = root.addChild(
			"body",
			ModelPartBuilder.create().uv(0, 16).cuboid(-3.5F, 0.0F, -2.0F, 7.0F, 9.0F, 4.0F),
			ModelTransform.pivot(0.0F, 8.0F, 0.0F)
		);
		body.addChild(
			"vest",
			ModelPartBuilder.create().uv(22, 16).cuboid(-3.5F, 0.0F, -2.0F, 7.0F, 9.0F, 4.0F, new Dilation(0.25F)),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		body.addChild(
			"backpack",
			ModelPartBuilder.create().uv(0, 40).cuboid(-3.0F, 0.5F, 2.3F, 6.0F, 7.0F, 3.0F),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		body.addChild(
			"pouch",
			ModelPartBuilder.create().uv(18, 40).cuboid(0.5F, 5.5F, -3.3F, 3.0F, 3.0F, 1.0F),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);

		// Arms hang at the sides, legs stand still.
		root.addChild(
			"right_arm",
			ModelPartBuilder.create().uv(44, 16).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
			ModelTransform.pivot(-5.0F, 9.0F, 0.0F)
		);
		root.addChild(
			"left_arm",
			ModelPartBuilder.create().uv(44, 16).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 8.0F, 3.0F),
			ModelTransform.pivot(5.0F, 9.0F, 0.0F)
		);
		root.addChild(
			"right_leg",
			ModelPartBuilder.create().uv(0, 29).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
			ModelTransform.pivot(-2.0F, 17.0F, 0.0F)
		);
		root.addChild(
			"left_leg",
			ModelPartBuilder.create().uv(0, 29).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
			ModelTransform.pivot(2.0F, 17.0F, 0.0F)
		);

		return TexturedModelData.of(data, 64, 64);
	}

	@Override
	public void setAngles(
		TradePointEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch
	) {
		this.head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
		this.head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
		this.root.render(matrices, vertices, light, overlay, color);
	}
}
