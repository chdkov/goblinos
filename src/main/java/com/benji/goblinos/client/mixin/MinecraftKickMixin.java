package com.benji.goblinos.client.mixin;

import com.benji.goblinos.client.kick.KickClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftKickMixin {

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void goblinos$onUseItem(CallbackInfo ci) {
        if (KickClient.onUseKey()) ci.cancel();
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void goblinos$onStartAttack(CallbackInfoReturnable<Boolean> cir) {
        if (KickClient.isActive()) cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void goblinos$onContinueAttack(boolean leftClick, CallbackInfo ci) {
        if (leftClick && KickClient.isActive()) ci.cancel();
    }

    @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void goblinos$onPickBlock(CallbackInfo ci) {
        if (KickClient.isActive()) ci.cancel();
    }
}
