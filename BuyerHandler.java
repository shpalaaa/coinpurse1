package dev.coinpurse.trade;

import dev.coinpurse.CoinWallet;
import dev.coinpurse.ModMenus;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Menu for customers: pick a good and buy 1 / 16 / 32 / 64 pieces. */
public class BuyerHandler extends TradePointBaseHandler {
	/** Client-side constructor. */
	public BuyerHandler(int syncId, PlayerInventory playerInventory) {
		this(syncId, playerInventory, null);
	}

	public BuyerHandler(int syncId, PlayerInventory playerInventory, TradePointEntity entity) {
		super(ModMenus.BUYER, syncId, entity);
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			this.addSlot(new DisplaySlot(this.stock, i));
		}
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public void handleAction(ServerPlayerEntity player, int action, int index, int value) {
		if (action == TradeConfig.ACTION_BUY) {
			buy(player, index, value);
		}
	}

	private void buy(ServerPlayerEntity player, int cell, int amount) {
		if (entity == null || cell < 0 || cell >= TradeConfig.GOODS) {
			return;
		}
		boolean allowedAmount = false;
		for (int option : TradeConfig.BUY_AMOUNTS) {
			if (option == amount) {
				allowedAmount = true;
			}
		}
		if (!allowedAmount) {
			return;
		}

		ItemStack stack = stock.getStack(cell);
		int price = entity.getPrice(cell);
		if (stack.isEmpty() || price < 0) {
			say(player, Text.translatable("message.coinpurse.tp.no_goods"));
			return;
		}
		if (stack.getCount() < amount) {
			say(player, Text.translatable("message.coinpurse.tp.not_enough_stock"));
			return;
		}

		long cost = (long) price * amount;
		if (cost > CoinWallet.MAX || CoinWallet.get(player) < cost) {
			say(player, Text.translatable("message.coinpurse.tp.not_enough_coins"));
			return;
		}
		if ((long) entity.getEarnings() + cost > CoinWallet.MAX) {
			say(player, Text.translatable("message.coinpurse.tp.shop_full"));
			return;
		}

		int intCost = (int) cost;
		CoinWallet.set(player, CoinWallet.get(player) - intCost);
		entity.addEarnings(intCost);

		ItemStack bought = stack.copyWithCount(amount);
		Text name = bought.getName();
		stack.decrement(amount);
		if (stack.isEmpty()) {
			stock.setStack(cell, ItemStack.EMPTY);
		} else {
			stock.markDirty();
		}
		give(player, bought);
		say(player, Text.translatable("message.coinpurse.tp.bought", amount, name, intCost));
	}
}
