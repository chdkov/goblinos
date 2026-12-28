package com.benji.goblinos.registry;

import com.benji.goblinos.common.block.TentBlock;
import com.benji.goblinos.common.entity.SnotlingAwareness;
import com.benji.goblinos.common.entity.SnotlingEntity;
import com.benji.goblinos.kick.Kick;
import com.benji.goblinos.kick.KickNet;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ModEvents {

    public static final Event<GameEventCallback> GAME_EVENT = EventFactory.createArrayBacked(
            GameEventCallback.class,
            listeners -> (level, event, pos, context) -> {
                for (GameEventCallback listener : listeners) {
                    listener.onGameEvent(level, event, pos, context);
                }
            }
    );

    public static final Event<BlockPlacedCallback> BLOCK_PLACED = EventFactory.createArrayBacked(
            BlockPlacedCallback.class,
            listeners -> (level, player, pos, state) -> {
                for (BlockPlacedCallback listener : listeners) {
                    listener.onBlockPlaced(level, player, pos, state);
                }
            }
    );

    public static final Event<ContainerOpenCallback> CONTAINER_OPEN = EventFactory.createArrayBacked(
            ContainerOpenCallback.class,
            listeners -> (player, provider) -> {
                for (ContainerOpenCallback listener : listeners) {
                    listener.onContainerOpen(player, provider);
                }
            }
    );

    public static final Event<AfterEntityDamageCallback> AFTER_ENTITY_DAMAGE = EventFactory.createArrayBacked(
            AfterEntityDamageCallback.class,
            listeners -> (entity, source, amount) -> {
                for (AfterEntityDamageCallback listener : listeners) {
                    listener.afterDamage(entity, source, amount);
                }
            }
    );

    private ModEvents() {
    }

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(SnotlingEntity::onPlayerDeath);
        SnotlingAwareness.registerEvents();
        TentBlock.registerEvents();
        Kick.init();
        KickNet.init();
    }

    @FunctionalInterface
    public interface GameEventCallback {
        void onGameEvent(ServerLevel level, GameEvent event, Vec3 pos, GameEvent.Context context);
    }

    @FunctionalInterface
    public interface BlockPlacedCallback {
        void onBlockPlaced(Level level, @Nullable Player player, BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    public interface ContainerOpenCallback {
        void onContainerOpen(ServerPlayer player, MenuProvider provider);
    }

    @FunctionalInterface
    public interface AfterEntityDamageCallback {
        void afterDamage(LivingEntity entity, DamageSource source, float amount);
    }
}
