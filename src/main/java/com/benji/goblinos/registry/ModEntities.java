package com.benji.goblinos.registry;

import com.benji.goblinos.Goblinos;
import com.benji.goblinos.common.entity.DirtBallEntity;
import com.benji.goblinos.common.entity.SnotlingEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import static com.benji.goblinos.Goblinos.res;

public final class ModEntities {
    // public static final EntityType<HappinessEntity> HAPPINESS = register("happiness",
    //         EntityType.Builder.of(HappinessEntity::new, MobCategory.CREATURE)
    //                 .sized(0.5f, 1.0625f)
    //                 .clientTrackingRange(8));
    public static final EntityType<SnotlingEntity> SNOTLING = register("snotling",
            EntityType.Builder.of(SnotlingEntity::new, MobCategory.MONSTER)
                    .sized(0.625f, 1.125f)
                    .clientTrackingRange(8));
    public static final EntityType<DirtBallEntity> DIRT_BALL = register("dirt_ball",
            EntityType.Builder.<DirtBallEntity>of(DirtBallEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(6)
                    .updateInterval(2));

    private ModEntities() {}

    public static void init() {
        FabricDefaultAttributeRegistry.register(SNOTLING, SnotlingEntity.createAttributes());
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        var id = res(name);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(id.toString()));
    }
}