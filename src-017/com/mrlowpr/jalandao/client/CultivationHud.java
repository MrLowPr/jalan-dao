package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Technique;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class CultivationHud {
   private CultivationHud() {
   }

   public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.options.hideGui && !mc.options.renderDebug && !mc.player.isSpectator()) {
         CultivationData data = ClientHooks.data;
         if (data.root.mask() != 0) {
            Technique technique = data.selectedTechnique();
            Component realm = Cultivation.realmName(data.realm, data.stage);
            Component chance = data.atPeak()
               ? null
               : Component.translatable(data.meditating ? "hud.jalandao.chance_rising" : "hud.jalandao.chance", new Object[]{percent(data)});
            int textWidth = Math.max(122, mc.font.width(realm));
            if (chance != null) {
               textWidth = Math.max(textWidth, mc.font.width(chance));
            }

            g.fill(4, 4, 12 + textWidth, technique == null ? 55 : 66, -1879048192);
            g.drawString(mc.font, realm, 8, 8, -10138);
            boolean ready = data.progress >= (double)data.needed() && !data.atPeak();
            bar(
               g,
               mc,
               8,
               20,
               data.progress / (double)data.needed(),
               ready ? -1657822 : -6596144,
               ready ? Component.translatable("hud.jalandao.ready") : Component.literal((int)data.progress + " / " + data.needed())
            );
            bar(g, mc, 8, 31, data.qi / (double)data.maxQi(), -13722666, Component.literal("Qi " + (int)data.qi + " / " + data.maxQi()));
            if (chance != null) {
               g.drawString(mc.font, chance, 8, 44, data.meditating ? -8585334 : -2565920);
            }

            if (technique != null) {
               g.drawString(mc.font, Component.translatable(technique.key()), 8, 55, -7345960);
            }

            if (data.tribulationLeft > 0) {
               g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.tribulation", new Object[]{data.tribulationLeft}), width / 2, 40, -2781953);
            } else if (data.meditating) {
               g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.meditating", new Object[]{percent(data)}), width / 2, height - 70, -7345960);
               if (data.boost > 1.0) {
                  g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.boost", new Object[]{(int)data.boost}), width / 2, height - 82, -10138);
               }
            }
         }
      }
   }

   private static int percent(CultivationData data) {
      return (int)Math.floor(data.successChance() * 100.0 + 1.0E-6);
   }

   private static void bar(GuiGraphics g, Minecraft mc, int x, int y, double fraction, int color, Component label) {
      g.fill(x, y, x + 122, y + 9, -14671832);
      g.fill(x, y, x + (int)(122.0 * Math.max(0.0, Math.min(1.0, fraction))), y + 9, color);
      g.pose().pushPose();
      g.pose().translate((double)(x + 61), (double)y + 1.5, 0.0);
      g.pose().scale(0.75F, 0.75F, 1.0F);
      g.drawCenteredString(mc.font, label, 0, 0, -1);
      g.pose().popPose();
   }
}
