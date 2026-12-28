package com.benji.goblinos.client;

import com.benji.goblinos.registry.NoiseParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public final class NoiseWaveParticle extends TextureSheetParticle {
    private static final int FRAMES = 8;
    private static final int TICKS_PER_FRAME = 2;
    private final SpriteSet sprites;

    private NoiseWaveParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        lifetime = FRAMES * TICKS_PER_FRAME;
        quadSize = 0.34F;
        hasPhysics = false;
        setSprite(sprites.get(0, FRAMES - 1));
    }

    public static void register() {
        ParticleFactoryRegistry.getInstance().register(
                NoiseParticles.WAVE,
                sprites -> (type, level, x, y, z, vx, vy, vz) -> new NoiseWaveParticle(level, x, y, z, sprites)
        );
    }

    @Override
    public void tick() {
        if (++age >= lifetime) remove();
        else setSprite(sprites.get(age / TICKS_PER_FRAME, FRAMES - 1));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }
}
