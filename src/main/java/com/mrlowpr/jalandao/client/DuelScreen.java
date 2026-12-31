package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.combat.duel.DuelTerms;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Aturan, hadiah, dan hukuman duel. Persetujuan dikirim ke server; server yang memutuskan. */
public class DuelScreen extends PortraitScreen {
    private final Net.DuelOfferPacket packet;

    public DuelScreen(Net.DuelOfferPacket packet) {
        super(Component.translatable(NpcKind.byOrdinal(packet.kind()).nameKey()), packet.entityId());
        this.packet = packet;
    }

    @Override
    protected void init() {
        int x = left() + CONTENT_X;
        int y = top() + 212;
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.duel.accept"), b -> {
            Net.duelAccept(packet.entityId());
            onClose();
        }).bounds(x, y, 110, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.duel.decline"), b -> onClose())
                .bounds(x + 120, y, 110, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        frame(g, mouseX, mouseY);
        DuelTerms t = packet.terms();
        int y = top() + 8;
        y = text(g, Component.translatable("screen.jalandao.duel.title").append(": ").append(title), y, 0xFFFFD866);
        y = text(g, Component.translatable("screen.jalandao.duel.rules"), y + 4, 0xFF8FE8D8);
        y = text(g, Component.translatable("screen.jalandao.duel.rule.time", t.seconds()), y, 0xFFE4E4EC);
        y = text(g, Component.translatable("screen.jalandao.duel.rule.yield", t.yieldPercent()), y, 0xFFE4E4EC);
        y = text(g, Component.translatable("screen.jalandao.duel.rule.ban"), y, 0xFFE4E4EC);
        y = text(g, Component.translatable("screen.jalandao.duel.rule.ring"), y, 0xFFE4E4EC);
        y = text(g, Component.translatable("screen.jalandao.duel.reward"), y + 4, 0xFF8FE87A);
        y = text(g, t.rewardAvailable()
                ? Component.translatable("screen.jalandao.duel.reward.value", t.rewardProgress(), t.rewardStones())
                : Component.translatable("screen.jalandao.duel.reward.none"), y, 0xFFE4E4EC);
        y = text(g, Component.translatable("screen.jalandao.duel.penalty"), y + 4, 0xFFFF8070);
        text(g, Component.translatable("screen.jalandao.duel.penalty.value", t.penaltyProgress(), t.penaltyStones(),
                t.cooldownSeconds() / 60), y, 0xFFE4E4EC);
        super.render(g, mouseX, mouseY, partialTick);
    }
}
