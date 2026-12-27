package com.benji.goblinos.registry;

import com.benji.goblinos.common.entity.SnotlingEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

public class ModEvents {

    private ModEvents() {}

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(SnotlingEntity::onPlayerDeath);
    }

}
