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
   private static final List<Realm> REALMS = Arrays.stream(Realm.values()).filter(r -> r != Realm.MORTAL).toList();
   private int page = Math.max(0, REALMS.indexOf(ClientHooks.data.realm));

   public CodexScreen() {
      super(Component.translatable("screen.jalandao.codex"));
   }

   protected void init() {
      int x = (this.width - 320) / 2;
      int y = (this.height - 200) / 2 + 200 - 24;
      this.addRenderableWidget(
         Button.builder(Component.literal("<"), b -> this.page = Math.floorMod(this.page - 1, REALMS.size())).bounds(x + 8, y, 40, 18).build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal(">"), b -> this.page = Math.floorMod(this.page + 1, REALMS.size()))
            .bounds(x + 320 - 48, y, 40, 18)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(new CultivationScreen())).bounds(x + 160 - 40, y, 80, 18).build()
      );
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = (this.width - 320) / 2;
      int y = (this.height - 200) / 2;
      g.fill(x, y, x + 320, y + 200, -267382760);
      g.renderOutline(x, y, 320, 200, -3562969);
      Realm realm = REALMS.get(this.page);
      int number = realm.ordinal() <= Realm.RADIANT.ordinal()
         ? realm.ordinal()
         : (realm.ordinal() <= Realm.HEAVEN_EARTH.ordinal() ? realm.ordinal() - Realm.RADIANT.ordinal() : realm.ordinal() - Realm.HEAVEN_EARTH.ordinal());
      g.drawCenteredString(this.font, Component.translatable(realm.tier.key()), this.width / 2, y + 8, -7345960);
      int line = y + 20;
      line = this.paragraph(g, Component.translatable(realm.tier.key() + ".desc"), x + 10, line, -7303008) + 6;
      g.drawCenteredString(
         this.font,
         Component.literal(number + ". ").append(Component.translatable(realm.key())),
         this.width / 2,
         line,
         ClientHooks.data.realm == realm ? -8585334 : -10138
      );
      line = this.paragraph(g, Component.translatable(realm.key() + ".desc"), x + 10, line + 14, -1776404) + 6;
      this.paragraph(g, Component.translatable(realm.key() + ".power"), x + 10, line, -7345960);
      if (ClientHooks.data.realm == realm) {
         g.drawCenteredString(this.font, Cultivation.realmName(realm, ClientHooks.data.stage), this.width / 2, y + 200 - 36, -8585334);
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private int paragraph(GuiGraphics g, Component value, int x, int y, int color) {
      for (FormattedCharSequence part : this.font.split(value, 300)) {
         g.drawString(this.font, part, x, y, color);
         y += 10;
      }

      return y;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
