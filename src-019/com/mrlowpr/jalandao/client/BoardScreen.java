package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.network.Net;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public class BoardScreen extends Screen {
   private static final int W = 240;
   private static final int H = 160;
   private ListTag quests;
   private int page;

   public BoardScreen(CompoundTag var1) {
      super(Component.translatable("screen.jalandao.board.title"));
      this.quests = var1.getList("quests", 10);
   }

   public void update(CompoundTag var1) {
      this.quests = var1.getList("quests", 10);
      this.rebuildWidgets();
   }

   protected void init() {
      int var1 = (this.width - 240) / 2;
      int var2 = (this.height - 160) / 2;
      this.page = Math.max(0, Math.min(this.page, this.quests.size() - 1));
      this.addRenderableWidget(Button.builder(Component.literal("<"), var1x -> this.turn(-1)).bounds(var1 + 8, var2 + 160 - 26, 24, 18).build());
      this.addRenderableWidget(Button.builder(Component.literal(">"), var1x -> this.turn(1)).bounds(var1 + 240 - 32, var2 + 160 - 26, 24, 18).build());
      if (!this.quests.isEmpty()) {
         CompoundTag var3 = this.quests.getCompound(this.page);
         int var4 = var3.getInt("id");
         if (var3.getBoolean("mine")) {
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.turnin"), var1x -> Net.boardAction(2, var4))
                  .bounds(var1 + 40, var2 + 160 - 26, 76, 18)
                  .build()
            );
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.abandon"), var1x -> Net.boardAction(3, var4))
                  .bounds(var1 + 124, var2 + 160 - 26, 76, 18)
                  .build()
            );
         } else {
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.accept"), var1x -> Net.boardAction(1, var4))
                  .bounds(var1 + 60, var2 + 160 - 26, 120, 18)
                  .build()
            );
         }
      }
   }

   private void turn(int var1) {
      if (!this.quests.isEmpty()) {
         this.page = Math.floorMod(this.page + var1, this.quests.size());
         this.rebuildWidgets();
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 240) / 2;
      int var6 = (this.height - 160) / 2;
      var1.fill(var5, var6, var5 + 240, var6 + 160, -267382760);
      var1.renderOutline(var5, var6, 240, 160, -3562969);
      var1.drawCenteredString(this.font, this.title, this.width / 2, var6 + 8, -10138);
      if (this.quests.isEmpty()) {
         var1.drawCenteredString(this.font, Component.translatable("screen.jalandao.board.empty"), this.width / 2, var6 + 60, -4144952);
      } else {
         CompoundTag var7 = this.quests.getCompound(this.page);
         String var8 = var7.getString("type").toLowerCase(Locale.ROOT);
         this.line(var1, Component.literal(this.page + 1 + "/" + this.quests.size()), var6 + 20, -7303008);
         this.line(
            var1,
            Component.translatable("screen.jalandao.board.poster", new Object[]{Component.translatable("npc.jalandao." + var7.getString("poster"))}),
            var6 + 36,
            -7345960
         );
         this.line(var1, Component.translatable("screen.jalandao.board.type." + var8, new Object[]{var7.getInt("count")}), var6 + 52, -1776404);
         this.line(
            var1, Component.translatable("screen.jalandao.board.reward", new Object[]{var7.getInt("coins"), var7.getInt("stones")}), var6 + 68, -3555216
         );
         if (var7.getBoolean("mine")) {
            this.line(
               var1, Component.translatable("screen.jalandao.board.progress", new Object[]{var7.getInt("done"), var7.getInt("count")}), var6 + 88, -8585334
            );
            String var9 = var7.getString("rival");
            if (!var9.isEmpty()) {
               int var10 = var7.getInt("seconds");
               this.line(
                  var1,
                  Component.translatable(
                     "screen.jalandao.board.rival",
                     new Object[]{Component.translatable("npc.jalandao." + var9), var10 / 60 + ":" + String.format("%02d", var10 % 60)}
                  ),
                  var6 + 104,
                  -32640
               );
            }
         }
      }

      super.render(var1, var2, var3, var4);
   }

   private void line(GuiGraphics var1, Component var2, int var3, int var4) {
      var1.drawCenteredString(this.font, var2, this.width / 2, var3, var4);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
