package com.benji.goblinos.client.mixin;

import com.benji.goblinos.client.kick.KickClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerKickMixin {

    @Inject(
            method = "turnPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
            ),
            cancellable = true
    )
    private void goblinos$lockMouseDuringKick(CallbackInfo ci) {
        if (KickClient.isActive()) {
            ci.cancel();
        }
    }
}
