package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.boss.BossKind;
import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Technique;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Panel status sekaligus panduan singkat. */
public class CultivationScreen extends Screen {
    private static final int W = 320;
    private static final int H = 236;
    private boolean guide;

    public CultivationScreen() {
        super(Component.translatable("screen.jalandao.title"));
    }

    @Override
    protected void init() {
        int x = (width - W) / 2 + 5;
        int y = (height - H) / 2 + H - 22;
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sit"), b -> {
            Net.send(Net.Action.MEDITATE);
            onClose();
        }).bounds(x, y, 58, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("key.jalandao.breakthrough"), b -> {
            Net.send(Net.Action.BREAKTHROUGH);
            onClose();
        }).bounds(x + 63, y, 58, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.codex"), b -> minecraft.setScreen(new CodexScreen()))
                .bounds(x + 126, y, 58, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sect"), b -> minecraft.setScreen(new SectScreen()))
                .bounds(x + 189, y, 58, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide"), b -> guide = !guide)
                .bounds(x + 252, y, 58, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, title, width / 2, y + 6, 0xFFFFD866);
        int line = y + 18;
        if (guide) {
            for (int i = 1; i <= 8; i++) {
                var lines = font.split(Component.translatable("guide.jalandao." + i), W - 16);
                for (var text : lines) {
                    g.drawString(font, text, x + 8, line, 0xFFD8D8E0);
                    line += 10;
                }
            }
        } else {
            CultivationData data = ClientHooks.data;
            if (data.created) {
                line = row(g, x, line, "screen.jalandao.name", Component.literal(data.fullName + " (" + data.nickname + ")"));
                line = row(g, x, line, "screen.jalandao.path", data.path == null ? Component.literal("-")
                        : Component.translatable(data.path.key()));
                line = row(g, x, line, "screen.jalandao.sect", Component.translatable(data.sect.key()));
            }
            line = row(g, x, line, "screen.jalandao.realm", Cultivation.realmName(data.realm, data.stage));
            line = row(g, x, line, "screen.jalandao.root", Cultivation.rootName(data.root)
                    .append(" x" + data.root.speed()));
            line = row(g, x, line, "screen.jalandao.progress", Component.literal((int) data.progress + " / " + data.needed()));
            line = row(g, x, line, "screen.jalandao.qi", Component.literal((int) data.qi + " / " + data.maxQi()));
            String percent = (int) Math.floor(data.successChance() * 100 + 1e-6) + "%";
            line = row(g, x, line, "screen.jalandao.chance", data.isMajorStep() && data.realm.tribulationStrikes() > 0
                    ? Component.translatable("screen.jalandao.tribulation", percent, data.realm.tribulationStrikes())
                    : Component.literal(percent));
            line = row(g, x, line, "screen.jalandao.marks",
                    Component.literal(data.markCount() + " / " + BossKind.values().length));
            line += 4;
            if (data.path != null) {
                g.drawString(font, Component.translatable(data.path.key() + ".breathing"), x + 8, line, 0xFF8FE8D8);
                g.drawString(font, Component.translatable(data.path.key() + ".method"), x + 8, line + 10, 0xFFFFD866);
                line += 21;
            }
            g.drawString(font, Component.translatable("screen.jalandao.techniques"), x + 8, line, 0xFFFFD866);
            line += 10;
            if (data.techniques().isEmpty()) {
                g.drawString(font, Component.translatable("screen.jalandao.no_technique"), x + 10, line, 0xFF9090A0);
            }
            int i = 0;
            for (Technique t : data.techniques()) {
                MutableComponent name = Component.translatable(t.key()).append(" " + t.cost);
                g.drawString(font, name, x + 10 + (i % 2) * 154, line + (i / 2) * 10,
                        t == data.selectedTechnique() ? 0xFF7CFF8A : 0xFFB8B8C0);
                i++;
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int row(GuiGraphics g, int x, int y, String key, Component value) {
        g.drawString(font, Component.translatable(key), x + 8, y, 0xFF9090A0);
        g.drawString(font, value, x + 96, y, 0xFFFFFFFF);
        return y + 11;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
