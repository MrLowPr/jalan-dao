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

   public AlchemyScreen(CompoundTag state) {
      super(Component.translatable("screen.jalandao.alchemy.title"));
      this.state = state;
   }

   public void update(CompoundTag fresh) {
      int before = this.phase();
      this.state = fresh;
      if (this.phase() != before) {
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

   private static Component name(PillRecipe.Ingredient ingredient) {
      return Component.translatable(Alchemy.item(ingredient).getDescriptionId());
   }

   protected void init() {
      int x = (this.width - 240) / 2;
      int y = (this.height - 180) / 2;
      if (this.phase() != 0 && this.phase() != 3) {
         if (this.phase() == 1) {
            for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
               this.addRenderableWidget(
                  Button.builder(name(ingredient), b -> Net.alchemyAction(1, ingredient.ordinal()))
                     .bounds(x + 40, y + 90 + ingredient.ordinal() * 22, 160, 18)
                     .build()
               );
            }
         }
      } else {
         for (PillRecipe recipe : PillRecipe.values()) {
            MutableComponent label = Component.translatable("screen.jalandao.alchemy.recipe." + recipe.ordinal());

            for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
               label.append(" ").append(String.valueOf(recipe.count(ingredient)));
            }

            this.addRenderableWidget(
               Button.builder(label, b -> Net.alchemyAction(0, recipe.ordinal())).bounds(x + 20, y + 64 + recipe.ordinal() * 22, 200, 18).build()
            );
         }
      }
   }

   public void tick() {
      this.shown++;
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 240) / 2;
      int y = (this.height - 180) / 2;
      g.fill(x, y, x + 240, y + 180, -267382760);
      g.renderOutline(x, y, 240, 180, -3562969);
      g.drawCenteredString(this.font, this.title, this.width / 2, y + 8, -10138);
      switch (this.phase()) {
         case 0:
            g.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.pick"), this.width / 2, y + 40, -4144952);
            break;
         case 1:
            this.renderOrder(g, y);
            break;
         case 2:
            this.renderFire(g, x, y);
            break;
         default:
            g.drawCenteredString(
               this.font,
               Component.translatable("screen.jalandao.alchemy.outcome." + this.state.getString("outcome").toLowerCase(Locale.ROOT)),
               this.width / 2,
               y + 36,
               -8585334
            );
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private void renderOrder(GuiGraphics g, int y) {
      int step = this.state.getInt("step");
      if (this.shown < 100) {
         g.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.remember"), this.width / 2, y + 22, -4144952);

         for (int i = 0; i < this.recipe().order.size(); i++) {
            g.drawCenteredString(
               this.font,
               Component.literal(i + 1 + ". ").append(name(this.recipe().order.get(i))),
               this.width / 2,
               y + 34 + i * 10,
               i < step ? -8585334 : -1776404
            );
         }
      } else {
         g.drawCenteredString(
            this.font,
            Component.translatable("screen.jalandao.alchemy.step", new Object[]{step + 1, this.recipe().order.size()}),
            this.width / 2,
            y + 36,
            -1776404
         );
      }

      g.drawCenteredString(
         this.font,
         Component.translatable("screen.jalandao.alchemy.mistakes", new Object[]{this.state.getInt("mistakes"), 3}),
         this.width / 2,
         y + 180 - 14,
         -32640
      );
   }

   private void renderFire(GuiGraphics g, int x, int y) {
      g.drawCenteredString(this.font, Component.translatable("screen.jalandao.alchemy.fire"), this.width / 2, y + 30, -4144952);
      int left = x + 20;
      int wide = 200;
      g.fill(left, y + 70, left + wide, y + 90, -13619136);
      float zone = this.state.getFloat("zone");
      g.fill(
         left + (int)((double)wide * ((double)zone - 14.0) / 100.0), y + 70, left + (int)((double)wide * ((double)zone + 14.0) / 100.0), y + 90, -13730481
      );
      int heat = left + (int)((float)wide * Math.min(100.0F, this.state.getFloat("heat")) / 100.0F);
      g.fill(heat - 1, y + 64, heat + 2, y + 96, -26052);
      g.drawCenteredString(this.font, String.valueOf((this.state.getInt("remaining") + 19) / 20), this.width / 2, y + 110, -1);
   }

   private void fan(boolean held) {
      if (this.phase() == 2 && held != this.fanning) {
         this.fanning = held;
         Net.alchemyAction(2, held ? 1 : 0);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      this.fan(true);
      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.fan(false);
      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean keyPressed(int key, int scan, int modifiers) {
      if (key == 32 && this.phase() == 2) {
         this.fan(true);
         return true;
      } else {
         return super.keyPressed(key, scan, modifiers);
      }
   }

   public boolean keyReleased(int key, int scan, int modifiers) {
      if (key == 32) {
         this.fan(false);
      }

      return super.keyReleased(key, scan, modifiers);
   }

   public void removed() {
      Net.alchemyAction(3, 0);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
