package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Technique;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class CultivationHud {
   private CultivationHud() {
   }

   public static void render(ForgeGui var0, GuiGraphics var1, float var2, int var3, int var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && !var5.options.hideGui && !var5.options.renderDebug && !var5.player.isSpectator()) {
         CultivationData var6 = ClientHooks.data;
         if (var6.root.mask() != 0) {
            Technique var7 = var6.selectedTechnique();
            MutableComponent var8 = Cultivation.realmName(var6.realm, var6.stage);
            MutableComponent var9 = var6.atPeak()
               ? null
               : Component.translatable(var6.meditating ? "hud.jalandao.chance_rising" : "hud.jalandao.chance", new Object[]{percent(var6)});
            int var10 = Math.max(122, var5.font.width(var8));
            if (var9 != null) {
               var10 = Math.max(var10, var5.font.width(var9));
            }

            var1.fill(4, 4, 12 + var10, var7 == null ? 55 : 66, -1879048192);
            var1.drawString(var5.font, var8, 8, 8, -10138);
            boolean var11 = var6.progress >= (double)var6.needed() && !var6.atPeak();
            bar(
               var1,
               var5,
               8,
               20,
               var6.progress / (double)var6.needed(),
               var11 ? -1657822 : -6596144,
               var11 ? Component.translatable("hud.jalandao.ready") : Component.literal((int)var6.progress + " / " + var6.needed())
            );
            bar(var1, var5, 8, 31, var6.qi / (double)var6.maxQi(), -13722666, Component.literal("Qi " + (int)var6.qi + " / " + var6.maxQi()));
            if (var9 != null) {
               var1.drawString(var5.font, var9, 8, 44, var6.meditating ? -8585334 : -2565920);
            }

            if (var7 != null) {
               var1.drawString(var5.font, Component.translatable(var7.key()), 8, 55, -7345960);
            }

            if (var6.tribulationLeft > 0) {
               var1.drawCenteredString(var5.font, Component.translatable("hud.jalandao.tribulation", new Object[]{var6.tribulationLeft}), var3 / 2, 40, -2781953);
            } else if (var6.meditating) {
               var1.drawCenteredString(var5.font, Component.translatable("hud.jalandao.meditating", new Object[]{percent(var6)}), var3 / 2, var4 - 70, -7345960);
               if (var6.boost > 1.0) {
                  var1.drawCenteredString(var5.font, Component.translatable("hud.jalandao.boost", new Object[]{(int)var6.boost}), var3 / 2, var4 - 82, -10138);
               }
            }
         }
      }
   }

   private static int percent(CultivationData var0) {
      return (int)Math.floor(var0.successChance() * 100.0 + 1.0E-6);
   }

   private static void bar(GuiGraphics var0, Minecraft var1, int var2, int var3, double var4, int var6, Component var7) {
      var0.fill(var2, var3, var2 + 122, var3 + 9, -14671832);
      var0.fill(var2, var3, var2 + (int)(122.0 * Math.max(0.0, Math.min(1.0, var4))), var3 + 9, var6);
      var0.pose().pushPose();
      var0.pose().translate((double)(var2 + 61), (double)var3 + 1.5, 0.0);
      var0.pose().scale(0.75F, 0.75F, 1.0F);
      var0.drawCenteredString(var1.font, var7, 0, 0, -1);
      var0.pose().popPose();
   }
}
