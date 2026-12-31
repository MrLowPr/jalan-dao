package com.mrlowpr.jalandao.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Panduan berhalaman; isinya dikirim server dari datapack. */
public class GuideScreen extends Screen {
    private static final int W = 320;
    private static final int H = 220;

    private record Page(String title, List<String> lines) {}

    private final List<Page> pages = new ArrayList<>();
    private int index;
    private Button previous;
    private Button next;

    public GuideScreen(String json) {
        super(Component.translatable("screen.jalandao.guide.title"));
        String language = Minecraft.getInstance().getLanguageManager().getSelected();
        for (JsonElement element : JsonParser.parseString(json).getAsJsonArray()) {
            JsonObject page = element.getAsJsonObject();
            JsonElement title = pick(page.getAsJsonObject("judul"), language);
            JsonElement body = pick(page.getAsJsonObject("isi"), language);
            List<String> lines = new ArrayList<>();
            if (body instanceof JsonArray array) array.forEach(line -> lines.add(line.getAsString()));
            pages.add(new Page(title == null ? "" : title.getAsString(), lines));
        }
    }

    private static JsonElement pick(JsonObject object, String language) {
        if (object == null) return null;
        if (object.has(language)) return object.get(language);
        return object.has("id_id") ? object.get("id_id") : object.get("en_us");
    }

    @Override
    protected void init() {
        int x = (width - W) / 2;
        int y = (height - H) / 2 + H - 26;
        previous = addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide.prev"), b -> turn(-1))
                .bounds(x + 10, y, 90, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide.done"), b -> onClose())
                .bounds(x + 115, y, 90, 18).build());
        next = addRenderableWidget(Button.builder(Component.translatable("screen.jalandao.guide.next"), b -> turn(1))
                .bounds(x + 220, y, 90, 18).build());
        turn(0);
    }

    private void turn(int step) {
        index = Math.max(0, Math.min(pages.size() - 1, index + step));
        previous.active = index > 0;
        next.active = index < pages.size() - 1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - W) / 2;
        int y = (height - H) / 2;
        g.fill(x, y, x + W, y + H, 0xF00C1418);
        g.renderOutline(x, y, W, H, 0xFFC9A227);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFFFFD866);
        if (!pages.isEmpty()) {
            Page page = pages.get(index);
            g.drawCenteredString(font, page.title() + "  (" + (index + 1) + "/" + pages.size() + ")", width / 2, y + 24, 0xFF8FE8D8);
            int line = y + 42;
            for (String paragraph : page.lines()) {
                for (FormattedCharSequence part : font.split(Component.literal(paragraph), W - 24)) {
                    g.drawString(font, part, x + 12, line, 0xFFE4E4EC);
                    line += 10;
                }
                line += 6;
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
