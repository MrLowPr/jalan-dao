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

   public BoardScreen(CompoundTag state) {
      super(Component.translatable("screen.jalandao.board.title"));
      this.quests = state.getList("quests", 10);
   }

   public void update(CompoundTag state) {
      this.quests = state.getList("quests", 10);
      this.rebuildWidgets();
   }

   protected void init() {
      int x = (this.width - 240) / 2;
      int y = (this.height - 160) / 2;
      this.page = Math.max(0, Math.min(this.page, this.quests.size() - 1));
      this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.turn(-1)).bounds(x + 8, y + 160 - 26, 24, 18).build());
      this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.turn(1)).bounds(x + 240 - 32, y + 160 - 26, 24, 18).build());
      if (!this.quests.isEmpty()) {
         CompoundTag quest = this.quests.getCompound(this.page);
         int id = quest.getInt("id");
         if (quest.getBoolean("mine")) {
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.turnin"), b -> Net.boardAction(2, id))
                  .bounds(x + 40, y + 160 - 26, 76, 18)
                  .build()
            );
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.abandon"), b -> Net.boardAction(3, id))
                  .bounds(x + 124, y + 160 - 26, 76, 18)
                  .build()
            );
         } else {
            this.addRenderableWidget(
               Button.builder(Component.translatable("screen.jalandao.board.accept"), b -> Net.boardAction(1, id))
                  .bounds(x + 60, y + 160 - 26, 120, 18)
                  .build()
            );
         }
      }
   }

   private void turn(int by) {
      if (!this.quests.isEmpty()) {
         this.page = Math.floorMod(this.page + by, this.quests.size());
         this.rebuildWidgets();
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 240) / 2;
      int y = (this.height - 160) / 2;
      g.fill(x, y, x + 240, y + 160, -267382760);
      g.renderOutline(x, y, 240, 160, -3562969);
      g.drawCenteredString(this.font, this.title, this.width / 2, y + 8, -10138);
      if (this.quests.isEmpty()) {
         g.drawCenteredString(this.font, Component.translatable("screen.jalandao.board.empty"), this.width / 2, y + 60, -4144952);
      } else {
         CompoundTag quest = this.quests.getCompound(this.page);
         String type = quest.getString("type").toLowerCase(Locale.ROOT);
         this.line(g, Component.literal(this.page + 1 + "/" + this.quests.size()), y + 20, -7303008);
         this.line(
            g,
            Component.translatable("screen.jalandao.board.poster", new Object[]{Component.translatable("npc.jalandao." + quest.getString("poster"))}),
            y + 36,
            -7345960
         );
         this.line(g, Component.translatable("screen.jalandao.board.type." + type, new Object[]{quest.getInt("count")}), y + 52, -1776404);
         this.line(g, Component.translatable("screen.jalandao.board.reward", new Object[]{quest.getInt("coins"), quest.getInt("stones")}), y + 68, -3555216);
         if (quest.getBoolean("mine")) {
            this.line(
               g, Component.translatable("screen.jalandao.board.progress", new Object[]{quest.getInt("done"), quest.getInt("count")}), y + 88, -8585334
            );
            String rival = quest.getString("rival");
            if (!rival.isEmpty()) {
               int seconds = quest.getInt("seconds");
               this.line(
                  g,
                  Component.translatable(
                     "screen.jalandao.board.rival",
                     new Object[]{Component.translatable("npc.jalandao." + rival), seconds / 60 + ":" + String.format("%02d", seconds % 60)}
                  ),
                  y + 104,
                  -32640
               );
            }
         }
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private void line(GuiGraphics g, Component text, int y, int color) {
      g.drawCenteredString(this.font, text, this.width / 2, y, color);
   }

   public boolean isPauseScreen() {
      return false;
   }
}
