package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class DuelScreen extends PortraitScreen {
   private final Net.DuelOfferPacket packet;

   public DuelScreen(Net.DuelOfferPacket packet) {
      super(Component.translatable(NpcKind.byOrdinal(packet.kind()).nameKey()), packet.entityId());
      this.packet = packet;
   }

   protected void init() {
      int x = this.left() + 180;
      int y = this.top() + 212;
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.duel.accept"), b -> {
         Net.duelAccept(this.packet.entityId());
         this.onClose();
      }).bounds(x, y, 110, 18).build());
      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.duel.decline"), b -> this.onClose()).bounds(x + 120, y, 110, 18).build());
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.frame(g, mouseX, mouseY);
      DuelTerms t = this.packet.terms();
      int y = this.top() + 8;
      y = this.text(g, Component.translatable("screen.jalandao.duel.title").append(": ").append(this.title), y, -10138);
      y = this.text(g, Component.translatable("screen.jalandao.duel.rules"), y + 4, -7345960);
      y = this.text(g, Component.translatable("screen.jalandao.duel.rule.time", new Object[]{t.seconds()}), y, -1776404);
      y = this.text(g, Component.translatable("screen.jalandao.duel.rule.yield", new Object[]{t.yieldPercent()}), y, -1776404);
      y = this.text(g, Component.translatable("screen.jalandao.duel.rule.ban"), y, -1776404);
      y = this.text(g, Component.translatable("screen.jalandao.duel.rule.ring"), y, -1776404);
      y = this.text(g, Component.translatable("screen.jalandao.duel.reward"), y + 4, -7346054);
      y = this.text(
         g,
         t.rewardAvailable()
            ? Component.translatable("screen.jalandao.duel.reward.value", new Object[]{t.rewardProgress(), t.rewardStones()})
            : Component.translatable("screen.jalandao.duel.reward.none"),
         y,
         -1776404
      );
      y = this.text(g, Component.translatable("screen.jalandao.duel.penalty"), y + 4, -32656);
      this.text(
         g,
         Component.translatable("screen.jalandao.duel.penalty.value", new Object[]{t.penaltyProgress(), t.penaltyStones(), t.cooldownSeconds() / 60}),
         y,
         -1776404
      );
      super.render(g, mouseX, mouseY, partialTick);
   }
}
