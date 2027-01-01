package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.quest.QuestBoard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

/** Daftar quest papan, satu quest per halaman supaya terbaca di skala GUI apa pun. */
public class BoardScreen extends Screen {
    private static final int W = 240;
    private static final int H = 160;

    private ListTag quests;
    private int page;

    public BoardScreen(CompoundTag state) {
        super(Component.translatable("screen.jalandao.board.title"));
        quests = state.getList("quests", Tag.TAG_COMPOUND);
    }

    public void update(CompoundTag state) {
        quests = state.getList("quests", Tag.TAG_COMPOUND);
        rebuildWidgets();
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        page = Math.max(0, Math.min(page, quests.size() - 1));
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(x + 8, y + H - 26, 24, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(x + W - 32, y + H - 26, 24, 18).build());
        if (quests.isEmpty()) return;
        CompoundTag quest = quests.getCompound(page);
        int id = quest.getInt("id");
        if (quest.getBoolean("mine")) {
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.board.turnin"),
                    b -> Net.boardAction(QuestBoard.TURN_IN, id)).bounds(x + 40, y + H - 26, 76, 18).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.board.abandon"),
                    b -> Net.boardAction(QuestBoard.ABANDON, id)).bounds(x + 124, y + H - 26, 76, 18).build());
        } else {
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.board.accept"),
                    b -> Net.boardAction(QuestBoard.ACCEPT, id)).bounds(x + 60, y + H - 26, 120, 18).build());
        }
    }

    private void turn(int by) {
        if (quests.isEmpty()) return;
        page = Math.floorMod(page + by, quests.size());
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFFFFD866);
        if (quests.isEmpty()) {
            g.drawCenteredString(font, Component.translatable("screen.jalandao.board.empty"), width / 2, y + 60, 0xFFC0C0C8);
        } else {
            CompoundTag quest = quests.getCompound(page);
            String type = quest.getString("type").toLowerCase(java.util.Locale.ROOT);
            line(g, Component.literal((page + 1) + "/" + quests.size()), y + 20, 0xFF9090A0);
            line(g, Component.translatable("screen.jalandao.board.poster",
                    Component.translatable("npc.jalandao." + quest.getString("poster"))), y + 36, 0xFF8FE8D8);
            line(g, Component.translatable("screen.jalandao.board.type." + type, quest.getInt("count")), y + 52, 0xFFE4E4EC);
            line(g, Component.translatable("screen.jalandao.board.reward", quest.getInt("coins"), quest.getInt("stones")),
                    y + 68, 0xFFC9C070);
            if (quest.getBoolean("mine")) {
                line(g, Component.translatable("screen.jalandao.board.progress", quest.getInt("done"), quest.getInt("count")),
                        y + 88, 0xFF7CFF8A);
                String rival = quest.getString("rival");
                if (!rival.isEmpty()) {
                    int seconds = quest.getInt("seconds");
                    line(g, Component.translatable("screen.jalandao.board.rival",
                            Component.translatable("npc.jalandao." + rival),
                            seconds / 60 + ":" + String.format("%02d", seconds % 60)), y + 104, 0xFFFF8080);
                }
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void line(GuiGraphics g, Component text, int y, int color) {
        g.drawCenteredString(font, text, width / 2, y, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
