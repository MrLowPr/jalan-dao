package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

public class CreationScreen extends Screen {
   private static final int W = 320;
   private static final int H = 232;
   private final boolean mayStay;
   private int step;
   private String fullName = "";
   private String nickname = "";
   private CultivationPath path = CultivationPath.RIGHTEOUS;
   private Sect sect = Sect.NONE;
   @Nullable
   private Origin origin = Origin.PLAINS;
   private Button next;
   private boolean sent;

   public CreationScreen(boolean var1) {
      super(Component.translatable("screen.jalandao.create"));
      this.mayStay = var1;
   }

   private int left() {
      return (this.width - 320) / 2;
   }

   private int top() {
      return (this.height - 232) / 2;
   }

   protected void init() {
      int var1 = this.left();
      int var2 = this.top();
      if (this.step == 0) {
         EditBox var3 = this.field(var1 + 60, var2 + 60, 32, this.fullName, "screen.jalandao.full_name");
         var3.setResponder(var1x -> {
            this.fullName = var1x;
            this.refresh();
         });
         EditBox var4 = this.field(var1 + 60, var2 + 100, 16, this.nickname, "screen.jalandao.nickname");
         var4.setResponder(var1x -> {
            this.nickname = var1x;
            this.refresh();
         });
         this.setInitialFocus(var3);
      } else if (this.step == 1) {
         int var8 = var2 + 30;

         for (CultivationPath var7 : CultivationPath.values()) {
            this.choice(var1 + 8, var8, 90, Component.translatable(var7.key()), var7 == this.path, () -> {
               this.path = var7;
               this.sect = Sect.NONE;
            });
            var8 += 24;
         }
      } else if (this.step == 2) {
         int var9 = var2 + 30;

         for (Sect var14 : Sect.choices(this.path)) {
            this.choice(var1 + 8, var9, 140, Component.translatable(var14.key()), var14 == this.sect, () -> this.sect = var14);
            var9 += 24;
         }
      } else {
         Origin[] var10 = Origin.values();

         for (int var13 = 0; var13 < var10.length; var13++) {
            Origin var15 = var10[var13];
            this.choice(
               var1 + 8 + var13 % 2 * 154, var2 + 30 + var13 / 2 * 24, 150, Component.translatable(var15.key()), var15 == this.origin, () -> this.origin = var15
            );
         }

         if (this.mayStay) {
            this.choice(var1 + 85, var2 + 102, 150, Component.translatable("screen.jalandao.stay"), this.origin == null, () -> this.origin = null);
         }
      }

      this.addRenderableWidget(Button.builder(Component.translatable(this.step == 0 ? "screen.jalandao.later" : "screen.jalandao.back"), var1x -> {
         if (this.step == 0) {
            this.onClose();
         } else {
            this.step--;
            this.rebuildWidgets();
         }
      }).bounds(var1 + 8, var2 + 232 - 24, 100, 18).build());
      this.next = (Button)this.addRenderableWidget(Button.builder(Component.translatable(this.step == 3 ? "screen.jalandao.begin" : "screen.jalandao.next"), var1x -> {
         if (this.step < 3) {
            this.step++;
            this.rebuildWidgets();
         } else {
            this.sent = true;
            Net.create(new Net.CreatePacket(this.fullName, this.nickname, this.path.id(), this.sect.id(), this.origin == null ? "" : this.origin.id()));
            this.onClose();
         }
      }).bounds(var1 + 320 - 108, var2 + 232 - 24, 100, 18).build());
      this.refresh();
   }

   private EditBox field(int var1, int var2, int var3, String var4, String var5) {
      EditBox var6 = new EditBox(this.font, var1, var2, 200, 18, Component.translatable(var5));
      var6.setMaxLength(var3);
      var6.setValue(var4);
      return (EditBox)this.addRenderableWidget(var6);
   }

   private void choice(int var1, int var2, int var3, MutableComponent var4, boolean var5, Runnable var6) {
      MutableComponent var7 = var5 ? Component.literal("» ").append(var4).append(" «") : var4;
      this.addRenderableWidget(Button.builder(var7, var2x -> {
         var6.run();
         this.rebuildWidgets();
      }).bounds(var1, var2, var3, 20).build());
   }

   private void refresh() {
      if (this.next != null) {
         this.next.active = !CharacterCreation.clean(this.fullName, 32).isEmpty() && !CharacterCreation.clean(this.nickname, 16).isEmpty();
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.renderBackground(var1);
      int var5 = this.left();
      int var6 = this.top();
      var1.fill(var5, var6, var5 + 320, var6 + 232, -267382760);
      var1.renderOutline(var5, var6, 320, 232, -3562969);
      var1.drawCenteredString(this.font, Component.translatable("screen.jalandao.create." + this.step), this.width / 2, var6 + 10, -10138);
      if (this.step == 0) {
         var1.drawString(this.font, Component.translatable("screen.jalandao.full_name"), var5 + 60, var6 + 49, -2565920);
         var1.drawString(this.font, Component.translatable("screen.jalandao.nickname"), var5 + 60, var6 + 89, -2565920);
         this.paragraph(var1, Component.translatable("screen.jalandao.create.intro"), var5 + 20, var6 + 134, 280, -7303008);
      } else if (this.step == 1) {
         int var7 = var6 + 30;
         var7 = this.paragraph(var1, Component.translatable(this.path.key() + ".desc"), var5 + 106, var7, 206, -2565920) + 4;
         var7 = this.paragraph(
            var1,
            Component.translatable("screen.jalandao.breathing", new Object[]{Component.translatable(this.path.key() + ".breathing")}),
            var5 + 106,
            var7,
            206,
            -7345960
         );
         var7 = this.paragraph(
               var1,
               Component.translatable("screen.jalandao.method", new Object[]{Component.translatable(this.path.key() + ".method")}),
               var5 + 106,
               var7,
               206,
               -10138
            )
            + 4;

         for (Technique var10 : Technique.of(this.path)) {
            MutableComponent var11 = Component.translatable(
               "technique.jalandao.kind." + var10.kind.ordinal(), new Object[]{Component.translatable(var10.key()), Component.translatable(var10.realm.key())}
            );
            var7 = this.paragraph(var1, var11, var5 + 106, var7, 206, -4671296);
         }
      } else if (this.step == 2) {
         int var15 = this.paragraph(var1, Component.translatable(this.sect.key() + ".desc"), var5 + 156, var6 + 30, 156, -2565920) + 6;
         this.paragraph(
            var1,
            Component.translatable(this.sect == Sect.NONE ? "screen.jalandao.sect.none" : "screen.jalandao.sect.member"),
            var5 + 156,
            var15,
            156,
            this.sect == Sect.NONE ? -25476 : -8585334
         );
      } else {
         MutableComponent var16 = Component.translatable(this.origin == null ? "screen.jalandao.stay.desc" : this.origin.key() + ".desc");
         this.paragraph(var1, var16, var5 + 16, var6 + 132, 288, -2565920);
      }

      super.render(var1, var2, var3, var4);
   }

   private int paragraph(GuiGraphics var1, Component var2, int var3, int var4, int var5, int var6) {
      for (FormattedCharSequence var8 : this.font.split(var2, var5)) {
         var1.drawString(this.font, var8, var3, var4, var6);
         var4 += 10;
      }

      return var4;
   }

   public void onClose() {
      if (!this.sent) {
         Net.creationClosed();
      }

      super.onClose();
   }

   public boolean isPauseScreen() {
      return false;
   }
}
