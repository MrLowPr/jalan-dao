package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.network.Net;
import com.mrlowpr.jalandao.npc.NpcKind;
import com.mrlowpr.jalandao.npc.NpcQuests;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Percakapan dengan NPC: potret besar, nama, ranah, ucapan, misi, dan tombol layanan. */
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
        return NpcQuests.Status.values()[packet.status()];
    }

    @Override
    protected void init() {
        int y = top() + BUTTONS_Y;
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
        if (kind.can(NpcKind.Cap.QUEST)) {
            // papan quest acak yang sama, dibuka lewat NPC ini
            addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.npc.board"),
                            b -> Net.boardAction(com.mrlowpr.jalandao.quest.QuestBoard.OPEN_NPC, packet.entityId()))
                    .bounds(left() + CONTENT_X, y, CONTENT_W, 18).build());
            y += 22;
        }
        // tawaran duel membuka layarnya sendiri, jadi dialog tidak perlu ditutup dulu
        if (kind.can(NpcKind.Cap.DUEL)) y = button(y, Component.translatable("screen.jalandao.npc.duel"), NpcKind.Cap.DUEL, true, false);
        if (kind.can(NpcKind.Cap.TEACH)) {
            int price = kind == NpcKind.LELUHUR ? 0 : kind == NpcKind.PERTAPA ? 16 : 8;
            y = button(y, Component.translatable("screen.jalandao.npc.teach", price), NpcKind.Cap.TEACH, true, true);
        }
        if (kind.can(NpcKind.Cap.HEAL)) y = button(y, Component.translatable("screen.jalandao.npc.heal"), NpcKind.Cap.HEAL, true, true);
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.npc.bye"), b -> onClose())
                .bounds(left() + CONTENT_X, y, CONTENT_W, 18).build());
    }

    private int button(int y, Component label, NpcKind.Cap action, boolean active, boolean close) {
        Button button = Button.builder(label, b -> {
            Net.npcAction(packet.entityId(), action);
            if (close) onClose();
        }).bounds(left() + CONTENT_X, y, CONTENT_W, 18).build();
        button.active = active;
        addRenderableWidget(button);
        return y + 22;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        frame(g, mouseX, mouseY);
        int y = top() + 10;
        y = text(g, title, y, 0xFFFFD866);
        // ranah yang terlalu tinggi tidak terbaca oleh pemain
        Component realm = ClientHooks.data.realm.canSense(kind.realm) ? Cultivation.realmName(kind.realm, kind.stage)
                : Component.translatable("screen.jalandao.realm_unknown");
        y = text(g, realm, y + 2, 0xFF8FE8D8);
        y = text(g, Component.translatable(kind.nameKey() + ".line" + (packet.line() + 1)), y + 6, 0xFFE4E4EC);
        if (kind.can(NpcKind.Cap.QUEST) && status() != NpcQuests.Status.FINISHED && status() != NpcQuests.Status.NONE) {
            String key = "quest.jalandao." + kind.id + (kind == NpcKind.KETUA_SEKTE ? "." + packet.step() : "");
            text(g, Component.translatable(key), y + 4, 0xFFC9C070);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}
