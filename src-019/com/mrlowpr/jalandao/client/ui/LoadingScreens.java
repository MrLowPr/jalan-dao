package com.mrlowpr.jalandao.client.ui;

import com.mojang.math.Axis;
import com.mrlowpr.jalandao.JalanDao;
import com.mrlowpr.jalandao.mixin.LevelLoadingScreenAccessor;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent.Opening;
import net.minecraftforge.client.event.ScreenEvent.Render.Pre;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "jalandao",
   value = {Dist.CLIENT}
)
public final class LoadingScreens {
   private static final ResourceLocation BACKGROUND = JalanDao.id("textures/gui/loading_bg.png");
   private static final ResourceLocation TAIJI = JalanDao.id("textures/gui/taiji.png");
   private static final int TIPS = 5;

   private LoadingScreens() {
   }

   @SubscribeEvent
   public static void opening(Opening var0) {
      if (var0.getNewScreen() instanceof TitleScreen) {
         var0.setNewScreen(new DaoTitleScreen());
      }
   }

   @SubscribeEvent
   public static void render(Pre var0) {
      Screen var1 = var0.getScreen();
      int var3 = -1;
      Object var2;
      if (var1 instanceof LevelLoadingScreen var4) {
         var2 = Component.translatable("loading.jalandao.generate");
         var3 = Mth.clamp(((LevelLoadingScreenAccessor)var4).jalandao$progress().getProgress(), 0, 100);
      } else if (var1 instanceof ReceivingLevelScreen) {
         var2 = Component.translatable("loading.jalandao.terrain");
      } else if (var1 instanceof ConnectScreen) {
         var2 = Component.translatable("loading.jalandao.connect");
      } else {
         if (!(var1 instanceof GenericDirtMessageScreen)) {
            return;
         }

         var2 = var1.getTitle();
      }

      var0.setCanceled(true);
      draw(var0.getGuiGraphics(), var1, (Component)var2, var3);

      for (GuiEventListener var5 : var1.children()) {
         if (var5 instanceof Renderable var6) {
            var6.render(var0.getGuiGraphics(), var0.getMouseX(), var0.getMouseY(), var0.getPartialTick());
         }
      }
   }

   private static void draw(GuiGraphics var0, Screen var1, Component var2, int var3) {
      int var4 = var1.width;
      int var5 = var1.height;
      Font var6 = var1.getMinecraft().font;
      var0.blit(BACKGROUND, 0, 0, var4, var5, 0.0F, 0.0F, 640, 360, 640, 360);
      var0.drawCenteredString(var6, "DAO HARMONY", var4 / 2, var5 / 2 - 70, -731526);
      var0.pose().pushPose();
      var0.pose().translate((float)var4 / 2.0F, (float)var5 / 2.0F - 26.0F, 0.0F);
      var0.pose().mulPose(Axis.ZP.rotationDegrees((float)(Util.getMillis() % 4000L) * 0.09F));
      var0.blit(TAIJI, -24, -24, 48, 48, 0.0F, 0.0F, 128, 128, 128, 128);
      var0.pose().popPose();
      var0.drawCenteredString(var6, var2, var4 / 2, var5 / 2 + 14, -1);
      if (var3 >= 0) {
         int var7 = var4 / 2 - 100;
         int var8 = var5 / 2 + 30;
         var0.fill(var7 - 1, var8 - 1, var7 + 201, var8 + 7, -7573472);
         var0.fill(var7, var8, var7 + 200, var8 + 6, -16116196);
         var0.fill(var7, var8, var7 + var3 * 2, var8 + 6, -11544392);
         var0.drawCenteredString(var6, var3 + "%", var4 / 2, var8 + 11, -3149848);
      }

      int var9 = (int)(Util.getMillis() / 5000L % 5L) + 1;
      var0.drawCenteredString(var6, Component.translatable("loading.jalandao.tip" + var9), var4 / 2, var5 - 28, -3555216);
   }
}
