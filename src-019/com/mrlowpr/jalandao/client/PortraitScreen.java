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

   PortraitScreen(Component var1, int var2) {
      super(var1);
      this.entityId = var2;
   }

   protected int left() {
      return (this.width - 420) / 2;
   }

   protected int top() {
      return (this.height - 240) / 2;
   }

   protected void frame(GuiGraphics var1, int var2, int var3) {
      this.renderBackground(var1);
      int var4 = this.left();
      int var5 = this.top();
      var1.fill(var4, var5, var4 + 420, var5 + 240, -267643880);
      var1.renderOutline(var4, var5, 420, 240, -3562969);
      var1.fillGradient(var4 + 6, var5 + 6, var4 + 6 + 164, var5 + 240 - 6, -15256518, -16116196);
      var1.renderOutline(var4 + 5, var5 + 5, 166, 230, -7573472);
      if ((this.minecraft != null && this.minecraft.level != null ? this.minecraft.level.getEntity(this.entityId) : null) instanceof LivingEntity var7) {
         int var8 = var4 + 6 + 82;
         int var9 = var5 + 282;
         var1.enableScissor(var4 + 6, var5 + 6, var4 + 6 + 164, var5 + 240 - 6);
         InventoryScreen.renderEntityInInventoryFollowsMouse(var1, var8, var9, 125, (float)(var8 - var2) * 0.3F, (float)(var5 + 70 - var3) * 0.3F, var7);
         var1.disableScissor();
      }
   }

   protected int text(GuiGraphics var1, Component var2, int var3, int var4) {
      for (FormattedCharSequence var6 : this.font.split(var2, 230)) {
         var1.drawString(this.font, var6, this.left() + 180, var3, var4);
         var3 += 10;
      }

      return var3;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
