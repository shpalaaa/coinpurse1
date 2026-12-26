package dev.coinpurse.trade;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.coinpurse.ModEntities;
import java.util.UUID;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

/** /tradepoint <name>: places a trade point where the player stands (or 2 blocks ahead if that spot is blocked). */
public final class TradePointCommand {
	private TradePointCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(
				CommandManager.literal("tradepoint")
					.executes(context -> {
						context.getSource().sendError(Text.translatable("message.coinpurse.tp.usage"));
						return 0;
					})
					.then(CommandManager.argument("name", StringArgumentType.greedyString())
						.executes(context -> create(context.getSource(), StringArgumentType.getString(context, "name"))))
			)
		);
	}

	private static int create(ServerCommandSource source, String rawName) throws CommandSyntaxException {
		ServerPlayerEntity player = source.getPlayerOrThrow();
		String name = rawName.trim();
		if (name.isEmpty() || name.length() > TradeConfig.MAX_NAME_LENGTH) {
			source.sendError(Text.translatable("message.coinpurse.tp.bad_name", TradeConfig.MAX_NAME_LENGTH));
			return 0;
		}

		TradePointRegistry registry = TradePointRegistry.get(source.getServer());
		UUID owner = player.getUuid();

		if (registry.count(owner) >= TradeConfig.MAX_SHOPS_PER_PLAYER) {
			source.sendError(Text.translatable("message.coinpurse.tp.limit", TradeConfig.MAX_SHOPS_PER_PLAYER));
			return 0;
		}

		long now = System.currentTimeMillis();
		long leftMs = registry.cooldownLeftMs(owner, now);
		if (leftMs > 0L) {
			long seconds = (leftMs + 999L) / 1000L;
			source.sendError(Text.translatable("message.coinpurse.tp.cooldown", seconds / 60L, seconds % 60L));
			return 0;
		}

		ServerWorld world = player.getServerWorld();
		TradePointEntity point = ModEntities.TRADE_POINT.create(world);
		if (point == null) {
			source.sendError(Text.translatable("message.coinpurse.tp.no_space"));
			return 0;
		}

		// The trader faces the player along one of the four sides of the world: the side opposite to the
		// one the player is looking at (look north, even slightly off, and the trader faces exactly south).
		Direction playerFacing = player.getHorizontalFacing();
		float yaw = playerFacing.getOpposite().asRotation();
		point.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), yaw, 0.0F);
		if (!world.isSpaceEmpty(point)) {
			// Not enough room at the player's position: try 2 blocks ahead (horizontally).
			point.refreshPositionAndAngles(
				player.getX() + playerFacing.getOffsetX() * 2.0,
				player.getY(),
				player.getZ() + playerFacing.getOffsetZ() * 2.0,
				yaw,
				0.0F
			);
			if (!world.isSpaceEmpty(point)) {
				source.sendError(Text.translatable("message.coinpurse.tp.no_space"));
				return 0;
			}
		}

		point.setHeadYaw(yaw);
		point.setBodyYaw(yaw);
		point.setOwner(owner, player.getName().getString());
		point.setCustomName(Text.literal(name));
		point.setCustomNameVisible(true);

		if (!world.spawnEntity(point)) {
			source.sendError(Text.translatable("message.coinpurse.tp.no_space"));
			return 0;
		}
		registry.register(owner, point.getUuid(), now);
		source.sendFeedback(() -> Text.translatable("message.coinpurse.tp.created", name), false);
		return 1;
	}
}
