package com.benji.goblinos.common.entity;

import com.benji.goblinos.registry.ModEvents;
import com.benji.goblinos.registry.NoiseParticles;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SnotlingAwareness {
    private static final double HALF_CONE_COS = Math.cos(Math.toRadians(45));
    private static final double CLOSE_DETECTION_RANGE = 2.0D;
    private static final int HEARING_RADIUS = 15;
    private static final int SIGHT_RISE = 60;
    private static final int SIGHT_HOLD = 20;
    private static final int NOISE_MEMORY = 160;
    private static final int FRAME_TICKS = 3;

    private static class Suspicion {
        int sight, hold, sounds, peak = 1, frame = 1, nextFrame, lastSound = -1000;
        Vec3 source;

        boolean hear(Vec3 pos, int now) {
            if (lastSound == now) return false;
            lastSound = now;
            source = pos;
            if (sounds == 3 && (frame != 1 || peak != 1)) return true;
            sounds = Math.min(4, sounds + 1);
            peak = switch (sounds) {
                case 2 -> 4;
                case 3 -> 6;
                case 4 -> 7;
                default -> 1;
            };
            return true;
        }

        void update(boolean visible, int now) {
            if (visible && sight == SIGHT_RISE) hold++;
            else hold = 0;
            sight = Math.max(0, Math.min(SIGHT_RISE, sight + (visible ? 1 : -1)));
            if (now - lastSound > NOISE_MEMORY && sounds < 4) {
                sounds = 0;
                source = null;
                peak = 1;
            }
            if (now >= nextFrame) {
                if (frame < peak) frame++;
                else if (frame > peak) frame--;
                if (frame == peak && sounds < 4) peak = 1;
                nextFrame = now + FRAME_TICKS;
            }
        }

        int display() {
            return Math.max(sight > 0 ? 1 + sight / 10 : 0, sounds > 0 ? frame : 0);
        }
    }

    private final Map<UUID, Suspicion> players = new HashMap<>();
    private int closeWarningUntil;
    Player detected;
    Vec3 source;

    private static boolean eligible(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    void tick(SnotlingEntity mob) {
        detected = null;
        source = null;
        if (mob.getTarget() != null || mob.isStunned() || !mob.isAlive() || mob.isNoAi()) {
            players.clear();
            mob.showWarning(mob.getTarget() != null && mob.isAlive() && !mob.isStunned() && mob.tickCount < closeWarningUntil ? 7 : 0);
            return;
        }
        boolean alreadyAlert = mob.warningFrame() > 0;
        int frame = 0;
        int latest = Integer.MIN_VALUE;
        double nearest = Double.MAX_VALUE;
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        Vec3 origin = mob.getEyePosition();
        Vec3 forward = Vec3.directionFromRotation(mob.getXRot(), mob.getYHeadRot());
        for (Player p : mob.level().players()) {
            if (!eligible(p)) continue;
            double distance = mob.distanceToSqr(p);
            boolean visible = distance <= range * range && !p.isInvisible() && p.getEyePosition().subtract(origin).normalize().dot(forward) >= HALF_CONE_COS && mob.hasLineOfSight(p);
            Suspicion state = players.get(p.getUUID());
            if (state == null) {
                if (!visible) continue;
                state = new Suspicion();
                players.put(p.getUUID(), state);
            }
            state.update(visible, mob.tickCount);
            if (alreadyAlert && visible && distance <= CLOSE_DETECTION_RANGE * CLOSE_DETECTION_RANGE) {
                state.sight = SIGHT_RISE;
                state.hold = SIGHT_HOLD;
                closeWarningUntil = mob.tickCount + 6;
            }
            frame = Math.max(frame, state.display());
            if (state.source != null && state.lastSound > latest) {
                latest = state.lastSound;
                source = state.source;
            }
            if ((state.hold >= SIGHT_HOLD || state.sounds == 4 && state.frame == 7) && distance <= range * range && distance < nearest) {
                nearest = distance;
                detected = p;
            }
        }
        players.entrySet().removeIf(e -> {
            Player p = mob.level().getPlayerByUUID(e.getKey());
            return p == null || !eligible(p) || e.getValue().display() == 0 || mob.tickCount - e.getValue().lastSound > NOISE_MEMORY && e.getValue().sounds == 4;
        });
        mob.showWarning(frame);
    }

    private static void noise(ServerPlayer player, Vec3 pos, int radius) {
        if (!eligible(player)) return;
        AABB area = new AABB(BlockPos.containing(pos)).inflate(radius);
        boolean heard = false;
        for (SnotlingEntity mob : player.level().getEntitiesOfClass(SnotlingEntity.class, area, m -> m.isAlive() && !m.isNoAi() && !m.isStunned() && m.getTarget() == null && m.position().distanceToSqr(pos) <= radius * radius)) {
            heard |= mob.awareness.players.computeIfAbsent(player.getUUID(), id -> new Suspicion()).hear(pos, mob.tickCount);
        }
        if (heard) {
            player.serverLevel().sendParticles(NoiseParticles.WAVE, pos.x, pos.y + 0.65D, pos.z, 1, 0, 0, 0, 0);
        }
    }

    public static void registerEvents() {
        ModEvents.GAME_EVENT.register(SnotlingAwareness::onGameEvent);

        ModEvents.BLOCK_PLACED.register((level, player, pos, state) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                noise(serverPlayer, Vec3.atCenterOf(pos), HEARING_RADIUS);
            }
        });

        ModEvents.CONTAINER_OPEN.register((player, provider) ->
                noise(player, player.position(), HEARING_RADIUS));

        ModEvents.AFTER_ENTITY_DAMAGE.register((entity, source, amount) -> {
            if (source.getEntity() instanceof ServerPlayer player) {
                noise(player, entity.position(), HEARING_RADIUS);
            }
        });

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                noise(serverPlayer, Vec3.atCenterOf(pos), HEARING_RADIUS);
            }
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (player instanceof ServerPlayer serverPlayer) {
                noise(serverPlayer, Vec3.atCenterOf(pos), HEARING_RADIUS);
            }
            return InteractionResult.PASS;
        });
    }

    public static void onGameEvent(ServerLevel serverLevel, GameEvent event, Vec3 pos, GameEvent.Context context) {
        var cause = context.sourceEntity();
        if (cause instanceof Projectile projectile) cause = projectile.getOwner();
        if (!(cause instanceof ServerPlayer player)) return;

        if (event == GameEvent.STEP) {
            if (!player.isSteppingCarefully()) {
                noise(player, pos, player.isSprinting() ? 12 : 6);
            }
        } else if (event == GameEvent.BLOCK_PLACE
                || event == GameEvent.BLOCK_DESTROY
                || event == GameEvent.BLOCK_CHANGE
                || event == GameEvent.BLOCK_OPEN
                || event == GameEvent.BLOCK_CLOSE
                || event == GameEvent.BLOCK_ACTIVATE
                || event == GameEvent.BLOCK_DEACTIVATE
                || event == GameEvent.CONTAINER_OPEN
                || event == GameEvent.CONTAINER_CLOSE
                || event == GameEvent.PROJECTILE_SHOOT) {
            noise(player, pos, HEARING_RADIUS);
        }
    }
}
