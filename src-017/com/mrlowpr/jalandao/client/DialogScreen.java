package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class DialogScreen extends PortraitScreen {
   private static final int BUTTONS_Y = 128;
   private final Net.DialogPacket packet;
   private final NpcKind kind;

   public DialogScreen(Net.DialogPacket packet) {
      super(Component.translatable(NpcKind.byOrdinal(packet.kind()).nameKey()), packet.entityId());
      this.packet = packet;
      this.kind = NpcKind.byOrdinal(packet.kind());
   }

   private NpcQuests.Status status() {
      return NpcQuests.Status.values()[this.packet.status()];
   }

   protected void init() {
      int y = this.top() + 128;
      if (this.kind.can(NpcKind.Cap.TRADE)) {
         y = this.button(y, Component.translatable("screen.jalandao.npc.trade"), NpcKind.Cap.TRADE, true, false);
      }

      if (this.kind.can(NpcKind.Cap.QUEST) && this.status() != NpcQuests.Status.NONE) {
         NpcQuests.Status status = this.status();

         MutableComponent label = switch (status) {
            case AVAILABLE -> Component.translatable("screen.jalandao.npc.quest.accept");
            case ACTIVE -> Component.translatable("screen.jalandao.npc.quest.active", new Object[]{this.packet.progress(), this.packet.needed()});
            case READY -> Component.translatable("screen.jalandao.npc.quest.ready");
            case COOLDOWN -> Component.translatable("screen.jalandao.npc.quest.cooldown");
            default -> Component.translatable("screen.jalandao.npc.quest.finished");
         };
         boolean active = status == NpcQuests.Status.AVAILABLE || status == NpcQuests.Status.READY;
         y = this.button(y, label, NpcKind.Cap.QUEST, active, false);
      }

      if (this.kind.can(NpcKind.Cap.QUEST)) {
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.npc.board"), b -> Net.boardAction(0, this.packet.entityId()))
               .bounds(this.left() + 180, y, 230, 18)
               .build()
         );
         y += 22;
      }

      if (this.kind.can(NpcKind.Cap.DUEL)) {
         y = this.button(y, Component.translatable("screen.jalandao.npc.duel"), NpcKind.Cap.DUEL, true, false);
      }

      if (this.kind.can(NpcKind.Cap.TEACH)) {
         int price = this.kind == NpcKind.LELUHUR ? 0 : (this.kind == NpcKind.PERTAPA ? 16 : 8);
         y = this.button(y, Component.translatable("screen.jalandao.npc.teach", new Object[]{price}), NpcKind.Cap.TEACH, true, true);
      }

      if (this.kind.can(NpcKind.Cap.HEAL)) {
         y = this.button(y, Component.translatable("screen.jalandao.npc.heal"), NpcKind.Cap.HEAL, true, true);
      }

      this.addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.npc.bye"), b -> this.onClose()).bounds(this.left() + 180, y, 230, 18).build());
   }

   private int button(int y, Component label, NpcKind.Cap action, boolean active, boolean close) {
      Button button = Button.builder(label, b -> {
         Net.npcAction(this.packet.entityId(), action);
         if (close) {
            this.onClose();
         }
      }).bounds(this.left() + 180, y, 230, 18).build();
      button.active = active;
      this.addRenderableWidget(button);
      return y + 22;
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.frame(g, mouseX, mouseY);
      int y = this.top() + 10;
      y = this.text(g, this.title, y, -10138);
      Component realm = ClientHooks.data.realm.canSense(this.kind.realm)
         ? Cultivation.realmName(this.kind.realm, this.kind.stage)
         : Component.translatable("screen.jalandao.realm_unknown");
      y = this.text(g, realm, y + 2, -7345960);
      y = this.text(g, Component.translatable(this.kind.nameKey() + ".line" + (this.packet.line() + 1)), y + 6, -1776404);
      if (this.kind.can(NpcKind.Cap.QUEST) && this.status() != NpcQuests.Status.FINISHED && this.status() != NpcQuests.Status.NONE) {
         String key = "quest.jalandao." + this.kind.id + (this.kind == NpcKind.KETUA_SEKTE ? "." + this.packet.step() : "");
         this.text(g, Component.translatable(key), y + 4, -3555216);
      }

      super.render(g, mouseX, mouseY, partialTick);
   }
}
