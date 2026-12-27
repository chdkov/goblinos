package com.benji.goblinos.registry;

import com.benji.goblinos.common.worldgen.SnotCampStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import static com.benji.goblinos.Goblinos.res;

public class ModStructures {

    public static final StructureType<SnotCampStructure> SNOT_CAMP =
            register("snot_camp", () -> SnotCampStructure.CODEC);

    public static void init() {}

    private static <S extends Structure> StructureType<S> register(String name, StructureType<S> type) {
        return Registry.register(BuiltInRegistries.STRUCTURE_TYPE, res(name), type);
    }
}
