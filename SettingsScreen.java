package com.example.aichat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class SettingsScreen extends Screen {
    private final Config config;
    private EditBox url, key, model;
    private String error = "";

    public SettingsScreen(Config config) {
        super(Component.literal("Настройки ИИ"));
        this.config = config;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        addRenderableWidget(CycleButton.<String>builder(Component::literal)
                .withValues(Config.NAMES)
                .withInitialValue(config.selected)
                .create(x, 35, 300, 20, Component.literal("Сервис"), (button, value) -> {
                    store();
                    config.selected = value;
                    fill();
                }));
        url = field(x, 75, "Адрес API");
        key = field(x, 115, "Ключ API");
        key.setFormatter((text, start) -> FormattedCharSequence.forward("*".repeat(text.length()), Style.EMPTY));
        model = field(x, 155, "Модель");
        fill();
        addRenderableWidget(Button.builder(Component.literal("Сохранить"), b -> {
            store();
            try {
                config.save();
                onClose();
            } catch (Exception e) {
                error = "Не удалось сохранить: " + e.getMessage();
            }
        }).bounds(x, 190, 300, 20).build());
    }

    private EditBox field(int x, int y, String name) {
        EditBox box = new EditBox(font, x, y, 300, 20, Component.literal(name));
        box.setMaxLength(512);
        return addRenderableWidget(box);
    }

    private void fill() {
        Config.Provider p = config.current();
        url.setValue(p.apiUrl);
        key.setValue(p.apiKey);
        model.setValue(p.model);
    }

    private void store() {
        Config.Provider p = config.current();
        p.apiUrl = url.getValue().trim();
        p.apiKey = key.getValue().trim();
        p.model = model.getValue().trim();
    }

    // При изменении размера окна не теряем введённое
    @Override
    public void resize(net.minecraft.client.Minecraft minecraft, int w, int h) {
        store();
        super.resize(minecraft, w, h);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = width / 2 - 150;
        g.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
        g.drawString(font, "Адрес API", x, 64, 0xAAAAAA);
        g.drawString(font, "Ключ API", x, 104, 0xAAAAAA);
        g.drawString(font, "Модель", x, 144, 0xAAAAAA);
        g.drawCenteredString(font, error, width / 2, 215, 0xFF5555);
    }
}
