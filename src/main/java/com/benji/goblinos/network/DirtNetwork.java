package com.benji.goblinos.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import static com.benji.goblinos.Goblinos.res;

public final class DirtNetwork {

    public static final ResourceLocation SPLAT_ID = res("dirt_splat");

    private DirtNetwork() {
    }

    public static void splash(ServerPlayer player) {
        ServerPlayNetworking.send(player, SPLAT_ID, PacketByteBufs.empty());
    }
}
