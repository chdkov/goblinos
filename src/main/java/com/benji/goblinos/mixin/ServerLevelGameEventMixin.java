package com.benji.goblinos.mixin;

import com.benji.goblinos.registry.ModEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelGameEventMixin {

    @Inject(method = "gameEvent", at = @At("TAIL"))
    private void goblinos$onGameEvent(GameEvent event, Vec3 pos, GameEvent.Context context, CallbackInfo ci) {
        ModEvents.GAME_EVENT.invoker().onGameEvent((ServerLevel) (Object) this, event, pos, context);
    }
}
