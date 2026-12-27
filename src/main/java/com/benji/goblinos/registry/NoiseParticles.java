package com.benji.goblinos.registry;

import com.benji.goblinos.Goblinos;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;


public final class NoiseParticles {

    public static final SimpleParticleType WAVE = Registry.register(
            BuiltInRegistries.PARTICLE_TYPE,
            Goblinos.res("noise_wave"),
            FabricParticleTypes.simple(false)
    );

    private NoiseParticles() {
    }

    public static void init() {
    }
}
