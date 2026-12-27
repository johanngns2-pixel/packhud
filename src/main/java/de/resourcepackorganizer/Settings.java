package de.resourcepackorganizer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Options, saved in config/resourcepackorganizer-settings.json. */
public final class Settings {
    public boolean titleButton = true;
    public boolean pauseButton = true;
    public boolean foldersInPackMenu = true;
    public boolean packIcons = true;
    public boolean closeAfterEquip = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("resourcepackorganizer-settings.json");
    private static Settings instance;

    public static Settings get() {
        if (instance == null) {
            try {
                if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Settings.class);
            } catch (IOException | RuntimeException e) {
                System.err.println("[ResourcePackOrganizer] Could not read settings: " + e);
            }
            if (instance == null) instance = new Settings();
        }
        return instance;
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[ResourcePackOrganizer] Saving settings failed: " + e);
        }
    }
}
