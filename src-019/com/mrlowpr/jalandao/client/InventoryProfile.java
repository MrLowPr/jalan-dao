package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.PlayerProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent.Render.Post;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao",
   value = {Dist.CLIENT}
)
public final class InventoryProfile {
   private InventoryProfile() {
   }

   @SubscribeEvent
   public static void render(Post var0) {
      if (var0.getScreen() instanceof InventoryScreen var1) {
         Font var12 = Minecraft.getInstance().font;
         CultivationData var3 = ClientHooks.data;
         PlayerProfile var4 = PlayerProfile.from(var3);
         GuiGraphics var5 = var0.getGuiGraphics();
         int var6 = var1.getGuiLeft();
         int var7 = var1.getGuiTop() - 28;
         int var8 = var1.getXSize();
         var5.fill(var6, var7, var6 + var8, var7 + 27, -267050974);
         var5.fill(var6, var7, var6 + var8, var7 + 1, -4743065);
         MutableComponent var9 = Component.translatable("screen.jalandao.profile.title", new Object[]{var4.title().label()});
         MutableComponent var10 = Component.translatable("screen.jalandao.profile.job", new Object[]{var4.job().label()});
         var5.drawString(var12, var9, var6 + 6, var7 + 4, -988972);
         var5.drawString(var12, var10, var6 + 6, var7 + 15, -988972);
         if (var4.title().bonus() > 0) {
            MutableComponent var11 = Component.translatable("screen.jalandao.profile.bonus", new Object[]{var4.title().bonus()});
            var5.drawString(var12, var11, var6 + var8 - var12.width(var11) - 6, var7 + 15, -6693974);
         }
      }
   }
}
