package dev.coinpurse.trade;

import dev.coinpurse.CoinWallet;
import dev.coinpurse.ModMenus;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Menu for the owner: goods cells on the left, the hotbar at the bottom to move goods in,
 * a price field, collected earnings and a button to remove the trade point.
 */
public class SellerHandler extends TradePointBaseHandler {
	private static final int HOTBAR_SLOTS = 9;

	/** Client-side constructor. */
	public SellerHandler(int syncId, PlayerInventory playerInventory) {
		this(syncId, playerInventory, null);
	}

	public SellerHandler(int syncId, PlayerInventory playerInventory, TradePointEntity entity) {
		super(ModMenus.SELLER, syncId, entity);
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			this.addSlot(new StockSlot(this.stock, i, TradeLayout.SLOT_X, TradeLayout.slotY(i)));
		}
		for (int i = 0; i < HOTBAR_SLOTS; i++) {
			this.addSlot(new Slot(playerInventory, i, TradeLayout.HOTBAR_X + i * 18, TradeLayout.HOTBAR_Y));
		}
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasStack()) {
			ItemStack original = slot.getStack();
			result = original.copy();
			if (slotIndex < TradeConfig.GOODS) {
				if (!this.insertItem(original, TradeConfig.GOODS, TradeConfig.GOODS + HOTBAR_SLOTS, true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.insertItem(original, 0, TradeConfig.GOODS, false)) {
				return ItemStack.EMPTY;
			}
			if (original.isEmpty()) {
				slot.setStack(ItemStack.EMPTY);
			} else {
				slot.markDirty();
			}
		}
		return result;
	}

	@Override
	public void handleAction(ServerPlayerEntity player, int action, int index, int value) {
		if (entity == null) {
			return;
		}
		switch (action) {
			case TradeConfig.ACTION_SET_PRICE -> setPrice(player, index, value);
			case TradeConfig.ACTION_COLLECT -> collect(player);
			case TradeConfig.ACTION_REMOVE -> removeShop(player);
			case TradeConfig.ACTION_SET_THEME -> {
				if (value >= 0 && value < TradeThemes.count()) {
					entity.setTheme(value);
				}
			}
			default -> {
			}
		}
	}

	private void setPrice(ServerPlayerEntity player, int cell, int price) {
		if (cell < 0 || cell >= TradeConfig.GOODS || price < 0) {
			return;
		}
		if (stock.getStack(cell).isEmpty()) {
			return;
		}
		int clamped = Math.min(price, TradeConfig.MAX_PRICE);
		entity.setPrice(cell, clamped);
		say(player, Text.translatable("message.coinpurse.tp.price_set", clamped));
	}

	private void collect(ServerPlayerEntity player) {
		int earned = entity.getEarnings();
		if (earned <= 0) {
			return;
		}
		int moved = CoinWallet.add(player, earned);
		if (moved > 0) {
			entity.addEarnings(-moved);
			say(player, Text.translatable("message.coinpurse.tp.collected", moved));
		} else {
			say(player, Text.translatable("message.coinpurse.tp.wallet_full"));
		}
	}

	private void removeShop(ServerPlayerEntity player) {
		for (int i = 0; i < TradeConfig.GOODS; i++) {
			ItemStack goods = stock.getStack(i);
			if (!goods.isEmpty()) {
				ItemStack copy = goods.copy();
				stock.setStack(i, ItemStack.EMPTY);
				give(player, copy);
			}
		}
		int earned = entity.getEarnings();
		if (earned > 0) {
			int moved = CoinWallet.add(player, earned);
			int rest = earned - moved;
			if (rest > 0) {
				give(player, new ItemStack(dev.coinpurse.ModItems.COIN, rest));
			}
			entity.addEarnings(-earned);
		}
		entity.discard();
		player.closeHandledScreen();
		say(player, Text.translatable("message.coinpurse.tp.removed"));
	}
}
