package com.benji.goblinos.mixin;

import com.benji.goblinos.registry.ModEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.OptionalInt;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMenuMixin {

    @Inject(method = "openMenu", at = @At("RETURN"))
    private void goblinos$onOpenMenu(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
        if (cir.getReturnValue().isPresent()) {
            ModEvents.CONTAINER_OPEN.invoker().onContainerOpen((ServerPlayer) (Object) this, provider);
        }
    }


}
