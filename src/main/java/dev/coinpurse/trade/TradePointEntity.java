package dev.coinpurse.trade;

import dev.coinpurse.CoinWallet;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/**
 * A trade point: a motionless, invulnerable trader that sells goods of its owner.
 * It looks like the wandering trader (the vanilla renderer is reused for now).
 */
public class TradePointEntity extends WanderingTraderEntity {
	private UUID ownerId;
	private String ownerName = "";
	private final SimpleInventory stock = new SimpleInventory(TradeConfig.GOODS);
	/** Price of one item per cell; -1 means "not for sale". */
	private final int[] prices = new int[TradeConfig.GOODS];
	/** Coins earned from sales and not yet collected by the owner. */
	private int earnings;

	public TradePointEntity(EntityType<? extends WanderingTraderEntity> type, World world) {
		super(type, world);
		Arrays.fill(prices, -1);
		this.stock.addListener(sender -> this.clearPricesOfEmptyGoods());
		this.setAiDisabled(true);
		this.setInvulnerable(true);
		this.setPersistent();
	}

	private void clearPricesOfEmptyGoods() {
		for (int i = 0; i < prices.length; i++) {
			if (stock.getStack(i).isEmpty()) {
				prices[i] = -1;
			}
		}
	}

	public UUID getOwnerId() {
		return ownerId;
	}

	public String getOwnerName() {
		return ownerName;
	}

	public void setOwner(UUID id, String name) {
		this.ownerId = id;
		this.ownerName = name;
	}

	public SimpleInventory getStock() {
		return stock;
	}

	public int getPrice(int index) {
		return prices[index];
	}

	public void setPrice(int index, int price) {
		prices[index] = price;
	}

	public int getEarnings() {
		return earnings;
	}

	public void addEarnings(int delta) {
		long value = (long) earnings + delta;
		earnings = (int) Math.max(0L, Math.min(CoinWallet.MAX, value));
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!this.getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
			TradePointBaseHandler.open(serverPlayer, this);
		}
		return ActionResult.success(this.getWorld().isClient);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	/** Called when an admin kills the trader (e.g. with /kill): spill the goods, refund earnings if possible. */
	@Override
	public void onDeath(DamageSource damageSource) {
		if (!this.getWorld().isClient) {
			ItemScatterer.spawn(this.getWorld(), this.getBlockPos(), this.stock);
			for (int i = 0; i < stock.size(); i++) {
				stock.setStack(i, ItemStack.EMPTY);
			}
			MinecraftServer server = this.getServer();
			if (server != null && ownerId != null && earnings > 0) {
				ServerPlayerEntity owner = server.getPlayerManager().getPlayer(ownerId);
				if (owner != null) {
					earnings -= CoinWallet.add(owner, earnings);
				}
			}
		}
		super.onDeath(damageSource);
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		super.remove(reason);
		if (!this.getWorld().isClient && reason.shouldDestroy() && ownerId != null) {
			MinecraftServer server = this.getServer();
			if (server != null) {
				TradePointRegistry.get(server).unregister(ownerId, this.getUuid());
			}
		}
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		if (ownerId != null) {
			nbt.putUuid("TpOwner", ownerId);
		}
		nbt.putString("TpOwnerName", ownerName);
		nbt.putInt("TpEarnings", earnings);
		nbt.putIntArray("TpPrices", prices);

		DefaultedList<ItemStack> list = DefaultedList.ofSize(TradeConfig.GOODS, ItemStack.EMPTY);
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			list.set(i, stock.getStack(i));
		}
		NbtCompound stockTag = new NbtCompound();
		Inventories.writeNbt(stockTag, list, this.getRegistryManager());
		nbt.put("TpStock", stockTag);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.containsUuid("TpOwner")) {
			ownerId = nbt.getUuid("TpOwner");
		}
		ownerName = nbt.getString("TpOwnerName");
		earnings = Math.max(0, nbt.getInt("TpEarnings"));

		DefaultedList<ItemStack> list = DefaultedList.ofSize(TradeConfig.GOODS, ItemStack.EMPTY);
		Inventories.readNbt(nbt.getCompound("TpStock"), list, this.getRegistryManager());
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			stock.setStack(i, list.get(i));
		}

		int[] saved = nbt.getIntArray("TpPrices");
		for (int i = 0; i < Math.min(saved.length, prices.length); i++) {
			prices[i] = saved[i];
		}
		clearPricesOfEmptyGoods();
	}
}
