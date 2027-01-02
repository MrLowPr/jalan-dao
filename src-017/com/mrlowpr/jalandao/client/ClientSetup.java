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

   private static KeyMapping key(String name, int code) {
      return new KeyMapping("key.jalandao." + name, Type.KEYSYM, code, "key.categories.jalandao");
   }

   @SubscribeEvent
   public static void keys(RegisterKeyMappingsEvent event) {
      event.register(MEDITATE);
      event.register(BREAKTHROUGH);
      event.register(CAST);
      event.register(CYCLE);
      event.register(PANEL);
      event.register(GUIDE);
   }

   @SubscribeEvent
   public static void layers(RegisterLayerDefinitions event) {
      for (BeastKind kind : BeastKind.values()) {
         event.registerLayerDefinition(BeastModel.layer(kind), () -> BeastModel.create(kind));
      }

      event.registerLayerDefinition(BossModels.TIGER, BossModels::tiger);
      event.registerLayerDefinition(BossModels.REMNANT, BossModels::remnant);
      event.registerLayerDefinition(BossModels.ELDER, BossModels::elder);
      event.registerLayerDefinition(BossModels.CULTIVATOR, CultivatorModel::create);
   }

   @SubscribeEvent
   public static void renderers(RegisterRenderers event) {
      for (BeastKind kind : BeastKind.values()) {
         event.registerEntityRenderer(ModEntities.beast(kind), context -> new BeastRenderer(context, kind));
      }

      event.registerEntityRenderer((EntityType)ModEntities.CULTIVATOR.get(), CultivatorRenderer::new);
      event.registerEntityRenderer((EntityType)ModEntities.JADE_TIGER.get(), BossRenderers.Tiger::new);
      event.registerEntityRenderer(
         (EntityType)ModEntities.TOMB_REMNANT.get(), context -> new BossRenderers.Robed(context, BossModels.REMNANT, "tomb_remnant", 1.05F)
      );
      event.registerEntityRenderer(
         (EntityType)ModEntities.BLOOD_ELDER.get(), context -> new BossRenderers.Robed(context, BossModels.ELDER, "blood_elder", 1.35F)
      );
   }

   @SubscribeEvent
   public static void overlays(RegisterGuiOverlaysEvent event) {
      event.registerAboveAll("cultivation", CultivationHud::render);
   }
}
