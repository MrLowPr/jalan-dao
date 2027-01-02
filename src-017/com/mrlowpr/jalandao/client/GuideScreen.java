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

   public GuideScreen(String json) {
      super(Component.translatable("screen.jalandao.guide.title"));
      String language = Minecraft.getInstance().getLanguageManager().getSelected();

      for (JsonElement element : JsonParser.parseString(json).getAsJsonArray()) {
         JsonObject page = element.getAsJsonObject();
         JsonElement title = pick(page.getAsJsonObject("judul"), language);
         JsonElement body = pick(page.getAsJsonObject("isi"), language);
         List<String> lines = new ArrayList<>();
         if (body instanceof JsonArray array) {
            array.forEach(line -> lines.add(line.getAsString()));
         }

         this.pages.add(new GuideScreen.Page(title == null ? "" : title.getAsString(), lines));
      }
   }

   private static JsonElement pick(JsonObject object, String language) {
      if (object == null) {
         return null;
      } else if (object.has(language)) {
         return object.get(language);
      } else {
         return object.has("id_id") ? object.get("id_id") : object.get("en_us");
      }
   }

   protected void init() {
      int x = (this.width - 320) / 2;
      int y = (this.height - 220) / 2 + 220 - 26;
      this.previous = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide.prev"), b -> this.turn(-1)).bounds(x + 10, y, 90, 18).build()
      );
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide.done"), b -> this.onClose()).bounds(x + 115, y, 90, 18).build());
      this.next = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide.next"), b -> this.turn(1)).bounds(x + 220, y, 90, 18).build()
      );
      this.turn(0);
   }

   private void turn(int step) {
      this.index = Math.max(0, Math.min(this.pages.size() - 1, this.index + step));
      this.previous.active = this.index > 0;
      this.next.active = this.index < this.pages.size() - 1;
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 320) / 2;
      int y = (this.height - 220) / 2;
      g.fill(x, y, x + 320, y + 220, -267643880);
      g.renderOutline(x, y, 320, 220, -3562969);
      g.drawCenteredString(this.font, this.title, this.width / 2, y + 8, -10138);
      if (!this.pages.isEmpty()) {
         GuideScreen.Page page = this.pages.get(this.index);
         g.drawCenteredString(this.font, page.title() + "  (" + (this.index + 1) + "/" + this.pages.size() + ")", this.width / 2, y + 24, -7345960);
         int line = y + 42;

         for (String paragraph : page.lines()) {
            for (FormattedCharSequence part : this.font.split(Component.literal(paragraph), 296)) {
               g.drawString(this.font, part, x + 12, line, -1776404);
               line += 10;
            }

            line += 6;
         }
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private static record Page(String title, List<String> lines) {
   }
}
