package de.packordner;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Speichert die Ordner in config/packordner.json und ruestet sie aus. */
public final class Folders {
    public static final class Folder {
        public String name;
        /** Oberstes Pack = hoechste Prioritaet, wie im Vanilla-Menue. */
        public List<String> packs = new ArrayList<>();
        public Folder(String name) { this.name = name; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("packordner.json");
    private static List<Folder> folders;

    public static List<Folder> all() {
        if (folders == null) {
            try {
                if (Files.exists(FILE)) {
                    folders = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Folder>>() {}.getType());
                }
            } catch (IOException | RuntimeException e) {
                // Kaputte Datei sichern statt ueberschreiben
                try { Files.move(FILE, FILE.resolveSibling("packordner.json.broken")); } catch (IOException ignored) {}
            }
            if (folders == null) folders = new ArrayList<>();
        }
        return folders;
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(all()));
        } catch (IOException e) {
            System.err.println("[Pack Ordner] Speichern fehlgeschlagen: " + e);
        }
    }

    /** Ersetzt alle eigenen Packs durch die aus dem Ordner. Vanilla-, Mod- und Server-Packs bleiben. */
    public static int equip(Folder folder) {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();

        List<String> selected = new ArrayList<>();
        for (String id : repo.getSelectedIds()) {
            if (!id.startsWith("file/")) selected.add(id);
        }
        int missing = 0;
        // Minecraft: spaeter in der Liste = hoehere Prioritaet, deshalb rueckwaerts
        for (int i = folder.packs.size() - 1; i >= 0; i--) {
            String id = folder.packs.get(i);
            if (repo.getAvailableIds().contains(id)) selected.add(id);
            else missing++;
        }
        repo.setSelected(selected);
        mc.options.updateResourcePacks(repo); // speichert und laedt neu, falls sich etwas geaendert hat
        return missing;
    }
}
