package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.beast.BeastKind;
import com.mrlowpr.jalandao.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = JalanDao.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private static final String CATEGORY = "key.categories.jalandao";
    public static final KeyMapping MEDITATE = key("meditate", GLFW.GLFW_KEY_M);
    public static final KeyMapping BREAKTHROUGH = key("breakthrough", GLFW.GLFW_KEY_K);
    public static final KeyMapping CAST = key("cast", GLFW.GLFW_KEY_R);
    public static final KeyMapping CYCLE = key("cycle", GLFW.GLFW_KEY_Z);
    public static final KeyMapping PANEL = key("panel", GLFW.GLFW_KEY_G);

    public static final KeyMapping GUIDE = key("guide", GLFW.GLFW_KEY_H);

    private ClientSetup() {}

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.jalandao." + name, InputConstants.Type.KEYSYM, code, CATEGORY);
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
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (BeastKind kind : BeastKind.values()) {
            event.registerLayerDefinition(BeastModel.layer(kind), () -> BeastModel.create(kind));
        }
        event.registerLayerDefinition(BossModels.TIGER, BossModels::tiger);
        event.registerLayerDefinition(BossModels.REMNANT, BossModels::remnant);
        event.registerLayerDefinition(BossModels.ELDER, BossModels::elder);
        event.registerLayerDefinition(BossModels.CULTIVATOR, CultivatorModel::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (BeastKind kind : BeastKind.values()) {
            event.registerEntityRenderer(ModEntities.beast(kind), context -> new BeastRenderer(context, kind));
        }
        event.registerEntityRenderer(ModEntities.CULTIVATOR.get(), CultivatorRenderer::new);
        event.registerEntityRenderer(ModEntities.JADE_TIGER.get(), BossRenderers.Tiger::new);
        event.registerEntityRenderer(ModEntities.TOMB_REMNANT.get(),
                context -> new BossRenderers.Robed<>(context, BossModels.REMNANT, "tomb_remnant", 1.05f));
        event.registerEntityRenderer(ModEntities.BLOOD_ELDER.get(),
                context -> new BossRenderers.Robed<>(context, BossModels.ELDER, "blood_elder", 1.35f));
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("cultivation", CultivationHud::render);
    }
}
