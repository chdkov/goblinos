package com.benji.goblinos.kick;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import static com.benji.goblinos.Goblinos.res;

public final class KickNet {
    public static final ResourceLocation CLICK_ID = res("kick_click");
    public static final ResourceLocation STATE_ID =  res("kick_state");

    public record Click(int mob, int phase, long start, int age) {
    }

    public record State(int player, int mob, int phase, long start, float yaw) {
    }

    private KickNet() {
    }

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(CLICK_ID, (server, player, handler, buf, responseSender) -> {
            Click msg = new Click(buf.readVarInt(), buf.readByte(), buf.readLong(), buf.readVarInt());
            server.execute(() -> Kick.click(player, msg));
        });
    }

    static void broadcast(ServerPlayer p, State s) {
        send(p, s);
        for (ServerPlayer viewer : PlayerLookup.tracking(p)) {
            if (viewer != p) {
                send(viewer, s);
            }
        }
    }

    static void send(ServerPlayer p, State s) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(s.player());
        buf.writeVarInt(s.mob());
        buf.writeByte(s.phase());
        buf.writeLong(s.start());
        buf.writeFloat(s.yaw());
        ServerPlayNetworking.send(p, STATE_ID, buf);
    }
}