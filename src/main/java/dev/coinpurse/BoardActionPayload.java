package dev.coinpurse.board;

import dev.coinpurse.CoinPurse;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: an action in the open board menu. Title and text are only used by the create action. */
public record BoardActionPayload(int action, int index, String title, String text) implements CustomPayload {
	public static final CustomPayload.Id<BoardActionPayload> ID =
		new CustomPayload.Id<>(Identifier.of(CoinPurse.MOD_ID, "board_action"));

	public static final PacketCodec<RegistryByteBuf, BoardActionPayload> CODEC = PacketCodec.tuple(
		PacketCodecs.VAR_INT, BoardActionPayload::action,
		PacketCodecs.VAR_INT, BoardActionPayload::index,
		PacketCodecs.string(BoardConfig.MAX_TITLE * 4), BoardActionPayload::title,
		PacketCodecs.string(BoardConfig.MAX_TEXT * 4), BoardActionPayload::text,
		BoardActionPayload::new
	);

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
