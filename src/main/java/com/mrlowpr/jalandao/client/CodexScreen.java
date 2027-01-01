package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.cultivation.Cultivation;
import com.mrlowpr.jalandao.cultivation.Realm;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

/** Kitab Ranah: ke-14 ranah, satu per halaman. */
public class CodexScreen extends Screen {
    private static final int W = 320;
    private static final int H = 200;
    private static final List<Realm> REALMS = Arrays.stream(Realm.values()).filter(r -> r != Realm.MORTAL).toList();
    private int page;

    public CodexScreen() {
        super(Component.translatable("screen.jalandao.codex"));
        page = Math.max(0, REALMS.indexOf(ClientHooks.data.realm));
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2 + H - 24;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> page = Math.floorMod(page - 1, REALMS.size()))
                .bounds(x + 8, y, 40, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> page = Math.floorMod(page + 1, REALMS.size()))
                .bounds(x + W - 48, y, 40, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> minecraft.setScreen(new CultivationScreen()))
                .bounds(x + W / 2 - 40, y, 80, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        Realm realm = REALMS.get(page);
        int number = realm.ordinal() <= Realm.RADIANT.ordinal() ? realm.ordinal() : realm.ordinal() <= Realm.HEAVEN_EARTH.ordinal()
                ? realm.ordinal() - Realm.RADIANT.ordinal() : realm.ordinal() - Realm.HEAVEN_EARTH.ordinal();
        g.drawCenteredString(font, Component.translatable(realm.tier.key()), width / 2, y + 8, 0xFF8FE8D8);
        int line = y + 20;
        line = paragraph(g, Component.translatable(realm.tier.key() + ".desc"), x + 10, line, 0xFF9090A0) + 6;
        g.drawCenteredString(font, Component.literal(number + ". ").append(Component.translatable(realm.key())),
                width / 2, line, ClientHooks.data.realm == realm ? 0xFF7CFF8A : 0xFFFFD866);
        line = paragraph(g, Component.translatable(realm.key() + ".desc"), x + 10, line + 14, 0xFFE4E4EC) + 6;
        paragraph(g, Component.translatable(realm.key() + ".power"), x + 10, line, 0xFF8FE8D8);
        if (ClientHooks.data.realm == realm) {
            g.drawCenteredString(font, Cultivation.realmName(realm, ClientHooks.data.stage), width / 2, y + H - 36, 0xFF7CFF8A);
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
