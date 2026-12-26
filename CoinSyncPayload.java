package dev.coinpurse;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server -> client: how many coins are currently in the player's wallet. */
public record CoinSyncPayload(int coins) implements CustomPayload {
	public static final CustomPayload.Id<CoinSyncPayload> ID =
		new CustomPayload.Id<>(Identifier.of(CoinPurse.MOD_ID, "sync"));

	public static final PacketCodec<RegistryByteBuf, CoinSyncPayload> CODEC =
		PacketCodec.tuple(PacketCodecs.VAR_INT, CoinSyncPayload::coins, CoinSyncPayload::new);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
