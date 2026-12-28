package com.benji.goblinos.client;

import com.benji.goblinos.client.kick.KickClient;
import com.benji.goblinos.client.renderer.SnotlingRenderer;
import com.benji.goblinos.client.renderer.TentRenderer;
import com.benji.goblinos.registry.ModBlockEntities;
import com.benji.goblinos.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class GoblinosClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.SNOTLING, SnotlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.DIRT_BALL, ThrownItemRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CLEAN_GEO_BE, TentRenderer::new);

        NoiseWaveParticle.register();
        DirtOverlay.init();
        KickClient.init();

    }
}
