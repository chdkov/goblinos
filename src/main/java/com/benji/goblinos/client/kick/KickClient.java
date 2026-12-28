package com.benji.goblinos.client.kick;

import com.benji.goblinos.common.entity.SnotlingEntity;
import com.benji.goblinos.kick.Kick;
import com.benji.goblinos.kick.KickNet;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Map;

import static com.benji.goblinos.Goblinos.res;

public final class KickClient {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final Map<Integer, KickNet.State> scenes = new HashMap<>();
    private static final ResourceLocation[] prompt = frames("gui/click_rmb", 2);
    private static final ResourceLocation[] qte = frames("particle/kick_qte", 8);
    private static final int CAMERA_RETURN_TICKS = 10;

    private static ClientLevel world;
    private static CameraType previous;
    private static CameraPose lastKickView, returnFrom;
    private static double returnStart;
    private static KickRig model;
    private static boolean useHeld, projected;
    private static float screenX, screenY;

    public record CameraPose(Vec3 position, float yaw, float pitch) {
    }

    private KickClient() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(KickNet.STATE_ID, (client, handler, buf, responseSender) -> {
            KickNet.State state = new KickNet.State(
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readByte(),
                    buf.readLong(),
                    buf.readFloat()
            );
            client.execute(() -> receive(state));
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> tick());
        WorldRenderEvents.AFTER_ENTITIES.register(KickClient::world);
        HudRenderCallback.EVENT.register(KickClient::renderHud);

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return res("kick_rig");
            }

