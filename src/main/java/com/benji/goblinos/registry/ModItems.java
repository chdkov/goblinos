package com.benji.goblinos.registry;

import com.benji.goblinos.Goblinos;
import com.benji.goblinos.common.item.DirtBallItem;
import com.benji.goblinos.common.item.GeoBlockItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.List;

import static com.benji.goblinos.Goblinos.MODID;
import static com.benji.goblinos.Goblinos.res;


public final class ModItems {

    private static final List<Item> ALL_ITEMS = new ArrayList<>();

    // public static final Item LILY_ITEM = register("lily", new PlaceOnWaterBlockItem(ModBlocks.LILY, new Item.Properties()));
    // public static final Item PIPUS_ITEM = register("pipus", new BlockItem(ModBlocks.PIPUS, new Item.Properties()));
    // public static final Item WINDMILL_ITEM = register("windmill", new GeoBlockItem(ModBlocks.WINDMILL, new Item.Properties(), new ResourceLocation(MODID, "geo/windmill.geo.json"), new ResourceLocation(MODID, "textures/block/windmill.png"), new ResourceLocation(MODID, "animations/windmill.animation.json"), new ResourceLocation(MODID, "textures/block/empty.png")));
    // public static final Item WAR_CORE = register("war_core", new WarCoreItem(new Item.Properties().stacksTo(1)));

    public static final Item SNOTLING_SPAWN_EGG = register("snotling_spawn_egg",
            new SpawnEggItem(ModEntities.SNOTLING, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    public static final Item DIRT_BALL = register("dirt_ball",
            new DirtBallItem(new Item.Properties().stacksTo(16)));

    public static final Item TENT_ITEM = register("tent",
            new GeoBlockItem(
                    ModBlocks.TENT,
                    new Item.Properties().stacksTo(1),
                    res("geo/tent.geo.json"),
                    res("textures/block/tent.png"),
                    res("animations/tent.animation.json"),
                    res("textures/block/empty.png")
            ));

    public static final Item BOOTS = register("boots",
            new Item(new Item.Properties().stacksTo(16)));

    public static final Item DIRT_WORM = register("dirt_worm",
            new Item(new Item.Properties().stacksTo(64)));

    public static final Item TENT_FABRIC = register("tent_fabric",
            new Item(new Item.Properties().stacksTo(16)));

    public static final CreativeModeTab MAIN_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            res("main_tab"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(SNOTLING_SPAWN_EGG))
                    .title(Component.translatable("creativetab." + MODID + ".main"))
                    .displayItems((parameters, output) -> {
                        for (Item item : ALL_ITEMS) {
                            output.accept(item);
                        }
                    })
                    .build()
    );

    private ModItems() {}

    public static void init() {
    }

    private static <T extends Item> T register(String name, T item) {
        T registered = Registry.register(BuiltInRegistries.ITEM, res(name), item);
        ALL_ITEMS.add(registered);
        return registered;
    }
}
