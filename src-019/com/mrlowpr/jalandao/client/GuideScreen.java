package com.mrlowpr.jalandao.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class GuideScreen extends Screen {
   private static final int W = 320;
   private static final int H = 220;
   private final List<GuideScreen.Page> pages = new ArrayList<>();
   private int index;
   private Button previous;
   private Button next;

   public GuideScreen(String var1) {
      super(Component.translatable("screen.jalandao.guide.title"));
      String var2 = Minecraft.getInstance().getLanguageManager().getSelected();

      for (JsonElement var4 : JsonParser.parseString(var1).getAsJsonArray()) {
         JsonObject var5 = var4.getAsJsonObject();
         JsonElement var6 = pick(var5.getAsJsonObject("judul"), var2);
         JsonElement var7 = pick(var5.getAsJsonObject("isi"), var2);
         ArrayList var8 = new ArrayList();
         if (var7 instanceof JsonArray var9) {
            var9.forEach(var1x -> var8.add(var1x.getAsString()));
         }

         this.pages.add(new GuideScreen.Page(var6 == null ? "" : var6.getAsString(), var8));
      }
   }

   private static JsonElement pick(JsonObject var0, String var1) {
      if (var0 == null) {
         return null;
      } else if (var0.has(var1)) {
         return var0.get(var1);
      } else {
         return var0.has("id_id") ? var0.get("id_id") : var0.get("en_us");
      }
   }

   protected void init() {
      int var1 = (this.width - 320) / 2;
      int var2 = (this.height - 220) / 2 + 220 - 26;
      this.previous = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide.prev"), var1x -> this.turn(-1)).bounds(var1 + 10, var2, 90, 18).build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide.done"), var1x -> this.onClose()).bounds(var1 + 115, var2, 90, 18).build()
      );
      this.next = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide.next"), var1x -> this.turn(1)).bounds(var1 + 220, var2, 90, 18).build()
      );
      this.turn(0);
   }

   private void turn(int var1) {
      this.index = Math.max(0, Math.min(this.pages.size() - 1, this.index + var1));
      this.previous.active = this.index > 0;
      this.next.active = this.index < this.pages.size() - 1;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 320) / 2;
      int var6 = (this.height - 220) / 2;
      var1.fill(var5, var6, var5 + 320, var6 + 220, -267643880);
      var1.renderOutline(var5, var6, 320, 220, -3562969);
      var1.drawCenteredString(this.font, this.title, this.width / 2, var6 + 8, -10138);
      if (!this.pages.isEmpty()) {
         GuideScreen.Page var7 = this.pages.get(this.index);
         var1.drawCenteredString(this.font, var7.title() + "  (" + (this.index + 1) + "/" + this.pages.size() + ")", this.width / 2, var6 + 24, -7345960);
         int var8 = var6 + 42;

         for (String var10 : var7.lines()) {
            for (FormattedCharSequence var12 : this.font.split(Component.literal(var10), 296)) {
               var1.drawString(this.font, var12, var5 + 12, var8, -1776404);
               var8 += 10;
            }

            var8 += 6;
         }
      }

      super.render(var1, var2, var3, var4);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private static record Page(String title, List<String> lines) {
   }
}
