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
      int x = (this.width - 300) / 2;
      int y = (this.height - 180) / 2 + 180 - 24;
      if (ClientHooks.data.sect != Sect.NONE) {
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.sect.submit"), b -> Net.sect(Net.SectAction.SUBMIT)).bounds(x + 8, y, 92, 18).build()
         );
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.sect.stipend"), b -> Net.sect(Net.SectAction.STIPEND))
               .bounds(x + 104, y, 92, 18)
               .build()
         );
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(new CultivationScreen())).bounds(x + 200, y, 92, 18).build()
      );
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 300) / 2;
      int y = (this.height - 180) / 2;
      g.fill(x, y, x + 300, y + 180, -267382760);
      g.renderOutline(x, y, 300, 180, -3562969);
      CultivationData data = ClientHooks.data;
      g.drawCenteredString(this.font, Component.translatable(data.sect.key()), this.width / 2, y + 8, -10138);
      int line = y + 26;
      if (data.sect == Sect.NONE) {
         this.paragraph(g, Component.translatable("screen.jalandao.sect.none"), x + 10, line, -25476);
      } else if (this.minecraft.level != null) {
         long now = this.minecraft.level.getGameTime();
         SectDuties.Duty duty = SectDuties.duty(SectDuties.day(now), this.minecraft.level.getDifficulty() == Difficulty.PEACEFUL);
         line = this.paragraph(
            g,
            Component.translatable(
               "screen.jalandao.sect.rank",
               new Object[]{Component.translatable("rank.jalandao." + SectDuties.rank(data.contribution).ordinal()), data.contribution}
            ),
            x + 10,
            line,
            -1
         );
         line = this.paragraph(
               g,
               Component.translatable("screen.jalandao.sect.bonus", new Object[]{(int)Math.round((SectDuties.meditationBonus(data, now) - 1.0) * 100.0)}),
               x + 10,
               line,
               -7345960
            )
            + 6;
         line = this.paragraph(
            g, Component.translatable("duty.jalandao." + duty.name().toLowerCase(Locale.ROOT), new Object[]{duty.count}), x + 10, line, -3555216
         );
         boolean done = SectDuties.doneToday(data, now);
         line = this.paragraph(
               g,
               done
                  ? Component.translatable("screen.jalandao.sect.complete")
                  : Component.translatable(
                     "screen.jalandao.sect.progress",
                     new Object[]{
                        duty == SectDuties.Duty.HUNT
                           ? SectDuties.progress(data, now)
                           : Math.min(duty.count, this.minecraft.player.getInventory().countItem(SectDuties.item(duty))),
                        duty.count
                     }
                  ),
               x + 10,
               line,
               done ? -8585334 : -2565920
            )
            + 6;
         if (SectDuties.suspended(data, now)) {
            this.paragraph(g, Component.translatable("message.jalandao.sect.suspended"), x + 10, line, -33668);
         }
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private int paragraph(GuiGraphics g, Component value, int x, int y, int color) {
      for (FormattedCharSequence part : this.font.split(value, 280)) {
         g.drawString(this.font, part, x, y, color);
         y += 10;
      }

      return y;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
