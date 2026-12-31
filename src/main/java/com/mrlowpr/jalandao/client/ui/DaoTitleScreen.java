package com.mrlowpr.jalandao.client.ui;

import com.mrlowpr.jalandao.JalanDao;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.fml.ModList;

/** Menu utama Dao Harmony, pengganti TitleScreen bawaan. */
public class DaoTitleScreen extends Screen {
    private static final ResourceLocation BACKGROUND = JalanDao.id("textures/gui/menu_bg.png");

    public DaoTitleScreen() {
        super(Component.literal("Dao Harmony"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 4 + 48;
        button("menu.jalandao.singleplayer", x, y, 200, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        button("menu.jalandao.multiplayer", x, y + 24, 200, () -> minecraft.setScreen(
                minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this)));
        button("menu.jalandao.mods", x, y + 48, 200, () -> minecraft.setScreen(new ModListScreen(this)));
        button("menu.jalandao.options", x, y + 72, 98, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        button("menu.jalandao.quit", x + 102, y + 72, 98, () -> minecraft.stop());
        button("menu.jalandao.language", x, y + 96, 98, () -> minecraft.setScreen(
                new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager())));
        button("menu.jalandao.accessibility", x + 102, y + 96, 98, () -> minecraft.setScreen(
                new AccessibilityOptionsScreen(this, minecraft.options)));
    }

    private void button(String key, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.translatable(key), b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.blit(BACKGROUND, 0, 0, width, height, 0, 0, 640, 360, 640, 360);
        g.pose().pushPose();
        g.pose().translate(width / 2f, height / 4f - 24, 0);
        g.pose().scale(4, 4, 1);
        g.drawCenteredString(font, "DAO HARMONY", 0, 0, 0xFFF4D67A);
        g.pose().popPose();
        g.drawCenteredString(font, Component.translatable("menu.jalandao.subtitle"), width / 2, height / 4 + 22, 0xFFCFEFE8);
        String version = ModList.get().getModContainerById(JalanDao.MODID)
                .map(mod -> mod.getModInfo().getVersion().toString()).orElse("?");
        g.drawString(font, "Dao Harmony " + version + " · Minecraft " + SharedConstants.getCurrentVersion().getName()
                + " · Forge", 4, height - 12, 0xFFDDDDDD);
        String legal = "Copyright Mojang AB. Do not distribute!";
        g.drawString(font, legal, width - font.width(legal) - 4, height - 12, 0xFFDDDDDD);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
