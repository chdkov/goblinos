package com.benji.goblinos.mixin;

import com.benji.goblinos.registry.ModEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntity.class, Player.class})
public class EntityDamageMixin {

    @Inject(
            method = "actuallyHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"
            )
    )
    private void goblinos$onDamage(DamageSource source, float amount, CallbackInfo ci) {
        ModEvents.AFTER_ENTITY_DAMAGE.invoker().afterDamage((LivingEntity) (Object) this, source, amount);
    }
}
