package com.benji.goblinos;

import com.benji.goblinos.registry.*;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

public class Goblinos implements ModInitializer {

    public static final String MODID = "goblinos";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        GeckoLib.initialize();

        ModStructures.init();
        ModEvents.init();
        NoiseParticles.init();
        ModSounds.init();

        ModEntities.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModEffects.init();
        ModItems.init();
    }

    public static ResourceLocation res(String string) {
        return new ResourceLocation(MODID, string);
    }

}