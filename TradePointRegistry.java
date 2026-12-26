package dev.coinpurse.trade;

import dev.coinpurse.CoinPurse;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/**
 * World-level record of who owns which trade points and when each player last created one.
 * Used to enforce the per-player limit and the creation cooldown.
 */
public class TradePointRegistry extends PersistentState {
	private static final String KEY = CoinPurse.MOD_ID + "_trade_points";
	private static final int COMPOUND_TYPE = 10;

	private static final PersistentState.Type<TradePointRegistry> TYPE =
		new PersistentState.Type<>(TradePointRegistry::new, TradePointRegistry::fromNbt, null);

	private final Map<UUID, Set<UUID>> shopsByOwner = new HashMap<>();
	private final Map<UUID, Long> lastCreated = new HashMap<>();

	public static TradePointRegistry get(MinecraftServer server) {
		return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	public int count(UUID owner) {
		Set<UUID> shops = shopsByOwner.get(owner);
		return shops == null ? 0 : shops.size();
	}

	/** Milliseconds left until the owner may create another trade point (0 if allowed now). */
	public long cooldownLeftMs(UUID owner, long now) {
		Long last = lastCreated.get(owner);
		if (last == null) {
			return 0L;
		}
		return Math.max(0L, last + TradeConfig.CREATE_COOLDOWN_MS - now);
	}

	public void register(UUID owner, UUID shop, long now) {
		shopsByOwner.computeIfAbsent(owner, key -> new HashSet<>()).add(shop);
		lastCreated.put(owner, now);
		markDirty();
	}

	public void unregister(UUID owner, UUID shop) {
		Set<UUID> shops = shopsByOwner.get(owner);
		if (shops != null && shops.remove(shop)) {
			if (shops.isEmpty()) {
				shopsByOwner.remove(owner);
			}
			markDirty();
		}
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		NbtList owners = new NbtList();
		for (Map.Entry<UUID, Set<UUID>> entry : shopsByOwner.entrySet()) {
			NbtCompound owner = new NbtCompound();
			owner.putUuid("Owner", entry.getKey());
			NbtList shops = new NbtList();
			for (UUID shop : entry.getValue()) {
				NbtCompound shopTag = new NbtCompound();
				shopTag.putUuid("Id", shop);
				shops.add(shopTag);
			}
			owner.put("Shops", shops);
			owners.add(owner);
		}
		nbt.put("Owners", owners);

		NbtList times = new NbtList();
		for (Map.Entry<UUID, Long> entry : lastCreated.entrySet()) {
			NbtCompound time = new NbtCompound();
			time.putUuid("Owner", entry.getKey());
			time.putLong("Time", entry.getValue());
			times.add(time);
		}
		nbt.put("Cooldowns", times);
		return nbt;
	}

	public static TradePointRegistry fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		TradePointRegistry registry = new TradePointRegistry();

		NbtList owners = nbt.getList("Owners", COMPOUND_TYPE);
		for (int i = 0; i < owners.size(); i++) {
			NbtCompound owner = owners.getCompound(i);
			if (!owner.containsUuid("Owner")) {
				continue;
			}
			Set<UUID> shops = new HashSet<>();
			NbtList shopList = owner.getList("Shops", COMPOUND_TYPE);
			for (int j = 0; j < shopList.size(); j++) {
				NbtCompound shopTag = shopList.getCompound(j);
				if (shopTag.containsUuid("Id")) {
					shops.add(shopTag.getUuid("Id"));
				}
			}
			if (!shops.isEmpty()) {
				registry.shopsByOwner.put(owner.getUuid("Owner"), shops);
			}
		}

		NbtList times = nbt.getList("Cooldowns", COMPOUND_TYPE);
		for (int i = 0; i < times.size(); i++) {
			NbtCompound time = times.getCompound(i);
			if (time.containsUuid("Owner")) {
				registry.lastCreated.put(time.getUuid("Owner"), time.getLong("Time"));
			}
		}
		return registry;
	}
}
