package com.mrlowpr.jalandao;

import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.protection.Protection;
import com.mrlowpr.jalandao.registry.ModContent;
import com.mrlowpr.jalandao.registry.ModEntities;
import com.mrlowpr.jalandao.registry.ModSounds;
import com.mrlowpr.jalandao.registry.ModWorldgen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(JalanDao.MODID)
public class JalanDao {
    public static final String MODID = "jalandao";

    public JalanDao() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContent.register(bus);
        ModEntities.register(bus);
        ModSounds.register(bus);
        ModWorldgen.STRUCTURE_TYPES.register(bus);
        ModWorldgen.FEATURES.register(bus);
        Net.register();
        Protection.init();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
