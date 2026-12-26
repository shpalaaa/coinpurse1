package dev.coinpurse.board;

import dev.coinpurse.CoinPurse;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server -> client: the current ads of the open board, as seen by this player. */
public record BoardStatePayload(boolean canDelete, List<AdView> ads) implements CustomPayload {
	public static final CustomPayload.Id<BoardStatePayload> ID =
		new CustomPayload.Id<>(Identifier.of(CoinPurse.MOD_ID, "board_state"));

	public static final PacketCodec<RegistryByteBuf, BoardStatePayload> CODEC =
		PacketCodec.of(BoardStatePayload::write, BoardStatePayload::read);

	public void write(RegistryByteBuf buf) {
		buf.writeBoolean(canDelete);
		buf.writeVarInt(ads.size());
		for (AdView ad : ads) {
			ad.write(buf);
		}
	}

	public static BoardStatePayload read(RegistryByteBuf buf) {
		boolean canDelete = buf.readBoolean();
		int count = buf.readVarInt();
		List<AdView> ads = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			ads.add(AdView.read(buf));
		}
		return new BoardStatePayload(canDelete, ads);
	}

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}
