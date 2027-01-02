package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class DuelScreen extends PortraitScreen {
   private final Net.DuelOfferPacket packet;

   public DuelScreen(Net.DuelOfferPacket var1) {
      super(Component.translatable(NpcKind.byOrdinal(var1.kind()).nameKey()), var1.entityId());
      this.packet = var1;
   }

   protected void init() {
      int var1 = this.left() + 180;
      int var2 = this.top() + 212;
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.duel.accept"), var1x -> {
         Net.duelAccept(this.packet.entityId());
         this.onClose();
      }).bounds(var1, var2, 110, 18).build());
      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.duel.decline"), var1x -> this.onClose()).bounds(var1 + 120, var2, 110, 18).build()
      );
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.frame(var1, var2, var3);
      DuelTerms var5 = this.packet.terms();
      int var6 = this.top() + 8;
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.title").append(": ").append(this.title), var6, -10138);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.rules"), var6 + 4, -7345960);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.rule.time", new Object[]{var5.seconds()}), var6, -1776404);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.rule.yield", new Object[]{var5.yieldPercent()}), var6, -1776404);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.rule.ban"), var6, -1776404);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.rule.ring"), var6, -1776404);
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.reward"), var6 + 4, -7346054);
      var6 = this.text(
         var1,
         var5.rewardAvailable()
            ? Component.translatable("screen.jalandao.duel.reward.value", new Object[]{var5.rewardProgress(), var5.rewardStones()})
            : Component.translatable("screen.jalandao.duel.reward.none"),
         var6,
         -1776404
      );
      var6 = this.text(var1, Component.translatable("screen.jalandao.duel.penalty"), var6 + 4, -32656);
      this.text(
         var1,
         Component.translatable("screen.jalandao.duel.penalty.value", new Object[]{var5.penaltyProgress(), var5.penaltyStones(), var5.cooldownSeconds() / 60}),
         var6,
         -1776404
      );
      super.render(var1, var2, var3, var4);
   }
}
