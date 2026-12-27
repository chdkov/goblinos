package com.benji.goblinos.registry;

import com.benji.goblinos.Goblinos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

import static com.benji.goblinos.Goblinos.res;

public final class ModEffects {
    //     public static final MobEffect ENTROPY_EFFECT = register("entropy", new EntropyEffect());

    private ModEffects() {}

    public static void init() {
    }

    private static <T extends MobEffect> T register(String name, T effect) {
        return Registry.register(BuiltInRegistries.MOB_EFFECT, res("entropy"), effect);
    }
}