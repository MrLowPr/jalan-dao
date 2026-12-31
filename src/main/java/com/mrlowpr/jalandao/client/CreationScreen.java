package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.CharacterCreation;
import com.mrlowpr.jalandao.path.CultivationPath;
import com.mrlowpr.jalandao.path.Origin;
import com.mrlowpr.jalandao.path.Sect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import javax.annotation.Nullable;
import java.util.List;

/** Empat langkah: nama, jalan, sekte, tempat lahir. */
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
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        if (step == 0) {
            EditBox full = field(x + 60, y + 60, CharacterCreation.FULL_NAME_MAX, fullName, "screen.jalandao.full_name");
            full.setResponder(value -> {
                fullName = value;
                refresh();
            });
            EditBox nick = field(x + 60, y + 100, CharacterCreation.NICKNAME_MAX, nickname, "screen.jalandao.nickname");
            nick.setResponder(value -> {
                nickname = value;
                refresh();
            });
            setInitialFocus(full);
        } else if (step == 1) {
            int row = y + 30;
            for (CultivationPath choice : CultivationPath.values()) {
                choice(x + 8, row, 90, Component.translatable(choice.key()), choice == path, () -> {
                    path = choice;
                    sect = Sect.NONE;
                });
                row += 24;
            }
        } else if (step == 2) {
            int row = y + 30;
            for (Sect choice : Sect.choices(path)) {
                choice(x + 8, row, 140, Component.translatable(choice.key()), choice == sect, () -> sect = choice);
                row += 24;
            }
        } else {
            Origin[] all = Origin.values();
            for (int i = 0; i < all.length; i++) {
                Origin choice = all[i];
                choice(x + 8 + (i % 2) * 154, y + 30 + (i / 2) * 24, 150, Component.translatable(choice.key()),
                        choice == origin, () -> origin = choice);
            }
            if (mayStay) {
                choice(x + 85, y + 102, 150, Component.translatable("screen.jalandao.stay"), origin == null, () -> origin = null);
            }
        }
        addRenderableWidget(Button.builder(Component.translatable(step == 0 ? "screen.jalandao.later" : "screen.jalandao.back"), b -> {
            if (step == 0) {
                onClose();
            } else {
                step--;
                rebuildWidgets();
            }
        }).bounds(x + 8, y + H - 24, 100, 18).build());
        next = addRenderableWidget(Button.builder(Component.translatable(step == 3 ? "screen.jalandao.begin" : "screen.jalandao.next"), b -> {
            if (step < 3) {
                step++;
                rebuildWidgets();
            } else {
                sent = true;
                Net.create(new Net.CreatePacket(fullName, nickname, path.id(), sect.id(), origin == null ? "" : origin.id()));
                onClose();
            }
        }).bounds(x + W - 108, y + H - 24, 100, 18).build());
        refresh();
    }

    private EditBox field(int x, int y, int max, String value, String label) {
        EditBox box = new EditBox(font, x, y, 200, 18, Component.translatable(label));
        box.setMaxLength(max);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    /** Tombol pilihan; yang terpilih diberi tanda. */
    private void choice(int x, int y, int w, MutableComponent label, boolean selected, Runnable pick) {
        Component text = selected ? Component.literal("» ").append(label).append(" «") : label;
        addRenderableWidget(Button.builder(text, b -> {
            pick.run();
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private void refresh() {
        if (next != null) {
            next.active = !CharacterCreation.clean(fullName, CharacterCreation.FULL_NAME_MAX).isEmpty()
                    && !CharacterCreation.clean(nickname, CharacterCreation.NICKNAME_MAX).isEmpty();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = left();
        int y = top();
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, Component.translatable("screen.jalandao.create." + step), width / 2, y + 10, 0xFFFFD866);
        if (step == 0) {
            g.drawString(font, Component.translatable("screen.jalandao.full_name"), x + 60, y + 49, 0xFFD8D8E0);
            g.drawString(font, Component.translatable("screen.jalandao.nickname"), x + 60, y + 89, 0xFFD8D8E0);
            paragraph(g, Component.translatable("screen.jalandao.create.intro"), x + 20, y + 134, W - 40, 0xFF9090A0);
        } else if (step == 1) {
            int line = y + 30;
            line = paragraph(g, Component.translatable(path.key() + ".desc"), x + 106, line, W - 114, 0xFFD8D8E0) + 4;
            line = paragraph(g, Component.translatable("screen.jalandao.breathing",
                    Component.translatable(path.key() + ".breathing")), x + 106, line, W - 114, 0xFF8FE8D8);
            line = paragraph(g, Component.translatable("screen.jalandao.method",
                    Component.translatable(path.key() + ".method")), x + 106, line, W - 114, 0xFFFFD866) + 4;
            List<Technique> list = Technique.of(path);
            for (Technique t : list) {
                Component name = Component.translatable("technique.jalandao.kind." + t.kind.ordinal(),
                        Component.translatable(t.key()), Component.translatable(t.realm.key()));
                line = paragraph(g, name, x + 106, line, W - 114, 0xFFB8B8C0);
            }
        } else if (step == 2) {
            int line = paragraph(g, Component.translatable(sect.key() + ".desc"), x + 156, y + 30, W - 164, 0xFFD8D8E0) + 6;
            paragraph(g, Component.translatable(sect == Sect.NONE ? "screen.jalandao.sect.none" : "screen.jalandao.sect.member"),
                    x + 156, line, W - 164, sect == Sect.NONE ? 0xFFFF9C7C : 0xFF7CFF8A);
        } else {
            Component text = Component.translatable(origin == null ? "screen.jalandao.stay.desc" : origin.key() + ".desc");
            paragraph(g, text, x + 16, y + 132, W - 32, 0xFFD8D8E0);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int paragraph(GuiGraphics g, Component value, int x, int y, int w, int color) {
        for (var part : font.split(value, w)) {
            g.drawString(font, part, x, y, color);
            y += 10;
        }
        return y;
    }

    @Override
    public void onClose() {
        if (!sent) Net.creationClosed();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
