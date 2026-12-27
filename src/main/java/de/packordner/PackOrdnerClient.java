package de.packordner;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class PackOrdnerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("packordner", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.packordner.open", InputConstants.Type.KEYSYM, InputConstants.KEY_O, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new PackHudScreen(null));
            }
        });

        // Eigener Button oben links im Hauptmenue und im Pausenmenue
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("Pack Ordner"),
                                b -> client.setScreen(new PackHudScreen(screen)))
                        .bounds(4, 4, 80, 20).build());
            }
        });
    }
}
