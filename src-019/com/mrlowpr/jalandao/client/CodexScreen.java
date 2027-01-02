package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.Realm;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class CodexScreen extends Screen {
   private static final int W = 320;
   private static final int H = 200;
   private static final List<Realm> REALMS = Arrays.stream(Realm.values()).filter(var0 -> var0 != Realm.MORTAL).toList();
   private int page = Math.max(0, REALMS.indexOf(ClientHooks.data.realm));

   public CodexScreen() {
      super(Component.translatable("screen.jalandao.codex"));
   }

   protected void init() {
      int var1 = (this.width - 320) / 2;
      int var2 = (this.height - 200) / 2 + 200 - 24;
      this.addRenderableWidget(
         Button.builder(Component.literal("<"), var1x -> this.page = Math.floorMod(this.page - 1, REALMS.size()))
            .bounds(var1 + 8, var2, 40, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal(">"), var1x -> this.page = Math.floorMod(this.page + 1, REALMS.size()))
            .bounds(var1 + 320 - 48, var2, 40, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.back"), var1x -> this.minecraft.setScreen(new CultivationScreen()))
            .bounds(var1 + 160 - 40, var2, 80, 18)
            .build()
      );
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = (this.width - 320) / 2;
      int var6 = (this.height - 200) / 2;
      var1.fill(var5, var6, var5 + 320, var6 + 200, -267382760);
      var1.renderOutline(var5, var6, 320, 200, -3562969);
      Realm var7 = REALMS.get(this.page);
      int var8 = var7.ordinal() <= Realm.RADIANT.ordinal()
         ? var7.ordinal()
         : (var7.ordinal() <= Realm.HEAVEN_EARTH.ordinal() ? var7.ordinal() - Realm.RADIANT.ordinal() : var7.ordinal() - Realm.HEAVEN_EARTH.ordinal());
      var1.drawCenteredString(this.font, Component.translatable(var7.tier.key()), this.width / 2, var6 + 8, -7345960);
      int var9 = var6 + 20;
      var9 = this.paragraph(var1, Component.translatable(var7.tier.key() + ".desc"), var5 + 10, var9, -7303008) + 6;
      var1.drawCenteredString(
         this.font,
         Component.literal(var8 + ". ").append(Component.translatable(var7.key())),
         this.width / 2,
         var9,
         ClientHooks.data.realm == var7 ? -8585334 : -10138
      );
      var9 = this.paragraph(var1, Component.translatable(var7.key() + ".desc"), var5 + 10, var9 + 14, -1776404) + 6;
      this.paragraph(var1, Component.translatable(var7.key() + ".power"), var5 + 10, var9, -7345960);
      if (ClientHooks.data.realm == var7) {
         var1.drawCenteredString(this.font, Cultivation.realmName(var7, ClientHooks.data.stage), this.width / 2, var6 + 200 - 36, -8585334);
      }

      super.render(var1, var2, var3, var4);
   }

   private int paragraph(GuiGraphics var1, Component var2, int var3, int var4, int var5) {
      for (FormattedCharSequence var7 : this.font.split(var2, 300)) {
         var1.drawString(this.font, var7, var3, var4, var5);
         var4 += 10;
      }

      return var4;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