            @Override
            public void onResourceManagerReload(@NotNull ResourceManager manager) {
                model = null;
            }
        });
    }

    private static void sendClick(KickNet.Click m) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(m.mob());
        buf.writeByte(m.phase());
        buf.writeLong(m.start());
        buf.writeVarInt(m.age());
        ClientPlayNetworking.send(KickNet.CLICK_ID, buf);
    }

    private static ResourceLocation[] frames(String path, int count) {
        var result = new ResourceLocation[count];
        for (int i = 0; i < count; i++) result[i] = res("textures/" + path + (i + 1) + ".png");
        return result;
    }

    private static KickNet.State local() {
        return mc.player == null ? null : scenes.get(mc.player.getId());
    }

    public static boolean isActive() {
        return local() != null;
    }

    private static float age(KickNet.State s, float partial) {
        return (mc.level.getGameTime() - s.start()) + partial;
    }

    private static KickRig pose(KickNet.State s, float partial) {
        if (model == null) model = new KickRig();
        model.sample(s.phase() == Kick.DONE, age(s, partial));
        return model;
    }

    private static void restore() {
        if (previous == null) return;
        mc.options.setCameraType(previous);
        returnFrom = lastKickView;
        lastKickView = null;
        returnStart = Double.NaN;
        previous = null;
        projected = false;
    }

    private static void syncLevel() {
        if (world != mc.level) {
            restore();
            returnFrom = null;
            scenes.clear();
            useHeld = false;
            world = mc.level;
        }
    }

    private static void receive(KickNet.State s) {
        syncLevel();
        if (mc.player == null) return;
        if (s.phase() == Kick.END) {
            scenes.remove(s.player());
            if (s.player() == mc.player.getId()) restore();
        } else {
            scenes.put(s.player(), s);
            if (s.player() == mc.player.getId() && previous == null) {
                returnFrom = null;
                lastKickView = null;
                previous = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
        }
    }

    private static SnotlingEntity underCursor() {
        if (mc.player != null && mc.hitResult instanceof EntityHitResult h && h.getEntity() instanceof SnotlingEntity m && Kick.canStart(mc.player, m))
            return m;
        return null;
    }

    public static boolean onUseKey() {
        if (mc.screen != null) return false;
        var scene = local();
        var target = scene == null ? underCursor() : null;
        if (scene == null && target == null) return false;
        if (useHeld) return true;
        useHeld = true;
        if (scene == null) {
            sendClick(new KickNet.Click(target.getId(), Kick.START, 0, 0));
        } else if (scene.phase() == Kick.START) {
            sendClick(new KickNet.Click(scene.mob(), Kick.DONE, scene.start(), (int) age(scene, 0)));
        }
        return true;
    }

    private static void tick() {
        syncLevel();
        if (!mc.options.keyUse.isDown()) useHeld = false;
        if (mc.level == null) return;
        scenes.entrySet().removeIf(entry -> age(entry.getValue(), 0) > (entry.getValue().phase() == Kick.START ? Kick.WINDOW_END + 20 : Kick.DONE_TICKS + 10));
        if (local() == null) {
            restore();
            return;
        }
        while (mc.options.keyTogglePerspective.consumeClick()) {
        }
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    public static void modifyInput(Input in) {
        if (local() == null) return;
        in.leftImpulse = 0;
        in.forwardImpulse = 0;
        in.jumping = false;
        in.up = in.down = in.left = in.right = false;
    }

    @Nullable
    public static CameraPose computeCamera(Camera camera, float partial) {
        var scene = local();
        if (scene == null) {
            if (returnFrom == null) return null;
            if (mc.player == null || !mc.player.isAlive() || camera.getEntity() != mc.player) {
                returnFrom = null;
                return null;
            }
            double now = (double) mc.player.tickCount + partial;
            if (Double.isNaN(returnStart)) returnStart = now;
            double t = Mth.clamp((now - returnStart) / CAMERA_RETURN_TICKS, 0.0, 1.0);
            if (t >= 1.0) {
                returnFrom = null;
                return null;
            }
            float blend = (float) (t * t * (3.0 - 2.0 * t));
            Vec3 position = returnFrom.position().lerp(camera.getPosition(), blend);
            float yaw = Mth.rotLerp(blend, returnFrom.yaw(), camera.getYRot());
            float pitch = Mth.lerp(blend, returnFrom.pitch(), camera.getXRot());
            return new CameraPose(position, yaw, pitch);
        }
        var matrix = pose(scene, partial).eyes(scene.yaw()).last().pose();
        var offset = matrix.transformPosition(new Vector3f());
        var forward = matrix.transformDirection(new Vector3f(0, 0, -1)).normalize();
        var position = mc.player.getPosition(partial).add(offset.x, offset.y, offset.z);
        float yaw = (float) -Math.toDegrees(Math.atan2(forward.x, forward.z));
        float pitch = (float) -Math.toDegrees(Math.asin(Mth.clamp(forward.y, -1, 1)));
        lastKickView = new CameraPose(position, yaw, pitch);
        return lastKickView;
    }

    private static void draw(AbstractClientPlayer p, KickNet.State s, PoseStack ps, MultiBufferSource buffers, int light, float partial, boolean first) {
        var rig = pose(s, partial);
        ps.pushPose();
        KickRig.orient(ps, s.yaw());
        rig.head.visible = !first;
        rig.root.render(ps, buffers.getBuffer(RenderType.entityCutoutNoCull(p.getSkinTextureLocation())), light, OverlayTexture.NO_OVERLAY);
        rig.head.visible = true;
        ps.popPose();
    }

    public static boolean renderPlayer(AbstractClientPlayer p, PoseStack ps, MultiBufferSource buffers, int light, float partial) {
        var s = scenes.get(p.getId());
        if (s == null) return false;
        if (p != mc.player) {
            draw(p, s, ps, buffers, light, partial, false);
        }
        return true;
    }

    private static void world(WorldRenderContext ctx) {
        var s = local();
        if (s == null || mc.level == null || mc.player == null) return;
        var ps = ctx.matrixStack();
        var eye = ctx.camera().getPosition();
        float partial = ctx.tickDelta();
        var pos = mc.player.getPosition(partial).subtract(eye);
        var buffers = mc.renderBuffers().bufferSource();
        ps.pushPose();
        ps.translate(pos.x, pos.y, pos.z);
        draw(mc.player, s, ps, buffers, LevelRenderer.getLightColor(mc.level, mc.player.blockPosition()), partial, true);
        ps.popPose();
        buffers.endBatch(RenderType.entityCutoutNoCull(mc.player.getSkinTextureLocation()));
        var mob = mc.level.getEntity(s.mob());
        projected = false;
        if (mob != null) {
            var at = mob.getPosition(partial).add(0, mob.getBbHeight() * 0.76, 0).subtract(eye);
            Vector4f v = new Vector4f((float) at.x, (float) at.y, (float) at.z, 1);
            ps.last().pose().transform(v);
            ctx.projectionMatrix().transform(v);
            if (v.w > 0.01f) {
                screenX = (1 + v.x / v.w) * 0.5f;
                screenY = (1 - v.y / v.w) * 0.5f;
                projected = true;
            }
        }
    }

    private static void renderHud(GuiGraphics g, float partial) {
        if (mc.player == null || mc.screen != null) return;
        var s = local();
        int w = g.guiWidth();
        int h = g.guiHeight();
        RenderSystem.enableBlend();
        if (s == null) {
            if (underCursor() != null) {
                var tex = prompt[(mc.player.tickCount / 10) % 2];
                g.blit(tex, w / 2 - 7, h - 47, 0, 0, 14, 16, 14, 16);
            }
        } else if (s.phase() == Kick.START) {
            int frame = (int) age(s, partial) / Kick.FRAME_TICKS;
            if (frame >= 0 && frame < qte.length) {
                int x = projected ? Mth.clamp(Math.round(screenX * w), 16, w - 16) : w / 2;
                int y = projected ? Mth.clamp(Math.round(screenY * h), 16, h - 16) : h / 2;
                g.blit(qte[frame], x - 16, y - 16, 0, 0, 32, 32, 32, 32);
            }
        }
        RenderSystem.disableBlend();
    }
}
