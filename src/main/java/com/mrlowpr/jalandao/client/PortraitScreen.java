package com.mrlowpr.jalandao.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Layar dengan potret NPC besar di kiri dan isi di kanan. */
abstract class PortraitScreen extends Screen {
    protected static final int W = 420;
    protected static final int H = 240;
    protected static final int PORTRAIT = 164;
    protected static final int CONTENT_X = 180;
    protected static final int CONTENT_W = 230;
    private final int entityId;

    PortraitScreen(Component title, int entityId) {
        super(title);
        this.entityId = entityId;
    }

    protected int left() {
        return (width - W) / 2;
    }

    protected int top() {
        return (height - H) / 2;
    }

    /** Bingkai dan potret. Entitas hidup dari dunia yang digambar, tidak ada entitas baru dibuat. */
    protected void frame(GuiGraphics g, int mouseX, int mouseY) {
        renderBackground(g);
        int x = left();
        int y = top();
        g.fill(x, y, x + W, y + H, 0xF00C1418);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.fillGradient(x + 6, y + 6, x + 6 + PORTRAIT, y + H - 6, 0xFF17343A, 0xFF0A161C);
        g.renderOutline(x + 5, y + 5, PORTRAIT + 2, H - 10, 0xFF8C7020);
        Entity entity = minecraft == null || minecraft.level == null ? null : minecraft.level.getEntity(entityId);
        if (entity instanceof LivingEntity living) {
            int cx = x + 6 + PORTRAIT / 2;
            int feet = y + 282;
            g.enableScissor(x + 6, y + 6, x + 6 + PORTRAIT, y + H - 6);
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx, feet, 125,
                    (cx - mouseX) * 0.3f, (y + 70 - mouseY) * 0.3f, living);
            g.disableScissor();
        }
    }

    /** Teks terbungkus di kolom kanan; mengembalikan y berikutnya. */
    protected int text(GuiGraphics g, Component value, int y, int color) {
        for (FormattedCharSequence line : font.split(value, CONTENT_W)) {
            g.drawString(font, line, left() + CONTENT_X, y, color);
            y += 10;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
