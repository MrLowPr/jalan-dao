package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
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
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("cultivation", CultivationHud::render);
    }
}
