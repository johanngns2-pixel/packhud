package de.resourcepackorganizer;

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

public class ResourcePackOrganizerClient implements ClientModInitializer {
    static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("resourcepackorganizer", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.resourcepackorganizer.open", InputConstants.Type.KEYSYM, InputConstants.KEY_O, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Keys.tick(client);
            while (openKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new ResourcePackOrganizerScreen(null));
            }
        });

        // Own button in the top left of the title and pause menu
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen && Settings.get().titleButton
                    || screen instanceof PauseScreen && Settings.get().pauseButton) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("ResourcePackOrganizer"),
                                b -> client.setScreen(new ResourcePackOrganizerScreen(screen)))
                        .bounds(4, 4, 140, 20).build());
            }
        });
    }
}
