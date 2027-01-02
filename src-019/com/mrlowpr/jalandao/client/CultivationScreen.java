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
      int var1 = (this.width - 320) / 2 + 5;
      int var2 = (this.height - 236) / 2 + 236 - 22;
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sit"), var1x -> {
         Net.send(Net.Action.MEDITATE);
         this.onClose();
      }).bounds(var1, var2, 58, 18).build());
      this.addRenderableWidget(Button.builder(Component.translatable("key.jalandao.breakthrough"), var1x -> {
         Net.send(Net.Action.BREAKTHROUGH);
         this.onClose();
      }).bounds(var1 + 63, var2, 58, 18).build());
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.codex"), var1x -> this.minecraft.setScreen(new CodexScreen()))
            .bounds(var1 + 126, var2, 58, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.sect"), var1x -> this.minecraft.setScreen(new SectScreen()))
            .bounds(var1 + 189, var2, 58, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.guide"), var1x -> this.guide = !this.guide).bounds(var1 + 252, var2, 58, 18).build()
      );
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 320) / 2;
      int var6 = (this.height - 236) / 2;
      var1.fill(var5, var6, var5 + 320, var6 + 236, -267382760);
      var1.renderOutline(var5, var6, 320, 236, -3562969);
      var1.drawCenteredString(this.font, this.title, this.width / 2, var6 + 6, -10138);
      int var7 = var6 + 18;
      if (this.guide) {
         for (int var8 = 1; var8 <= 8; var8++) {
            for (FormattedCharSequence var11 : this.font.split(Component.translatable("guide.jalandao." + var8), 304)) {
               var1.drawString(this.font, var11, var5 + 8, var7, -2565920);
               var7 += 10;
            }
         }
      } else {
         CultivationData var24 = ClientHooks.data;
         if (var24.created) {
            var7 = this.row(var1, var5, var7, "screen.jalandao.name", Component.literal(var24.fullName + " (" + var24.nickname + ")"));
            var7 = this.row(var1, var5, var7, "screen.jalandao.path", var24.path == null ? Component.literal("-") : Component.translatable(var24.path.key()));
            var7 = this.row(var1, var5, var7, "screen.jalandao.sect", Component.translatable(var24.sect.key()));
         }

         var7 = this.row(var1, var5, var7, "screen.jalandao.realm", Cultivation.realmName(var24.realm, var24.stage));
         var7 = this.row(var1, var5, var7, "screen.jalandao.root", Cultivation.rootName(var24.root).append(" x" + var24.root.speed()));
         var7 = this.row(var1, var5, var7, "screen.jalandao.progress", Component.literal((int)var24.progress + " / " + var24.needed()));
         var7 = this.row(var1, var5, var7, "screen.jalandao.qi", Component.literal((int)var24.qi + " / " + var24.maxQi()));
         String var25 = (int)Math.floor(var24.successChance() * 100.0 + 1.0E-6) + "%";
         var7 = this.row(
            var1,
            var5,
            var7,
            "screen.jalandao.chance",
            var24.isMajorStep() && var24.realm.tribulationStrikes() > 0
               ? Component.translatable("screen.jalandao.tribulation", new Object[]{var25, var24.realm.tribulationStrikes()})
               : Component.literal(var25)
         );
         var7 = this.row(var1, var5, var7, "screen.jalandao.marks", Component.literal(var24.markCount() + " / " + BossKind.values().length));
         var7 += 4;
         if (var24.path != null) {
            var1.drawString(this.font, Component.translatable(var24.path.key() + ".breathing"), var5 + 8, var7, -7345960);
            var1.drawString(this.font, Component.translatable(var24.path.key() + ".method"), var5 + 8, var7 + 10, -10138);
            var7 += 21;
         }

         var1.drawString(this.font, Component.translatable("screen.jalandao.techniques"), var5 + 8, var7, -10138);
         var7 += 10;
         if (var24.techniques().isEmpty()) {
            var1.drawString(this.font, Component.translatable("screen.jalandao.no_technique"), var5 + 10, var7, -7303008);
         }

         int var26 = 0;

         for (Technique var12 : var24.techniques()) {
            MutableComponent var13 = Component.translatable(var12.key()).append(" " + var12.cost);
            var1.drawString(this.font, var13, var5 + 10 + var26 % 2 * 154, var7 + var26 / 2 * 10, var12 == var24.selectedTechnique() ? -8585334 : -4671296);
            var26++;
         }
      }

      super.render(var1, var2, var3, var4);
   }

   private int row(GuiGraphics var1, int var2, int var3, String var4, Component var5) {
      var1.drawString(this.font, Component.translatable(var4), var2 + 8, var3, -7303008);
      var1.drawString(this.font, var5, var2 + 96, var3, -1);
      return var3 + 11;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
