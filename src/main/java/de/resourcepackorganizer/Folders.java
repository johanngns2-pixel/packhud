package de.resourcepackorganizer;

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

/** Stores the folders in config/resourcepackorganizer.json and equips them. */
public final class Folders {
    public static final class Folder {
        public String name;
        /** Keybind for equipping this folder, see Keys. */
        public int key;
        /** true = only groups packs, cannot be equipped. */
        public boolean sortOnly;
        /** Top pack = highest priority, like in the vanilla menu. */
        public List<String> packs = new ArrayList<>();
        public Folder(String name) { this.name = name; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("resourcepackorganizer.json");
    private static List<Folder> folders;

    public static List<Folder> all() {
        if (folders == null) {
            // Take over folders saved by the old mod name
            Path old = FILE.resolveSibling("packordner.json");
            try {
                if (!Files.exists(FILE) && Files.exists(old)) Files.copy(old, FILE);
                if (Files.exists(FILE)) {
                    folders = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Folder>>() {}.getType());
                }
            } catch (IOException | RuntimeException e) {
                // Back up a broken file instead of overwriting it
                try { Files.move(FILE, FILE.resolveSibling("resourcepackorganizer.json.broken")); } catch (IOException ignored) {}
            }
            if (folders == null) folders = new ArrayList<>();
        }
        return folders;
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(all()));
        } catch (IOException e) {
            System.err.println("[ResourcePackOrganizer] Saving failed: " + e);
        }
    }

    /** Replaces all custom packs with the folder's packs. Vanilla, mod and server packs stay. */
    public static int equip(Folder folder) {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();

        List<String> selected = new ArrayList<>();
        for (String id : repo.getSelectedIds()) {
            if (!id.startsWith("file/")) selected.add(id);
        }
        int missing = 0;
        // Minecraft: later in the list = higher priority, so iterate backwards
        for (int i = folder.packs.size() - 1; i >= 0; i--) {
            String id = folder.packs.get(i);
            if (repo.getAvailableIds().contains(id)) selected.add(id);
            else missing++;
        }
        repo.setSelected(selected);
        mc.options.updateResourcePacks(repo); // saves and reloads if something changed
        return missing;
    }
}
