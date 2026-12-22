package dev.coinpurse;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModItems {
	/** Монета: coinpurse:coin */
	public static final Item COIN = Registry.register(
		Registries.ITEM,
		Identifier.of(CoinPurse.MOD_ID, "coin"),
		new Item(new Item.Settings())
	);

	public static final ItemGroup GROUP = Registry.register(
		Registries.ITEM_GROUP,
		Identifier.of(CoinPurse.MOD_ID, "main"),
		FabricItemGroup.builder()
			.icon(() -> new ItemStack(COIN))
			.displayName(Text.translatable("itemGroup.coinpurse.main"))
			.entries((context, entries) -> entries.add(COIN))
			.build()
	);

	private ModItems() {
	}

	/** Вызов нужен, чтобы класс загрузился и предметы зарегистрировались. */
	public static void register() {
	}
}
