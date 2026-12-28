package de.resourcepackorganizer;

import de.resourcepackorganizer.mixin.PackSelectionModelAccessor;
import de.resourcepackorganizer.mixin.PackSelectionScreenAccessor;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.server.packs.repository.Pack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Equips a folder from inside the vanilla resource pack menu. */
public final class PackMenu {
    /** Names of the sort folders currently opened in the pack menu. */
    public static final Set<String> OPEN = new HashSet<>();

    public static void toggle(PackSelectionScreen screen, Folders.Folder folder) {
        if (!OPEN.remove(folder.name)) OPEN.add(folder.name);
        ((PackSelectionScreenAccessor) screen).rpo$populateLists(null);
    }

    public static void equip(PackSelectionScreen screen, Folders.Folder folder) {
        PackSelectionModelAccessor model = (PackSelectionModelAccessor) ((PackSelectionScreenAccessor) screen).rpo$model();
        List<Pack> selected = model.rpo$selected();
        List<Pack> unselected = model.rpo$unselected();

        // Move all custom packs out, then put the folder's packs on top (top = highest priority)
        for (Pack pack : new ArrayList<>(selected)) {
            if (pack.getId().startsWith("file/")) {
                selected.remove(pack);
                unselected.add(pack);
            }
        }
        int position = 0;
        for (String id : folder.packs) {
            for (Pack pack : new ArrayList<>(unselected)) {
                if (pack.getId().equals(id)) {
                    unselected.remove(pack);
                    selected.add(position++, pack);
                }
            }
        }
        screen.onClose(); // vanilla applies the selection, reloads and goes back
    }
}
