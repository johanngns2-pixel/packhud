package de.resourcepackorganizer;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private boolean binding;
    private int row;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        row = 32;
        String key = binding ? "> ? <  (Esc = none)"
                : ResourcePackOrganizerClient.openKey.isUnbound() ? "None"
                : ResourcePackOrganizerClient.openKey.getTranslatedKeyMessage().getString();
        add("Open key: " + key, () -> binding = true);

        Settings s = Settings.get();
        toggle("Button in title menu", () -> s.titleButton, () -> s.titleButton = !s.titleButton);
        toggle("Button in pause menu", () -> s.pauseButton, () -> s.pauseButton = !s.pauseButton);
        toggle("Folders in resource pack menu", () -> s.foldersInPackMenu,
                () -> s.foldersInPackMenu = !s.foldersInPackMenu);
        toggle("Pack pictures", () -> s.packIcons, () -> s.packIcons = !s.packIcons);
        toggle("Close menu after equip", () -> s.closeAfterEquip, () -> s.closeAfterEquip = !s.closeAfterEquip);

        add("Done", this::onClose);
    }

    private void toggle(String name, BooleanSupplier value, Runnable flip) {
        add(name + ": " + (value.getAsBoolean() ? "§aON" : "§cOFF"), () -> {
            flip.run();
            Settings.save();
        });
    }

    private void add(String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(width / 2 - 110, row, 220, 20).build());
        row += 24;
    }

    private void bind(InputConstants.Key key) {
        ResourcePackOrganizerClient.openKey.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
        binding = false;
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding) {
            bind(Keys.clears(event.key()) ? InputConstants.UNKNOWN
                    : InputConstants.Type.KEYSYM.getOrCreate(event.key()));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (binding) {
            if (event.button() >= 2) {
                bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            } else {
                binding = false;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
