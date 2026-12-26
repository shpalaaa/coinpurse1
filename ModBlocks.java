package dev.coinpurse;

import dev.coinpurse.board.BulletinBoardBlock;
import dev.coinpurse.board.BulletinBoardBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
	public static final Block BULLETIN_BOARD = Registry.register(
		Registries.BLOCK,
		Identifier.of(CoinPurse.MOD_ID, "bulletin_board"),
		new BulletinBoardBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.OAK_TAN)
				.strength(2.0F)
				.sounds(BlockSoundGroup.WOOD)
				.nonOpaque()
		)
	);

	public static final Item BULLETIN_BOARD_ITEM = Registry.register(
		Registries.ITEM,
		Identifier.of(CoinPurse.MOD_ID, "bulletin_board"),
		new BlockItem(BULLETIN_BOARD, new Item.Settings())
	);

	public static final BlockEntityType<BulletinBoardBlockEntity> BULLETIN_BOARD_ENTITY = Registry.register(
		Registries.BLOCK_ENTITY_TYPE,
		Identifier.of(CoinPurse.MOD_ID, "bulletin_board"),
		BlockEntityType.Builder.create(BulletinBoardBlockEntity::new, BULLETIN_BOARD).build(null)
	);

	private ModBlocks() {
	}

	/** Calling this loads the class so the block, its item and its block entity get registered. */
	public static void register() {
	}
}
