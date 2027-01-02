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
      int x = this.width / 2 - 100;
      int y = this.height / 4 + 48;
      this.button("menu.jalandao.singleplayer", x, y, 200, () -> this.minecraft.setScreen(new SelectWorldScreen(this)));
      this.button(
         "menu.jalandao.multiplayer",
         x,
         y + 24,
         200,
         () -> this.minecraft.setScreen((Screen)(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this)))
      );
      this.button("menu.jalandao.mods", x, y + 48, 200, () -> this.minecraft.setScreen(new ModListScreen(this)));
      this.button("menu.jalandao.options", x, y + 72, 98, () -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)));
      this.button("menu.jalandao.quit", x + 102, y + 72, 98, () -> this.minecraft.stop());
      this.button(
         "menu.jalandao.language",
         x,
         y + 96,
         98,
         () -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()))
      );
      this.button(
         "menu.jalandao.accessibility", x + 102, y + 96, 98, () -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options))
      );
   }

   private void button(String key, int x, int y, int w, Runnable action) {
      this.addRenderableWidget(Button.builder(Component.translatable(key), b -> action.run()).bounds(x, y, w, 20).build());
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      g.blit(BACKGROUND, 0, 0, this.width, this.height, 0.0F, 0.0F, 640, 360, 640, 360);
      g.pose().pushPose();
      g.pose().translate((float)this.width / 2.0F, (float)this.height / 4.0F - 24.0F, 0.0F);
      g.pose().scale(4.0F, 4.0F, 1.0F);
      g.drawCenteredString(this.font, "DAO HARMONY", 0, 0, -731526);
      g.pose().popPose();
      g.drawCenteredString(this.font, Component.translatable("menu.jalandao.subtitle"), this.width / 2, this.height / 4 + 22, -3149848);
      String version = ModList.get().getModContainerById("jalandao").map(mod -> mod.getModInfo().getVersion().toString()).orElse("?");
      g.drawString(
         this.font, "Dao Harmony " + version + " · Minecraft " + SharedConstants.getCurrentVersion().getName() + " · Forge", 4, this.height - 12, -2236963
      );
      String legal = "Copyright Mojang AB. Do not distribute!";
      g.drawString(this.font, legal, this.width - this.font.width(legal) - 4, this.height - 12, -2236963);
      super.render(g, mouseX, mouseY, partialTick);
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }
}
