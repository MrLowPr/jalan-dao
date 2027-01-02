package com.mrlowpr.jalandao.client.ui;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.fml.ModList;

public class DaoTitleScreen extends Screen {
   private static final ResourceLocation BACKGROUND = JalanDao.id("textures/gui/menu_bg.png");

   public DaoTitleScreen() {
      super(Component.literal("Dao Harmony"));
   }

   protected void init() {
      int var1 = this.width / 2 - 100;
      int var2 = this.height / 4 + 48;
      this.button("menu.jalandao.singleplayer", var1, var2, 200, () -> this.minecraft.setScreen(new SelectWorldScreen(this)));
      this.button(
         "menu.jalandao.multiplayer",
         var1,
         var2 + 24,
         200,
         () -> this.minecraft.setScreen((Screen)(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this)))
      );
      this.button("menu.jalandao.mods", var1, var2 + 48, 200, () -> this.minecraft.setScreen(new ModListScreen(this)));
      this.button("menu.jalandao.options", var1, var2 + 72, 98, () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)));
      this.button("menu.jalandao.quit", var1 + 102, var2 + 72, 98, () -> this.minecraft.stop());
      this.button(
         "menu.jalandao.language",
         var1,
         var2 + 96,
         98,
         () -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))
      );
      this.button(
         "menu.jalandao.accessibility", var1 + 102, var2 + 96, 98, () -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options))
      );
   }

   private void button(String var1, int var2, int var3, int var4, Runnable var5) {
      this.addRenderableWidget(Button.builder(Component.translatable(var1), var1x -> var5.run()).bounds(var2, var3, var4, 20).build());
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.blit(BACKGROUND, 0, 0, this.width, this.height, 0.0F, 0.0F, 640, 360, 640, 360);
      var1.pose().pushPose();
      var1.pose().translate((float)this.width / 2.0F, (float)this.height / 4.0F - 24.0F, 0.0F);
      var1.pose().scale(4.0F, 4.0F, 1.0F);
      var1.drawCenteredString(this.font, "DAO HARMONY", 0, 0, -731526);
      var1.pose().popPose();
      var1.drawCenteredString(this.font, Component.translatable("menu.jalandao.subtitle"), this.width / 2, this.height / 4 + 22, -3149848);
      String var5 = ModList.get().getModContainerById("jalandao").map(var0 -> var0.getModInfo().getVersion().toString()).orElse("?");
      var1.drawString(
         this.font, "Dao Harmony " + var5 + " · Minecraft " + SharedConstants.getCurrentVersion().getName() + " · Forge", 4, this.height - 12, -2236963
      );
      String var6 = "Copyright Mojang AB. Do not distribute!";
      var1.drawString(this.font, var6, this.width - this.font.width(var6) - 4, this.height - 12, -2236963);
      super.render(var1, var2, var3, var4);
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }
}
