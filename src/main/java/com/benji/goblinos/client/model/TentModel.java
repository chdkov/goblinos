package com.benji.goblinos.client.model;

import com.benji.goblinos.common.block.entity.CleanGeoBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

import static com.benji.goblinos.Goblinos.res;

public class TentModel extends GeoModel<CleanGeoBlockEntity> {
    @Override
    public ResourceLocation getModelResource(CleanGeoBlockEntity animatable) {
        return res("geo/tent.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(CleanGeoBlockEntity animatable) {
        return res("textures/block/tent.png");
    }

    @Override
    public ResourceLocation getAnimationResource(CleanGeoBlockEntity animatable) {
        return res("animations/tent.animation.json");
    }
}