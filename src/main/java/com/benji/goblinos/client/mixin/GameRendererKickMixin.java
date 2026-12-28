package com.benji.goblinos.client.mixin;

import com.benji.goblinos.client.kick.KickClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererKickMixin {

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void goblinos$hideHands(PoseStack poseStack, Camera camera, float partialTicks, CallbackInfo ci) {
        if (KickClient.isActive()) ci.cancel();
    }
}
