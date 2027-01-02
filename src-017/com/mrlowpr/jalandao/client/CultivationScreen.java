package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

public class CultivationScreen extends Screen {
   private static final int W = 320;
   private static final int H = 236;
   private boolean guide;

   public CultivationScreen() {
      super(Component.translatable("screen.jalandao.title"));
   }

   protected void init() {
      int x = (this.width - 320) / 2 + 5;
      int y = (this.height - 236) / 2 + 236 - 22;
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sit"), b -> {
         Net.send(Net.Action.MEDITATE);
         this.onClose();
      }).bounds(x, y, 58, 18).build());
      this.addRenderableWidget(Button.builder(Component.translatable("key.jalandao.breakthrough"), b -> {
         Net.send(Net.Action.BREAKTHROUGH);
         this.onClose();
      }).bounds(x + 63, y, 58, 18).build());
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.codex"), b -> this.minecraft.setScreen(new CodexScreen()))
            .bounds(x + 126, y, 58, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.sect"), b -> this.minecraft.setScreen(new SectScreen())).bounds(x + 189, y, 58, 18).build()
      );
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide"), b -> this.guide = !this.guide).bounds(x + 252, y, 58, 18).build());
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 320) / 2;
      int y = (this.height - 236) / 2;
      g.fill(x, y, x + 320, y + 236, -267382760);
      g.renderOutline(x, y, 320, 236, -3562969);
      g.drawCenteredString(this.font, this.title, this.width / 2, y + 6, -10138);
      int line = y + 18;
      if (this.guide) {
         for (int i = 1; i <= 8; i++) {
            for (FormattedCharSequence text : this.font.split(Component.translatable("guide.jalandao." + i), 304)) {
               g.drawString(this.font, text, x + 8, line, -2565920);
               line += 10;
            }
         }
      } else {
         CultivationData data = ClientHooks.data;
         if (data.created) {
            line = this.row(g, x, line, "screen.jalandao.name", Component.literal(data.fullName + " (" + data.nickname + ")"));
            line = this.row(g, x, line, "screen.jalandao.path", data.path == null ? Component.literal("-") : Component.translatable(data.path.key()));
            line = this.row(g, x, line, "screen.jalandao.sect", Component.translatable(data.sect.key()));
         }

         line = this.row(g, x, line, "screen.jalandao.realm", Cultivation.realmName(data.realm, data.stage));
         line = this.row(g, x, line, "screen.jalandao.root", Cultivation.rootName(data.root).append(" x" + data.root.speed()));
         line = this.row(g, x, line, "screen.jalandao.progress", Component.literal((int)data.progress + " / " + data.needed()));
         line = this.row(g, x, line, "screen.jalandao.qi", Component.literal((int)data.qi + " / " + data.maxQi()));
         String percent = (int)Math.floor(data.successChance() * 100.0 + 1.0E-6) + "%";
         line = this.row(
            g,
            x,
            line,
            "screen.jalandao.chance",
            data.isMajorStep() && data.realm.tribulationStrikes() > 0
               ? Component.translatable("screen.jalandao.tribulation", new Object[]{percent, data.realm.tribulationStrikes()})
               : Component.literal(percent)
         );
         line = this.row(g, x, line, "screen.jalandao.marks", Component.literal(data.markCount() + " / " + BossKind.values().length));
         line += 4;
         if (data.path != null) {
            g.drawString(this.font, Component.translatable(data.path.key() + ".breathing"), x + 8, line, -7345960);
            g.drawString(this.font, Component.translatable(data.path.key() + ".method"), x + 8, line + 10, -10138);
            line += 21;
         }

         g.drawString(this.font, Component.translatable("screen.jalandao.techniques"), x + 8, line, -10138);
         line += 10;
         if (data.techniques().isEmpty()) {
            g.drawString(this.font, Component.translatable("screen.jalandao.no_technique"), x + 10, line, -7303008);
         }

         int i = 0;

         for (Technique t : data.techniques()) {
            MutableComponent name = Component.translatable(t.key()).append(" " + t.cost);
            g.drawString(this.font, name, x + 10 + i % 2 * 154, line + i / 2 * 10, t == data.selectedTechnique() ? -8585334 : -4671296);
            i++;
         }
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private int row(GuiGraphics g, int x, int y, String key, Component value) {
      g.drawString(this.font, Component.translatable(key), x + 8, y, -7303008);
      g.drawString(this.font, value, x + 96, y, -1);
      return y + 11;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
