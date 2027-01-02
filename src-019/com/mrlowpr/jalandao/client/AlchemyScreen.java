package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.alchemy.PillRecipe;
import com.mrlowpr.jalandao.network.Net;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class AlchemyScreen extends Screen {
   private static final int W = 240;
   private static final int H = 180;
   private static final int SHOW_TICKS = 100;
   private CompoundTag state;
   private int shown;
   private boolean fanning;

   public AlchemyScreen(CompoundTag var1) {
      super(Component.translatable("screen.jalandao.alchemy.title"));
      this.state = var1;
   }

   public void update(CompoundTag var1) {
      int var2 = this.phase();
      this.state = var1;
      if (this.phase() != var2) {
         if (this.phase() == 1) {
            this.shown = 0;
         }

         this.rebuildWidgets();
      }
   }

   private int phase() {
      if (this.state.contains("outcome")) {
         return 3;
      } else if (!this.state.contains("recipe")) {
         return 0;
      } else {
         return this.state.getBoolean("firing") ? 2 : 1;
      }
   }

   private PillRecipe recipe() {
      return PillRecipe.values()[Math.floorMod(this.state.getInt("recipe"), PillRecipe.values().length)];
   }

   private static Component name(PillRecipe.Ingredient var0) {
      return Component.translatable(Alchemy.item(var0).getDescriptionId());
   }

   protected void init() {
      int var1 = (this.width - 240) / 2;
      int var2 = (this.height - 180) / 2;
      if (this.phase() != 0 && this.phase() != 3) {
         if (this.phase() == 1) {
            for (PillRecipe.Ingredient var15 : PillRecipe.Ingredient.values()) {
               this.addRenderableWidget(
                  Button.builder(name(var15), var1x -> Net.alchemyAction(1, var15.ordinal()))
                     .bounds(var1 + 40, var2 + 90 + var15.ordinal() * 22, 160, 18)
                     .build()
               );
            }
         }
      } else {
         for (PillRecipe var6 : PillRecipe.values()) {
            MutableComponent var7 = Component.translatable("screen.jalandao.alchemy.recipe." + var6.ordinal());

            for (PillRecipe.Ingredient var11 : PillRecipe.Ingredient.values()) {
               var7.append(" ").append(String.valueOf(var6.count(var11)));
            }

            this.addRenderableWidget(
               Button.builder(var7, var1x -> Net.alchemyAction(0, var6.ordinal())).bounds(var1 + 20, var2 + 64 + var6.ordinal() * 22, 200, 18).build()
            );
         }
      }
   }

   public void tick() {
      this.shown++;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 240) / 2;
      int var6 = (this.height - 180) / 2;
      var1.fill(var5, var6, var5 + 240, var6 + 180, -267382760);
      var1.renderOutline(var5, var6, 240, 180, -3562969);
      var1.drawCenteredString(this.font, this.title, this.width / 2, var6 + 8, -10138);
      switch (this.phase()) {
         case 0:
            var1.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.pick"), this.width / 2, var6 + 40, -4144952);
            break;
         case 1:
            this.renderOrder(var1, var6);
            break;
         case 2:
            this.renderFire(var1, var5, var6);
            break;
         default:
            var1.drawCenteredString(
               this.font,
               Component.translatable("screen.jalandao.alchemy.outcome." + this.state.getString("outcome").toLowerCase(Locale.ROOT)),
               this.width / 2,
               var6 + 36,
               -8585334
            );
      }

      super.render(var1, var2, var3, var4);
   }

   private void renderOrder(GuiGraphics var1, int var2) {
      int var3 = this.state.getInt("step");
      if (this.shown < 100) {
         var1.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.remember"), this.width / 2, var2 + 22, -4144952);

         for (int var4 = 0; var4 < this.recipe().order.size(); var4++) {
            var1.drawCenteredString(
               this.font,
               Component.literal(var4 + 1 + ". ").append(name(this.recipe().order.get(var4))),
               this.width / 2,
               var2 + 34 + var4 * 10,
               var4 < var3 ? -8585334 : -1776404
            );
         }
      } else {
         var1.drawCenteredString(
            this.font,
            Component.translatable("screen.jalandao.alchemy.step", new Object[]{var3 + 1, this.recipe().order.size()}),
            this.width / 2,
            var2 + 36,
            -1776404
         );
      }

      var1.drawCenteredString(
         this.font,
         Component.translatable("screen.jalandao.alchemy.mistakes", new Object[]{this.state.getInt("mistakes"), 3}),
         this.width / 2,
         var2 + 180 - 14,
         -32640
      );
   }

   private void renderFire(GuiGraphics var1, int var2, int var3) {
      var1.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.fire"), this.width / 2, var3 + 30, -4144952);
      int var4 = var2 + 20;
      short var5 = 200;
      var1.fill(var4, var3 + 70, var4 + var5, var3 + 90, -13619136);
      float var6 = this.state.getFloat("zone");
      var1.fill(
         var4 + (int)((double)var5 * ((double)var6 - 14.0) / 100.0),
         var3 + 70,
         var4 + (int)((double)var5 * ((double)var6 + 14.0) / 100.0),
         var3 + 90,
         -13730481
      );
      int var7 = var4 + (int)((float)var5 * Math.min(100.0F, this.state.getFloat("heat")) / 100.0F);
      var1.fill(var7 - 1, var3 + 64, var7 + 2, var3 + 96, -26052);
      var1.drawCenteredString(this.font, String.valueOf((this.state.getInt("remaining") + 19) / 20), this.width / 2, var3 + 110, -1);
   }

   private void fan(boolean var1) {
      if (this.phase() == 2 && var1 != this.fanning) {
         this.fanning = var1;
         Net.alchemyAction(2, var1 ? 1 : 0);
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      this.fan(true);
      return super.mouseClicked(var1, var3, var5);
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      this.fan(false);
      return super.mouseReleased(var1, var3, var5);
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (var1 == 32 && this.phase() == 2) {
         this.fan(true);
         return true;
      } else {
         return super.keyPressed(var1, var2, var3);
      }
   }

   public boolean keyReleased(int var1, int var2, int var3) {
      if (var1 == 32) {
         this.fan(false);
      }

      return super.keyReleased(var1, var2, var3);
   }

   public void removed() {
      Net.alchemyAction(3, 0);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
