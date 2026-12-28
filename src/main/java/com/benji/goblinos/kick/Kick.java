package com.benji.goblinos.kick;

import com.benji.goblinos.common.entity.SnotlingEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Kick {
    public static final int FRAME_TICKS = 6, WINDOW_END = 8 * FRAME_TICKS, DONE_TICKS = 30;
    public static final int START = 1, DONE = 2, END = 0;
    private static final int IMPACT = 6;
    private static final Map<UUID, Session> active = new HashMap<>();

    private Kick() {
    }

    private static class Session {
        final SnotlingEntity mob;
        final Vec3 anchor, direction;
        final float yaw;
        int phase = START;
        long since;
        boolean impacted;

        Session(ServerPlayer p, SnotlingEntity mob) {
            this.mob = mob;
            anchor = p.position();
            direction = mob.position().subtract(anchor).multiply(1, 0, 1).normalize();
            yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
            since = p.level().getGameTime();
        }
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Kick::tickServer);

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, viewer) -> {
            if (trackedEntity instanceof ServerPlayer actor) {
                Session s = active.get(actor.getUUID());
                if (s != null) KickNet.send(viewer, state(actor, s, s.phase));
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            Session s = active.remove(handler.getPlayer().getUUID());
            if (s != null && !s.impacted) s.mob.holdForKick(false);
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> active.clear());
    }

    public static boolean canStart(Player player, SnotlingEntity mob) {
        if (!player.isShiftKeyDown() || player.isSpectator() || !player.isAlive() || player.isPassenger() || !mob.isAlive() || !mob.onGround() || mob.isPassenger() || mob.kickHeld() || mob.isStunned() || mob.isClimbing() || mob.isInWaterOrBubble() || player.distanceToSqr(mob) > 2.6 * 2.6 || !player.hasLineOfSight(mob))
            return false;
        Vec3 toPlayer = player.position().subtract(mob.position()).multiply(1, 0, 1).normalize();
        return toPlayer.dot(Vec3.directionFromRotation(0, mob.getYRot())) < -0.5;
    }

    static void click(ServerPlayer p, KickNet.Click click) {
        Session s = active.get(p.getUUID());
        if (s == null) {
            if (click.phase() != START || !(p.level().getEntity(click.mob()) instanceof SnotlingEntity mob) || !canStart(p, mob))
                return;
            Vec3 eye = p.getEyePosition();
            if (mob.getBoundingBox().inflate(0.15).clip(eye, eye.add(p.getLookAngle().scale(4))).isEmpty()) return;
            s = new Session(p, mob);
            active.put(p.getUUID(), s);
            mob.holdForKick(true);
            publish(p, s);
        } else if (s.phase == START && click.phase() == DONE && click.mob() == s.mob.getId() && click.start() == s.since) {
            long age = p.level().getGameTime() - s.since;
            int grace = Math.min(6, Math.max(1, (p.latency + 49) / 50 + 1));
            if (age < 5 * FRAME_TICKS || age >= WINDOW_END + grace || click.age() < 5 * FRAME_TICKS || click.age() >= WINDOW_END || Math.abs(age - click.age()) > grace + 2) {
                finish(p, s);
                return;
            }
            s.phase = DONE;
            s.since = p.level().getGameTime();
            publish(p, s);
        }
    }

    private static KickNet.State state(ServerPlayer p, Session s, int phase) {
        return new KickNet.State(p.getId(), s.mob.getId(), phase, s.since, s.yaw);
    }

    private static void publish(ServerPlayer p, Session s) {
        KickNet.broadcast(p, state(p, s, s.phase));
    }

    private static void finish(ServerPlayer p, Session s) {
        if (!s.impacted && s.mob.kickHeld()) s.mob.holdForKick(false);
        active.remove(p.getUUID());
        KickNet.broadcast(p, state(p, s, END));
    }

    private static void tickServer(MinecraftServer server) {
        if (active.isEmpty()) return;
        for (UUID uuid : List.copyOf(active.keySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(uuid);
            if (p == null) {
                Session removed = active.remove(uuid);
                if (removed != null && !removed.impacted) removed.mob.holdForKick(false);
                continue;
            }
            tickPlayer(p);
        }
    }

    private static void tickPlayer(ServerPlayer p) {
        Session s = active.get(p.getUUID());
        if (s == null) return;
        long age = p.level().getGameTime() - s.since;
        if (!p.isAlive() || p.isSpectator() || p.isPassenger() || p.level() != s.mob.level() || p.distanceToSqr(s.anchor) > 0.55 * 0.55 || (!s.impacted && (!s.mob.isAlive() || !s.mob.kickHeld())) || age >= (s.phase == START ? WINDOW_END + 6 : DONE_TICKS)) {
            finish(p, s);
            return;
        }
        if (s.phase != DONE || s.impacted || age < IMPACT) return;
        s.impacted = true;
        SnotlingEntity mob = s.mob;
        mob.holdForKick(false);
        for (var other : p.level().getEntitiesOfClass(SnotlingEntity.class, mob.getBoundingBox().inflate(5), m -> m != mob && m.isAlive() && !m.kickHeld() && m.distanceToSqr(mob) <= 25)) {
            Vec3 away = other.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            other.knockIntoStun(away.lengthSqr() < 0.01 ? s.direction : away);
        }
        mob.invulnerableTime = 0;
        mob.hurt(p.damageSources().playerAttack(p), Float.MAX_VALUE);
        mob.launchFromKick(s.direction);
    }
}