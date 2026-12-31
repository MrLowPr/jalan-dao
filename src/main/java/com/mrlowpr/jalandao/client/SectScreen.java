package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.path.Sect;
import com.mrlowpr.jalandao.path.SectDuties;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;

/** Pangkat, tugas harian, dan jatah sekte. */
public class SectScreen extends Screen {
    private static final int W = 300;
    private static final int H = 180;

    public SectScreen() {
        super(Component.translatable("screen.jalandao.sect"));
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2 + H - 24;
        if (ClientHooks.data.sect != Sect.NONE) {
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sect.submit"),
                    b -> Net.sect(Net.SectAction.SUBMIT)).bounds(x + 8, y, 92, 18).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.sect.stipend"),
                    b -> Net.sect(Net.SectAction.STIPEND)).bounds(x + 104, y, 92, 18).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> minecraft.setScreen(new CultivationScreen()))
                .bounds(x + 200, y, 92, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        CultivationData data = ClientHooks.data;
        g.drawCenteredString(font, Component.translatable(data.sect.key()), width / 2, y + 8, 0xFFFFD866);
        int line = y + 26;
        if (data.sect == Sect.NONE) {
            paragraph(g, Component.translatable("screen.jalandao.sect.none"), x + 10, line, 0xFFFF9C7C);
        } else if (minecraft.level != null) {
            long now = minecraft.level.getGameTime();
            var duty = SectDuties.duty(SectDuties.day(now), minecraft.level.getDifficulty() == Difficulty.PEACEFUL);
            line = paragraph(g, Component.translatable("screen.jalandao.sect.rank", Component.translatable(
                    "rank.jalandao." + SectDuties.rank(data.contribution).ordinal()), data.contribution), x + 10, line, 0xFFFFFFFF);
            line = paragraph(g, Component.translatable("screen.jalandao.sect.bonus",
                    (int) Math.round((SectDuties.meditationBonus(data, now) - 1) * 100)), x + 10, line, 0xFF8FE8D8) + 6;
            line = paragraph(g, Component.translatable("duty.jalandao." + duty.name().toLowerCase(java.util.Locale.ROOT), duty.count),
                    x + 10, line, 0xFFC9C070);
            boolean done = SectDuties.doneToday(data, now);
            line = paragraph(g, done ? Component.translatable("screen.jalandao.sect.complete")
                    : Component.translatable("screen.jalandao.sect.progress",
                    duty == SectDuties.Duty.HUNT ? SectDuties.progress(data, now)
                            : Math.min(duty.count, minecraft.player.getInventory().countItem(SectDuties.item(duty))),
                    duty.count), x + 10, line, done ? 0xFF7CFF8A : 0xFFD8D8E0) + 6;
            if (SectDuties.suspended(data, now)) {
                paragraph(g, Component.translatable("message.jalandao.sect.suspended"), x + 10, line, 0xFFFF7C7C);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int paragraph(GuiGraphics g, Component value, int x, int y, int color) {
        for (var part : font.split(value, W - 20)) {
            g.drawString(font, part, x, y, color);
            y += 10;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
