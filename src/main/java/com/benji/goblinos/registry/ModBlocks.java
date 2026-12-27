package com.benji.goblinos.registry;

import com.benji.goblinos.common.block.TentBlock;
import com.benji.goblinos.common.block.TentPartBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import static com.benji.goblinos.Goblinos.res;

public final class ModBlocks {
    // public static final Block SANDSTONE_FLOORB = register("sandstone_floorb", new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE).strength(2.0F).requiresCorrectToolForDrops()));
    // public static final Block WINDMILL = register("windmill", new WindmillBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(100.0F).requiresCorrectToolForDrops().noOcclusion()));
    public static final Block TENT = register("tent", new TentBlock(tentProperties()));
    public static final Block TENT_PART = register("tent_part", new TentPartBlock(tentProperties().noLootTable()));


    private ModBlocks() {
    }

    public static void init() {
    }

    private static BlockBehaviour.Properties tentProperties() {
        return BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL)
                .sound(SoundType.WOOL)
                .strength(1.0F)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, res(name), block);
    }
}