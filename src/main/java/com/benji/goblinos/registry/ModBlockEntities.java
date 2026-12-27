package com.benji.goblinos.registry;

import com.benji.goblinos.common.block.entity.CleanGeoBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import static com.benji.goblinos.Goblinos.res;

public final class ModBlockEntities {
    // public static final BlockEntityType<ExampleBlockEntity> EXAMPLE_BE = register("example",
    //         FabricBlockEntityTypeBuilder.create(ExampleBlockEntity::new, ModBlocks.EXAMPLE).build());
    // public static final BlockEntityType<ExampleSignBlockEntity> EXAMPLE_SIGN_BE = register("example_sign",
    //         FabricBlockEntityTypeBuilder.create(ExampleSignBlockEntity::new, ModBlocks.EXAMPLE_SIGN, ModBlocks.EXAMPLE_WALL_SIGN).build());
    public static final BlockEntityType<CleanGeoBlockEntity> CLEAN_GEO_BE = register("clean_geo",
            FabricBlockEntityTypeBuilder.create(CleanGeoBlockEntity::new, ModBlocks.TENT).build());

    private ModBlockEntities() {
    }

    public static void init() {
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType<T> type) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, res(name), type);
    }
}