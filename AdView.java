package dev.coinpurse.board;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;

/** What one player sees of one ad (computed on the server for that player and sent to the client). */
public record AdView(
	boolean present,
	int state,
	String title,
	String text,
	String posterName,
	String acceptorName,
	boolean mine,
	boolean acceptedByMe,
	List<ItemStack> reward
) {
	public static final AdView EMPTY = new AdView(false, 0, "", "", "", "", false, false, List.of());

	public void write(RegistryByteBuf buf) {
		buf.writeBoolean(present);
		if (!present) {
			return;
		}
		buf.writeVarInt(state);
		buf.writeString(title);
		buf.writeString(text);
		buf.writeString(posterName);
		buf.writeString(acceptorName);
		buf.writeBoolean(mine);
		buf.writeBoolean(acceptedByMe);
		buf.writeVarInt(reward.size());
		for (ItemStack stack : reward) {
			ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, stack);
		}
	}

	public static AdView read(RegistryByteBuf buf) {
		if (!buf.readBoolean()) {
			return EMPTY;
		}
		int state = buf.readVarInt();
		String title = buf.readString();
		String text = buf.readString();
		String posterName = buf.readString();
		String acceptorName = buf.readString();
		boolean mine = buf.readBoolean();
		boolean acceptedByMe = buf.readBoolean();
		int count = buf.readVarInt();
		List<ItemStack> reward = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			reward.add(ItemStack.OPTIONAL_PACKET_CODEC.decode(buf));
		}
		return new AdView(true, state, title, text, posterName, acceptorName, mine, acceptedByMe, reward);
	}
}
