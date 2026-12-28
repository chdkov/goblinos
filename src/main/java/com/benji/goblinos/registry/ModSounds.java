package com.benji.goblinos.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import static com.benji.goblinos.Goblinos.res;

public final class ModSounds {

    // public static final SoundEvent MAGNETIC = register("magnetic");

    private ModSounds() {
    }

    public static void init() {
    }

    private static SoundEvent register(String name) {
        var id = res(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
}
