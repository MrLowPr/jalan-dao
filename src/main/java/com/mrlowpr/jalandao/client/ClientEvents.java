package com.mrlowpr.jalandao.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.registry.ModContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = JalanDao.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;
        while (ClientSetup.MEDITATE.consumeClick()) Net.send(Net.Action.MEDITATE);
        while (ClientSetup.BREAKTHROUGH.consumeClick()) Net.send(Net.Action.BREAKTHROUGH);
        while (ClientSetup.CAST.consumeClick()) Net.send(Net.Action.CAST);
        while (ClientSetup.CYCLE.consumeClick()) Net.send(Net.Action.CYCLE);
        while (ClientSetup.PANEL.consumeClick()) ClientHooks.openPanel();
        while (ClientSetup.GUIDE.consumeClick()) Net.send(Net.Action.GUIDE);
        ClientHooks.tickCreation();
    }

    @SubscribeEvent
    public static void displayName(PlayerEvent.NameFormat event) {
        String nick = ClientHooks.NAMES.get(event.getEntity().getUUID());
        if (nick != null && event.getEntity().level().isClientSide) event.setDisplayname(Component.literal(nick));
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientHooks.clear();
        LOWERED.clear();
    }

    /** Pemain yang badannya sedang diturunkan, supaya push dan pop selalu berpasangan. */
    private static final Set<Integer> LOWERED = new HashSet<>();

    // prioritas paling rendah: jalan setelah mod lain sempat membatalkan render
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lower(RenderPlayerEvent.Pre event) {
        int id = event.getEntity().getId();
        if (!ClientHooks.MEDITATORS.contains(id)) return;
        event.getPoseStack().pushPose();
        event.getPoseStack().translate(0, -0.52, 0);
        LOWERED.add(id);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void raise(RenderPlayerEvent.Post event) {
        if (LOWERED.remove(event.getEntity().getId())) event.getPoseStack().popPose();
    }

    /** Menggambar pedang di bawah kaki pemain yang sedang terbang. */
    @SubscribeEvent
    public static void renderSword(RenderPlayerEvent.Post event) {
        var player = event.getEntity();
        if (!ClientHooks.SWORD_FLYERS.contains(player.getId())) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        float yaw = net.minecraft.util.Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.translate(0, -0.08, 0);
        // rebahkan sprite, lalu putar supaya ujung pedang mengarah ke depan
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.mulPose(Axis.ZP.rotationDegrees(-45));
        pose.scale(2.2f, 2.2f, 2.2f);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(ModContent.FLYING_SWORD.get()),
                ItemDisplayContext.FIXED, event.getPackedLight(), OverlayTexture.NO_OVERLAY, pose,
                event.getMultiBufferSource(), player.level(), player.getId());
        pose.popPose();
    }
}
