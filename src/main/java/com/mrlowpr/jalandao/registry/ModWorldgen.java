package com.mrlowpr.jalandao.registry;

import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.worldgen.GroundedStructure;
import com.mrlowpr.jalandao.herb.HerbFeature;
import com.mrlowpr.jalandao.worldgen.map.MapFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModWorldgen {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, JalanDao.MODID);

    public static final RegistryObject<StructureType<GroundedStructure>> GROUNDED =
            STRUCTURE_TYPES.register("grounded", () -> () -> GroundedStructure.CODEC);

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, JalanDao.MODID);

    public static final RegistryObject<HerbFeature> HERBS =
            FEATURES.register("tanaman_obat", () -> new HerbFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<MapFeature> MAP =
            FEATURES.register("peta", () -> new MapFeature(NoneFeatureConfiguration.CODEC));

    private ModWorldgen() {}
}
