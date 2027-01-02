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

   public DialogScreen(Net.DialogPacket var1) {
      super(Component.translatable(NpcKind.byOrdinal(var1.kind()).nameKey()), var1.entityId());
      this.packet = var1;
      this.kind = NpcKind.byOrdinal(var1.kind());
   }

   private NpcQuests.Status status() {
      return NpcQuests.Status.values()[this.packet.status()];
   }

   protected void init() {
      int var1 = this.top() + 128;
      if (this.kind.can(NpcKind.Cap.TRADE)) {
         var1 = this.button(var1, Component.translatable("screen.jalandao.npc.trade"), NpcKind.Cap.TRADE, true, false);
      }

      if (this.kind.can(NpcKind.Cap.QUEST) && this.status() != NpcQuests.Status.NONE) {
         NpcQuests.Status var2 = this.status();

         MutableComponent var3 = switch (var2) {
            case AVAILABLE -> Component.translatable("screen.jalandao.npc.quest.accept");
            case ACTIVE -> Component.translatable("screen.jalandao.npc.quest.active", new Object[]{this.packet.progress(), this.packet.needed()});
            case READY -> Component.translatable("screen.jalandao.npc.quest.ready");
            case COOLDOWN -> Component.translatable("screen.jalandao.npc.quest.cooldown");
            default -> Component.translatable("screen.jalandao.npc.quest.finished");
         };
         boolean var4 = var2 == NpcQuests.Status.AVAILABLE || var2 == NpcQuests.Status.READY;
         var1 = this.button(var1, var3, NpcKind.Cap.QUEST, var4, false);
      }

      if (this.kind.can(NpcKind.Cap.QUEST)) {
         this.addRenderableWidget(
            Button.builder(Component.translatable("screen.jalandao.npc.board"), var1x -> Net.boardAction(0, this.packet.entityId()))
               .bounds(this.left() + 180, var1, 230, 18)
               .build()
         );
         var1 += 22;
      }

      if (this.kind.can(NpcKind.Cap.DUEL)) {
         var1 = this.button(var1, Component.translatable("screen.jalandao.npc.duel"), NpcKind.Cap.DUEL, true, false);
      }

      if (this.kind.can(NpcKind.Cap.TEACH)) {
         int var5 = this.kind == NpcKind.LELUHUR ? 0 : (this.kind == NpcKind.PERTAPA ? 16 : 8);
         var1 = this.button(var1, Component.translatable("screen.jalandao.npc.teach", new Object[]{var5}), NpcKind.Cap.TEACH, true, true);
      }

      if (this.kind.can(NpcKind.Cap.HEAL)) {
         var1 = this.button(var1, Component.translatable("screen.jalandao.npc.heal"), NpcKind.Cap.HEAL, true, true);
      }

      this.addRenderableWidget(
         Button.builder(Component.translatable("screen.jalandao.npc.bye"), var1x -> this.onClose()).bounds(this.left() + 180, var1, 230, 18).build()
      );
   }

   private int button(int var1, Component var2, NpcKind.Cap var3, boolean var4, boolean var5) {
      Button var6 = Button.builder(var2, var3x -> {
         Net.npcAction(this.packet.entityId(), var3);
         if (var5) {
            this.onClose();
         }
      }).bounds(this.left() + 180, var1, 230, 18).build();
      var6.active = var4;
      this.addRenderableWidget(var6);
      return var1 + 22;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.frame(var1, var2, var3);
      int var5 = this.top() + 10;
      var5 = this.text(var1, this.title, var5, -10138);
      MutableComponent var6 = ClientHooks.data.realm.canSense(this.kind.realm)
         ? Cultivation.realmName(this.kind.realm, this.kind.stage)
         : Component.translatable("screen.jalandao.realm_unknown");
      var5 = this.text(var1, var6, var5 + 2, -7345960);
      var5 = this.text(var1, Component.translatable(this.kind.nameKey() + ".line" + (this.packet.line() + 1)), var5 + 6, -1776404);
      if (this.kind.can(NpcKind.Cap.QUEST) && this.status() != NpcQuests.Status.FINISHED && this.status() != NpcQuests.Status.NONE) {
         String var7 = "quest.jalandao." + this.kind.id + (this.kind == NpcKind.KETUA_SEKTE ? "." + this.packet.step() : "");
         this.text(var1, Component.translatable(var7), var5 + 4, -3555216);
      }

      super.render(var1, var2, var3, var4);
   }
}
