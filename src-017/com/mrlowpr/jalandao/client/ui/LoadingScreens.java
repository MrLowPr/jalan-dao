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
   public static void opening(Opening event) {
      if (event.getNewScreen() instanceof TitleScreen) {
         event.setNewScreen(new DaoTitleScreen());
      }
   }

   @SubscribeEvent
   public static void render(Pre event) {
      Screen screen = event.getScreen();
      int progress = -1;
      Component status;
      if (screen instanceof LevelLoadingScreen loading) {
         status = Component.translatable("loading.jalandao.generate");
         progress = Mth.clamp(((LevelLoadingScreenAccessor)loading).jalandao$progress().getProgress(), 0, 100);
      } else if (screen instanceof ReceivingLevelScreen) {
         status = Component.translatable("loading.jalandao.terrain");
      } else if (screen instanceof ConnectScreen) {
         status = Component.translatable("loading.jalandao.connect");
      } else {
         if (!(screen instanceof GenericDirtMessageScreen)) {
            return;
         }

         status = screen.getTitle();
      }

      event.setCanceled(true);
      draw(event.getGuiGraphics(), screen, status, progress);

      for (GuiEventListener child : screen.children()) {
         if (child instanceof Renderable widget) {
            widget.render(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
         }
      }
   }

   private static void draw(GuiGraphics g, Screen screen, Component status, int progress) {
      int width = screen.width;
      int height = screen.height;
      Font font = screen.getMinecraft().font;
      g.blit(BACKGROUND, 0, 0, width, height, 0.0F, 0.0F, 640, 360, 640, 360);
      g.drawCenteredString(font, "DAO HARMONY", width / 2, height / 2 - 70, -731526);
      g.pose().pushPose();
      g.pose().translate((float)width / 2.0F, (float)height / 2.0F - 26.0F, 0.0F);
      g.pose().mulPose(Axis.ZP.rotationDegrees((float)(Util.getMillis() % 4000L) * 0.09F));
      g.blit(TAIJI, -24, -24, 48, 48, 0.0F, 0.0F, 128, 128, 128, 128);
      g.pose().popPose();
      g.drawCenteredString(font, status, width / 2, height / 2 + 14, -1);
      if (progress >= 0) {
         int x = width / 2 - 100;
         int y = height / 2 + 30;
         g.fill(x - 1, y - 1, x + 201, y + 7, -7573472);
         g.fill(x, y, x + 200, y + 6, -16116196);
         g.fill(x, y, x + progress * 2, y + 6, -11544392);
         g.drawCenteredString(font, progress + "%", width / 2, y + 11, -3149848);
      }

      int tip = (int)(Util.getMillis() / 5000L % 5L) + 1;
      g.drawCenteredString(font, Component.translatable("loading.jalandao.tip" + tip), width / 2, height - 28, -3555216);
   }
}
