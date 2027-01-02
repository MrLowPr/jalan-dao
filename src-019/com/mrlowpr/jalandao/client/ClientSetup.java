package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "jalandao",
   value = {Dist.CLIENT},
   bus = Bus.MOD
)
public final class ClientSetup {
   private static final String CATEGORY = "key.categories.jalandao";
   public static final KeyMapping MEDITATE = key("meditate", 77);
   public static final KeyMapping BREAKTHROUGH = key("breakthrough", 75);
   public static final KeyMapping CAST = key("cast", 82);
   public static final KeyMapping CYCLE = key("cycle", 90);
   public static final KeyMapping PANEL = key("panel", 71);
   public static final KeyMapping GUIDE = key("guide", 72);

   private ClientSetup() {
   }

   private static KeyMapping key(String var0, int var1) {
      return new KeyMapping("key.jalandao." + var0, Type.KEYSYM, var1, "key.categories.jalandao");
   }

   @SubscribeEvent
   public static void keys(RegisterKeyMappingsEvent var0) {
      var0.register(MEDITATE);
      var0.register(BREAKTHROUGH);
      var0.register(CAST);
      var0.register(CYCLE);
      var0.register(PANEL);
      var0.register(GUIDE);
   }

   @SubscribeEvent
   public static void layers(RegisterLayerDefinitions var0) {
      for (BeastKind var4 : BeastKind.values()) {
         var0.registerLayerDefinition(BeastModel.layer(var4), () -> BeastModel.create(var4));
      }

      var0.registerLayerDefinition(BossModels.TIGER, BossModels::tiger);
      var0.registerLayerDefinition(BossModels.REMNANT, BossModels::remnant);
      var0.registerLayerDefinition(BossModels.ELDER, BossModels::elder);
      var0.registerLayerDefinition(BossModels.CULTIVATOR, CultivatorModel::create);
   }

   @SubscribeEvent
   public static void renderers(RegisterRenderers var0) {
      for (BeastKind var4 : BeastKind.values()) {
         var0.registerEntityRenderer(ModEntities.beast(var4), var1 -> new BeastRenderer(var1, var4));
      }

      var0.registerEntityRenderer((EntityType)ModEntities.CULTIVATOR.get(), CultivatorRenderer::new);
      var0.registerEntityRenderer((EntityType)ModEntities.JADE_TIGER.get(), BossRenderers.Tiger::new);
      var0.registerEntityRenderer(
         (EntityType)ModEntities.TOMB_REMNANT.get(), var0x -> new BossRenderers.Robed(var0x, BossModels.REMNANT, "tomb_remnant", 1.05F)
      );
      var0.registerEntityRenderer((EntityType)ModEntities.BLOOD_ELDER.get(), var0x -> new BossRenderers.Robed(var0x, BossModels.ELDER, "blood_elder", 1.35F));
   }

   @SubscribeEvent
   public static void overlays(RegisterGuiOverlaysEvent var0) {
      var0.registerAboveAll("cultivation", CultivationHud::render);
   }
}
