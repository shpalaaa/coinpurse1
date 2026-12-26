package dev.coinpurse.trade;

import dev.coinpurse.CoinPurse;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: an action in an open trade menu (buy, set price, collect coins, remove the point). */
public record TradeActionPayload(int action, int index, int value) implements CustomPayload {
	public static final CustomPayload.Id<TradeActionPayload> ID =
		new CustomPayload.Id<>(Identifier.of(CoinPurse.MOD_ID, "trade_action"));

	public static final PacketCodec<RegistryByteBuf, TradeActionPayload> CODEC = PacketCodec.tuple(
		PacketCodecs.VAR_INT, TradeActionPayload::action,
		PacketCodecs.VAR_INT, TradeActionPayload::index,
		PacketCodecs.VAR_INT, TradeActionPayload::value,
		TradeActionPayload::new
	);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
