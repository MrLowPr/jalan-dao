package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Percakapan dengan NPC: nama, ranah, ucapan, keterangan misi, dan tombol layanannya. */
public class DialogScreen extends Screen {
    private static final int W = 320;
    private static final int H = 220;
    private final Net.DialogPacket packet;
    private final NpcKind kind;

    public DialogScreen(Net.DialogPacket packet) {
        super(Component.translatable(NpcKind.byOrdinal(packet.kind()).nameKey()));
        this.packet = packet;
        this.kind = NpcKind.byOrdinal(packet.kind());
    }

    private NpcQuests.Status status() {
        return NpcQuests.Status.values()[packet.status()];
    }

    @Override
    protected void init() {
        int y = (height - H) / 2 + 96;
        if (kind.can(NpcKind.Cap.TRADE)) y = button(y, Component.translatable("screen.jalandao.npc.trade"), NpcKind.Cap.TRADE, true, false);
        if (kind.can(NpcKind.Cap.QUEST) && status() != NpcQuests.Status.NONE) {
            NpcQuests.Status status = status();
            MutableComponent label = switch (status) {
                case AVAILABLE -> Component.translatable("screen.jalandao.npc.quest.accept");
                case ACTIVE -> Component.translatable("screen.jalandao.npc.quest.active", packet.progress(), packet.needed());
                case READY -> Component.translatable("screen.jalandao.npc.quest.ready");
                case COOLDOWN -> Component.translatable("screen.jalandao.npc.quest.cooldown");
                default -> Component.translatable("screen.jalandao.npc.quest.finished");
            };
            boolean active = status == NpcQuests.Status.AVAILABLE || status == NpcQuests.Status.READY;
            y = button(y, label, NpcKind.Cap.QUEST, active, false);
        }
        if (kind.can(NpcKind.Cap.DUEL)) y = button(y, Component.translatable("screen.jalandao.npc.duel"), NpcKind.Cap.DUEL, true, true);
        if (kind.can(NpcKind.Cap.TEACH)) {
            int price = kind == NpcKind.LELUHUR ? 0 : kind == NpcKind.PERTAPA ? 16 : 8;
            y = button(y, Component.translatable("screen.jalandao.npc.teach", price), NpcKind.Cap.TEACH, true, true);
        }
        if (kind.can(NpcKind.Cap.HEAL)) y = button(y, Component.translatable("screen.jalandao.npc.heal"), NpcKind.Cap.HEAL, true, true);
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.npc.bye"), b -> onClose())
                .bounds((width - 220) / 2, y, 220, 18).build());
    }

    private int button(int y, Component label, NpcKind.Cap action, boolean active, boolean close) {
        Button button = Button.builder(label, b -> {
            Net.npcAction(packet.entityId(), action);
            if (close) onClose();
        }).bounds((width - 220) / 2, y, 220, 18).build();
        button.active = active;
        addRenderableWidget(button);
        return y + 22;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFFFFD866);
        g.drawCenteredString(font, Cultivation.realmName(kind.realm, kind.stage), width / 2, y + 20, 0xFF8FE8D8);
        int line = text(g, Component.translatable(kind.nameKey() + ".line" + (packet.line() + 1)), x, y + 36, 0xFFE4E4EC);
        if (kind.can(NpcKind.Cap.QUEST) && status() != NpcQuests.Status.FINISHED && status() != NpcQuests.Status.NONE) {
            String key = "quest.jalandao." + kind.id + (kind == NpcKind.KETUA_SEKTE ? "." + packet.step() : "");
            text(g, Component.translatable(key), x, line + 4, 0xFFC9C070);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int text(GuiGraphics g, Component value, int x, int y, int color) {
        for (var part : font.split(value, W - 20)) {
            g.drawString(font, part, x + 10, y, color);
            y += 10;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
