package com.mrlowpr.jalandao.client;

import com.mrlowpr.jalandao.alchemy.Alchemy;
import com.mrlowpr.jalandao.alchemy.AlchemySession;
import com.mrlowpr.jalandao.alchemy.PillRecipe;
import com.mrlowpr.jalandao.network.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.lwjgl.glfw.GLFW;

/** Minigame tungku: pilih resep, masukkan bahan berurutan, lalu tahan tombol untuk menjaga api. */
public class AlchemyScreen extends Screen {
    private static final int W = 240;
    private static final int H = 180;
    /** Lama urutan bahan diperlihatkan sebelum harus diingat. */
    private static final int SHOW_TICKS = 100;

    private CompoundTag state;
    private int shown;
    private boolean fanning;

    public AlchemyScreen(CompoundTag state) {
        super(Component.translatable("screen.jalandao.alchemy.title"));
        this.state = state;
    }

    public void update(CompoundTag fresh) {
        int before = phase();
        state = fresh;
        if (phase() != before) {
            if (phase() == 1) shown = 0;
            rebuildWidgets();
        }
    }

    /** 0 pilih resep, 1 susun bahan, 2 jaga api, 3 hasil. */
    private int phase() {
        if (state.contains("outcome")) return 3;
        if (!state.contains("recipe")) return 0;
        return state.getBoolean("firing") ? 2 : 1;
    }

    private PillRecipe recipe() {
        return PillRecipe.values()[Math.floorMod(state.getInt("recipe"), PillRecipe.values().length)];
    }

    private static Component name(PillRecipe.Ingredient ingredient) {
        return Component.translatable(Alchemy.item(ingredient).getDescriptionId());
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        if (phase() == 0 || phase() == 3) {
            for (PillRecipe recipe : PillRecipe.values()) {
                MutableComponent label = Component.translatable("screen.jalandao.alchemy.recipe." + recipe.ordinal());
                for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
                    label.append(" ").append(String.valueOf(recipe.count(ingredient)));
                }
                addRenderableWidget(Button.builder(label, b -> Net.alchemyAction(Alchemy.START, recipe.ordinal()))
                        .bounds(x + 20, y + 64 + recipe.ordinal() * 22, W - 40, 18).build());
            }
        } else if (phase() == 1) {
            for (PillRecipe.Ingredient ingredient : PillRecipe.Ingredient.values()) {
                addRenderableWidget(Button.builder(name(ingredient),
                                b -> Net.alchemyAction(Alchemy.ADD, ingredient.ordinal()))
                        .bounds(x + 40, y + 90 + ingredient.ordinal() * 22, W - 80, 18).build());
            }
        }
    }

    @Override
    public void tick() {
        shown++;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF0101018);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFFFFD866);
        switch (phase()) {
            case 0 -> g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.pick"), width / 2, y + 40, 0xFFC0C0C8);
            case 1 -> renderOrder(g, y);
            case 2 -> renderFire(g, x, y);
            default -> g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.outcome."
                    + state.getString("outcome").toLowerCase(java.util.Locale.ROOT)), width / 2, y + 36, 0xFF7CFF8A);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderOrder(GuiGraphics g, int y) {
        int step = state.getInt("step");
        if (shown < SHOW_TICKS) {
            g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.remember"), width / 2, y + 22, 0xFFC0C0C8);
            for (int i = 0; i < recipe().order.size(); i++) {
                g.drawCenteredString(font, Component.literal((i + 1) + ". ").append(name(recipe().order.get(i))),
                        width / 2, y + 34 + i * 10, i < step ? 0xFF7CFF8A : 0xFFE4E4EC);
            }
        } else {
            g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.step", step + 1, recipe().order.size()),
                    width / 2, y + 36, 0xFFE4E4EC);
        }
        g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.mistakes", state.getInt("mistakes"),
                AlchemySession.MAX_MISTAKES), width / 2, y + H - 14, 0xFFFF8080);
    }

    private void renderFire(GuiGraphics g, int x, int y) {
        g.drawCenteredString(font, Component.translatable("screen.jalandao.alchemy.fire"), width / 2, y + 30, 0xFFC0C0C8);
        int left = x + 20;
        int wide = W - 40;
        g.fill(left, y + 70, left + wide, y + 90, 0xFF303040);
        float zone = state.getFloat("zone");
        g.fill(left + (int) (wide * (zone - AlchemySession.HALF_ZONE) / 100), y + 70,
                left + (int) (wide * (zone + AlchemySession.HALF_ZONE) / 100), y + 90, 0xFF2E7D4F);
        int heat = left + (int) (wide * Math.min(100, state.getFloat("heat")) / 100);
        g.fill(heat - 1, y + 64, heat + 2, y + 96, 0xFFFF9A3C);
        g.drawCenteredString(font, String.valueOf((state.getInt("remaining") + 19) / 20), width / 2, y + 110, 0xFFFFFFFF);
    }

    private void fan(boolean held) {
        if (phase() != 2 || held == fanning) return;
        fanning = held;
        Net.alchemyAction(Alchemy.FAN, held ? 1 : 0);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        fan(true);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        fan(false);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE && phase() == 2) {
            fan(true);
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_SPACE) fan(false);
        return super.keyReleased(key, scan, modifiers);
    }

    @Override
    public void removed() {
        Net.alchemyAction(Alchemy.CLOSE, 0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
