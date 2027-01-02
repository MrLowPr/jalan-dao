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

   public CreationScreen(boolean mayStay) {
      super(Component.translatable("screen.jalandao.create"));
      this.mayStay = mayStay;
   }

   private int left() {
      return (this.width - 320) / 2;
   }

   private int top() {
      return (this.height - 232) / 2;
   }

   protected void init() {
      int x = this.left();
      int y = this.top();
      if (this.step == 0) {
         EditBox full = this.field(x + 60, y + 60, 32, this.fullName, "screen.jalandao.full_name");
         full.setResponder(value -> {
            this.fullName = value;
            this.refresh();
         });
         EditBox nick = this.field(x + 60, y + 100, 16, this.nickname, "screen.jalandao.nickname");
         nick.setResponder(value -> {
            this.nickname = value;
            this.refresh();
         });
         this.setInitialFocus(full);
      } else if (this.step == 1) {
         int row = y + 30;

         for (CultivationPath choice : CultivationPath.values()) {
            this.choice(x + 8, row, 90, Component.translatable(choice.key()), choice == this.path, () -> {
               this.path = choice;
               this.sect = Sect.NONE;
            });
            row += 24;
         }
      } else if (this.step == 2) {
         int row = y + 30;

         for (Sect choice : Sect.choices(this.path)) {
            this.choice(x + 8, row, 140, Component.translatable(choice.key()), choice == this.sect, () -> this.sect = choice);
            row += 24;
         }
      } else {
         Origin[] all = Origin.values();

         for (int i = 0; i < all.length; i++) {
            Origin choice = all[i];
            this.choice(x + 8 + i % 2 * 154, y + 30 + i / 2 * 24, 150, Component.translatable(choice.key()), choice == this.origin, () -> this.origin = choice);
         }

         if (this.mayStay) {
            this.choice(x + 85, y + 102, 150, Component.translatable("screen.jalandao.stay"), this.origin == null, () -> this.origin = null);
         }
      }

      this.addRenderableWidget(Button.builder(Component.translatable(this.step == 0 ? "screen.jalandao.later" : "screen.jalandao.back"), b -> {
         if (this.step == 0) {
            this.onClose();
         } else {
            this.step--;
            this.rebuildWidgets();
         }
      }).bounds(x + 8, y + 232 - 24, 100, 18).build());
      this.next = (Button)this.addRenderableWidget(Button.builder(Component.translatable(this.step == 3 ? "screen.jalandao.begin" : "screen.jalandao.next"), b -> {
         if (this.step < 3) {
            this.step++;
            this.rebuildWidgets();
         } else {
            this.sent = true;
            Net.create(new Net.CreatePacket(this.fullName, this.nickname, this.path.id(), this.sect.id(), this.origin == null ? "" : this.origin.id()));
            this.onClose();
         }
      }).bounds(x + 320 - 108, y + 232 - 24, 100, 18).build());
      this.refresh();
   }

   private EditBox field(int x, int y, int max, String value, String label) {
      EditBox box = new EditBox(this.font, x, y, 200, 18, Component.translatable(label));
      box.setMaxLength(max);
      box.setValue(value);
      return (EditBox)this.addRenderableWidget(box);
   }

   private void choice(int x, int y, int w, MutableComponent label, boolean selected, Runnable pick) {
      Component text = selected ? Component.literal("» ").append(label).append(" «") : label;
      this.addRenderableWidget(Button.builder(text, b -> {
         pick.run();
         this.rebuildWidgets();
      }).bounds(x, y, w, 20).build());
   }

   private void refresh() {
      if (this.next != null) {
         this.next.active = !CharacterCreation.clean(this.fullName, 32).isEmpty() && !CharacterCreation.clean(this.nickname, 16).isEmpty();
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      int x = this.left();
      int y = this.top();
      g.fill(x, y, x + 320, y + 232, -267382760);
      g.renderOutline(x, y, 320, 232, -3562969);
      g.drawCenteredString(this.font, Component.translatable("screen.jalandao.create." + this.step), this.width / 2, y + 10, -10138);
      if (this.step == 0) {
         g.drawString(this.font, Component.translatable("screen.jalandao.full_name"), x + 60, y + 49, -2565920);
         g.drawString(this.font, Component.translatable("screen.jalandao.nickname"), x + 60, y + 89, -2565920);
         this.paragraph(g, Component.translatable("screen.jalandao.create.intro"), x + 20, y + 134, 280, -7303008);
      } else if (this.step == 1) {
         int line = y + 30;
         line = this.paragraph(g, Component.translatable(this.path.key() + ".desc"), x + 106, line, 206, -2565920) + 4;
         line = this.paragraph(
            g,
            Component.translatable("screen.jalandao.breathing", new Object[]{Component.translatable(this.path.key() + ".breathing")}),
            x + 106,
            line,
            206,
            -7345960
         );
         line = this.paragraph(
               g, Component.translatable("screen.jalandao.method", new Object[]{Component.translatable(this.path.key() + ".method")}), x + 106, line, 206, -10138
            )
            + 4;

         for (Technique t : Technique.of(this.path)) {
            Component name = Component.translatable(
               "technique.jalandao.kind." + t.kind.ordinal(), new Object[]{Component.translatable(t.key()), Component.translatable(t.realm.key())}
            );
            line = this.paragraph(g, name, x + 106, line, 206, -4671296);
         }
      } else if (this.step == 2) {
         int line = this.paragraph(g, Component.translatable(this.sect.key() + ".desc"), x + 156, y + 30, 156, -2565920) + 6;
         this.paragraph(
            g,
            Component.translatable(this.sect == Sect.NONE ? "screen.jalandao.sect.none" : "screen.jalandao.sect.member"),
            x + 156,
            line,
            156,
            this.sect == Sect.NONE ? -25476 : -8585334
         );
      } else {
         Component text = Component.translatable(this.origin == null ? "screen.jalandao.stay.desc" : this.origin.key() + ".desc");
         this.paragraph(g, text, x + 16, y + 132, 288, -2565920);
      }

      super.render(g, mouseX, mouseY, partialTick);
   }

   private int paragraph(GuiGraphics g, Component value, int x, int y, int w, int color) {
      for (FormattedCharSequence part : this.font.split(value, w)) {
         g.drawString(this.font, part, x, y, color);
         y += 10;
      }

      return y;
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
