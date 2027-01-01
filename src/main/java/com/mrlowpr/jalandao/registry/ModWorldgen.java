package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.worldgen.GroundedStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModWorldgen {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, JalanDao.MODID);

    public static final RegistryObject<StructureType<GroundedStructure>> GROUNDED =
            STRUCTURE_TYPES.register("grounded", () -> () -> GroundedStructure.CODEC);

    private ModWorldgen() {}
}
