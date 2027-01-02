package com.mrlowpr.jalandao.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;

abstract class PortraitScreen extends Screen {
   protected static final int W = 420;
   protected static final int H = 240;
   protected static final int PORTRAIT = 164;
   protected static final int CONTENT_X = 180;
   protected static final int CONTENT_W = 230;
   private final int entityId;

   PortraitScreen(Component title, int entityId) {
      super(title);
      this.entityId = entityId;
   }

   protected int left() {
      return (this.width - 420) / 2;
   }

   protected int top() {
      return (this.height - 240) / 2;
   }

   protected void frame(GuiGraphics g, int mouseX, int mouseY) {
      this.renderBackground(g);
      int x = this.left();
      int y = this.top();
      g.fill(x, y, x + 420, y + 240, -267643880);
      g.renderOutline(x, y, 420, 240, -3562969);
      g.fillGradient(x + 6, y + 6, x + 6 + 164, y + 240 - 6, -15256518, -16116196);
      g.renderOutline(x + 5, y + 5, 166, 230, -7573472);
      if ((this.minecraft != null && this.minecraft.level != null ? this.minecraft.level.getEntity(this.entityId) : null) instanceof LivingEntity living) {
         int cx = x + 6 + 82;
         int feet = y + 282;
         g.enableScissor(x + 6, y + 6, x + 6 + 164, y + 240 - 6);
         InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx, feet, 125, (float)(cx - mouseX) * 0.3F, (float)(y + 70 - mouseY) * 0.3F, living);
         g.disableScissor();
      }
   }

   protected int text(GuiGraphics g, Component value, int y, int color) {
      for (FormattedCharSequence line : this.font.split(value, 230)) {
         g.drawString(this.font, line, this.left() + 180, y, color);
         y += 10;
      }

      return y;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
