package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.CultivationData;
import com.mrlowpr.jalandao.cultivation.Technique;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class CultivationHud {
    private CultivationHud() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.options.renderDebug || mc.player.isSpectator()) return;
        CultivationData data = ClientHooks.data;
        if (data.root.mask() == 0) return;

        Technique technique = data.selectedTechnique();
        Component realm = Cultivation.realmName(data.realm, data.stage);
        Component chance = data.atPeak() ? null : Component.translatable(
                data.meditating ? "hud.jalandao.chance_rising" : "hud.jalandao.chance", percent(data));

        // kotak melebar mengikuti teks terpanjang (nama ranah bisa panjang)
        int textWidth = Math.max(122, mc.font.width(realm));
        if (chance != null) textWidth = Math.max(textWidth, mc.font.width(chance));
        g.fill(4, 4, 12 + textWidth, technique == null ? 55 : 66, 0x90000000);
        g.drawString(mc.font, realm, 8, 8, 0xFFFFD866);
        boolean ready = data.progress >= data.needed() && !data.atPeak();
        bar(g, mc, 8, 20, data.progress / data.needed(), ready ? 0xFFE6B422 : 0xFF9B59D0,
                ready ? Component.translatable("hud.jalandao.ready") : Component.literal((int) data.progress + " / " + data.needed()));
        bar(g, mc, 8, 31, data.qi / data.maxQi(), 0xFF2E9BD6, Component.literal("Qi " + (int) data.qi + " / " + data.maxQi()));
        if (chance != null) g.drawString(mc.font, chance, 8, 44, data.meditating ? 0xFF7CFF8A : 0xFFD8D8E0);
        if (technique != null) g.drawString(mc.font, Component.translatable(technique.key()), 8, 55, 0xFF8FE8D8);

        if (data.tribulationLeft > 0) {
            g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.tribulation", data.tribulationLeft), width / 2, 40, 0xFFD58CFF);
        } else if (data.meditating) {
            g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.meditating", percent(data)), width / 2, height - 70, 0xFF8FE8D8);
            if (data.boost > 1) {
                g.drawCenteredString(mc.font, Component.translatable("hud.jalandao.boost", (int) data.boost), width / 2, height - 82, 0xFFFFD866);
            }
        }
    }

    private static int percent(CultivationData data) {
        return (int) Math.floor(data.successChance() * 100 + 1e-6);
    }

    private static void bar(GuiGraphics g, Minecraft mc, int x, int y, double fraction, int color, Component label) {
        g.fill(x, y, x + 122, y + 9, 0xFF202028);
        g.fill(x, y, x + (int) (122 * Math.max(0, Math.min(1, fraction))), y + 9, color);
        g.pose().pushPose();
        g.pose().translate(x + 61, y + 1.5, 0);
        g.pose().scale(0.75f, 0.75f, 1f);
        g.drawCenteredString(mc.font, label, 0, 0, 0xFFFFFFFF);
        g.pose().popPose();
    }
}
