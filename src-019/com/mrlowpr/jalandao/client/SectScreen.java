package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.path.SectDuties;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.Difficulty;

public class SectScreen extends Screen {
   private static final int W = 300;
   private static final int H = 180;

   public SectScreen() {
      super(Component.translatable("screen.jalandao.sect"));
   }

   protected void init() {
      int var1 = (this.width - 300) / 2;
      int var2 = (this.height - 180) / 2 + 180 - 24;
      if (ClientHooks.data.sect != Sect.NONE) {
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.sect.submit"), var0 -> Net.sect(Net.SectAction.SUBMIT))
               .bounds(var1 + 8, var2, 92, 18)
               .build()
         );
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.sect.stipend"), var0 -> Net.sect(Net.SectAction.STIPEND))
               .bounds(var1 + 104, var2, 92, 18)
               .build()
         );
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.back"), var1x -> this.minecraft.setScreen(new CultivationScreen()))
            .bounds(var1 + 200, var2, 92, 18)
            .build()
      );
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 300) / 2;
      int var6 = (this.height - 180) / 2;
      var1.fill(var5, var6, var5 + 300, var6 + 180, -267382760);
      var1.renderOutline(var5, var6, 300, 180, -3562969);
      CultivationData var7 = ClientHooks.data;
      var1.drawCenteredString(this.font, Component.translatable(var7.sect.key()), this.width / 2, var6 + 8, -10138);
      int var8 = var6 + 26;
      if (var7.sect == Sect.NONE) {
         this.paragraph(var1, Component.translatable("screen.jalandao.sect.none"), var5 + 10, var8, -25476);
      } else if (this.minecraft.level != null) {
         long var9 = this.minecraft.level.getGameTime();
         SectDuties.Duty var11 = SectDuties.duty(SectDuties.day(var9), this.minecraft.level.getDifficulty() == Difficulty.PEACEFUL);
         var8 = this.paragraph(
            var1,
            Component.translatable(
               "screen.jalandao.sect.rank",
               new Object[]{Component.translatable("rank.jalandao." + SectDuties.rank(var7.contribution).ordinal()), var7.contribution}
            ),
            var5 + 10,
            var8,
            -1
         );
         var8 = this.paragraph(
               var1,
               Component.translatable("screen.jalandao.sect.bonus", new Object[]{(int)Math.round((SectDuties.meditationBonus(var7, var9) - 1.0) * 100.0)}),
               var5 + 10,
               var8,
               -7345960
            )
            + 6;
         var8 = this.paragraph(
            var1, Component.translatable("duty.jalandao." + var11.name().toLowerCase(Locale.ROOT), new Object[]{var11.count}), var5 + 10, var8, -3555216
         );
         boolean var12 = SectDuties.doneToday(var7, var9);
         var8 = this.paragraph(
               var1,
               var12
                  ? Component.translatable("screen.jalandao.sect.complete")
                  : Component.translatable(
                     "screen.jalandao.sect.progress",
                     new Object[]{
                        var11 == SectDuties.Duty.HUNT
                           ? SectDuties.progress(var7, var9)
                           : Math.min(var11.count, this.minecraft.player.getInventory().countItem(SectDuties.item(var11))),
                        var11.count
                     }
                  ),
               var5 + 10,
               var8,
               var12 ? -8585334 : -2565920
            )
            + 6;
         if (SectDuties.suspended(var7, var9)) {
            this.paragraph(var1, Component.translatable("message.jalandao.sect.suspended"), var5 + 10, var8, -33668);
         }
      }

      super.render(var1, var2, var3, var4);
   }

   private int paragraph(GuiGraphics var1, Component var2, int var3, int var4, int var5) {
      for (FormattedCharSequence var7 : this.font.split(var2, 280)) {
         var1.drawString(this.font, var7, var3, var4, var5);
         var4 += 10;
      }

      return var4;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
