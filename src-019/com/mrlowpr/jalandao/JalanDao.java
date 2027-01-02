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

@Mod("jalandao")
public class JalanDao {
   public static final String MODID = "jalandao";

   public JalanDao() {
      IEventBus var1 = FMLJavaModLoadingContext.get().getModEventBus();
      ModContent.register(var1);
      ModEntities.register(var1);
      ModSounds.register(var1);
      ModWorldgen.STRUCTURE_TYPES.register(var1);
      ModWorldgen.FEATURES.register(var1);
      Net.register();
      Protection.init();
   }

   public static ResourceLocation id(String var0) {
      return new ResourceLocation("jalandao", var0);
   }
}
