package de.resourcepackorganizer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Own GUI: folders on the left, packs of the selected folder on the right. */
public class ResourcePackOrganizerScreen extends Screen {
    private static final int ROW = 22;

    private final Screen parent;
    private Folders.Folder current;
    /** What is waiting for a key press: a folder's keybind, or the open key. */
    private Folders.Folder bindingFolder;
    private final Map<Button, Folders.Folder> keyButtons = new HashMap<>();
    private final Map<Button, String> packButtons = new HashMap<>();
    private EditBox nameBox;
    private EditBox searchBox;
    private String query = "";
    private boolean reloadPacks = true;
    private int folderPage;
    private int packPage;
    private int left, leftW, right, rightW;

    public ResourcePackOrganizerScreen(Screen parent) {
        super(Component.literal("ResourcePackOrganizer"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<Folders.Folder> folders = Folders.all();
        keyButtons.clear();
        packButtons.clear();
        if (!folders.contains(current)) current = folders.isEmpty() ? null : folders.get(0);

        int total = Math.min(440, width - 16);
        left = (width - total) / 2;
        leftW = total * 38 / 100;
        right = left + leftW + 8;
        rightW = total - leftW - 8;

        int top = 22;
        int rows = Math.max(1, (height - top - 84) / ROW);
        int navY = top + rows * ROW;

        // Left column: folders
        int folderPages = pages(folders.size(), rows);
        folderPage = Math.min(folderPage, folderPages - 1);
        for (int i = folderPage * rows; i < Math.min(folders.size(), (folderPage + 1) * rows); i++) {
            Folders.Folder f = folders.get(i);
            String label = f.name + " (" + f.packs.size() + ")";
            if (f == current) label = "§e> " + label;
            addRenderableWidget(Button.builder(Component.literal(fit(label, leftW - 60)), b -> {
                current = f;
                packPage = 0;
                rebuildWidgets();
            }).bounds(left + 4, top + (i - folderPage * rows) * ROW, leftW - 52, 20).build());

            String keyLabel = bindingFolder == f ? "> ? <" : Keys.name(f.key);
            Button keyButton = Button.builder(Component.literal(fit(keyLabel, 36)), b -> {
                bindingFolder = f;
                rebuildWidgets();
            }).bounds(left + leftW - 46, top + (i - folderPage * rows) * ROW, 42, 20).build();
            if (!f.sortOnly) {
                keyButtons.put(keyButton, f);
                addRenderableWidget(keyButton);
            }
        }
        if (folderPages > 1) {
            small("<", left + 4, navY, 20, () -> folderPage = Math.max(0, folderPage - 1));
            small(">", left + leftW - 24, navY, 20, () -> folderPage = Math.min(folderPages - 1, folderPage + 1));
        }

        // Right column: packs
        if (current != null) {
            PackRepository repo = minecraft.getResourcePackRepository();
            if (reloadPacks) { // not on every typed letter
                repo.reload();
                reloadPacks = false;
            }

            // Packs in the folder first (by priority), then all others
            List<String> ids = new ArrayList<>(current.packs);
            for (Pack p : repo.getAvailablePacks()) {
                if (p.getId().startsWith("file/") && !ids.contains(p.getId())) ids.add(p.getId());
            }

            // Opens the normal Minecraft resourcepacks folder; reopen or "Refresh" shows new packs
            addRenderableWidget(Button.builder(Component.literal("Open folder"),
                    b -> Util.getPlatform().openPath(minecraft.getResourcePackDirectory()))
                    .bounds(right + 28, navY, (rightW - 56) / 2 - 2, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Refresh"), b -> {
                        reloadPacks = true;
                        rebuildWidgets();
                    })
                    .bounds(right + 28 + (rightW - 56) / 2 + 2, navY, (rightW - 56) / 2 - 2, 20).build());

            if (!query.isEmpty()) {
                String needle = query.toLowerCase(Locale.ROOT);
                ids.removeIf(id -> !id.substring("file/".length()).toLowerCase(Locale.ROOT).contains(needle));
            }

            int packTop = top + 24;
            int packRows = Math.max(1, (height - packTop - 84) / ROW);
            if (searchBox == null) {
                searchBox = new EditBox(font, 0, 0, 100, 20, Component.literal("Search"));
                searchBox.setHint(Component.literal("Search packs..."));
                searchBox.setResponder(text -> {
                    query = text;
                    packPage = 0;
                    rebuildWidgets();
                    setFocused(searchBox);
                });
            }
            searchBox.setX(right + 4);
            searchBox.setY(top);
            searchBox.setWidth(rightW - 8);
            addRenderableWidget(searchBox);

            int packPages = pages(ids.size(), packRows);
            packPage = Math.min(packPage, packPages - 1);
            int y = packTop;
            for (String id : ids.subList(packPage * packRows, Math.min(ids.size(), (packPage + 1) * packRows))) {
                int pos = current.packs.indexOf(id);
                String name = id.substring("file/".length());
                if (!repo.getAvailableIds().contains(id)) name += " (missing)";
                boolean icons = Settings.get().packIcons;
                String label = (pos >= 0 ? "§a✔ " : "") + name;
                Folders.Folder folder = current;
                Button packButton = Button.builder(Component.literal(fit(label, rightW - (icons ? 100 : 62))), b -> {
                    if (!folder.packs.remove(id)) folder.packs.add(id);
                    changed();
                }).bounds(right + 4, y, rightW - 52, 20).build();
                if (icons) packButtons.put(packButton, id);
                addRenderableWidget(packButton);
                if (pos >= 0) {
                    Button up = Button.builder(Component.literal("▲"), b -> {
                        Collections.swap(folder.packs, pos, pos - 1);
                        changed();
                    }).bounds(right + rightW - 46, y, 20, 20).build();
                    Button down = Button.builder(Component.literal("▼"), b -> {
                        Collections.swap(folder.packs, pos, pos + 1);
                        changed();
                    }).bounds(right + rightW - 24, y, 20, 20).build();
                    up.active = pos > 0;
                    down.active = pos < folder.packs.size() - 1;
                    addRenderableWidget(up);
                    addRenderableWidget(down);
                }
                y += ROW;
            }
            if (packPages > 1) {
                small("<", right + 4, navY, 20, () -> packPage = Math.max(0, packPage - 1));
                small(">", right + rightW - 24, navY, 20, () -> packPage = Math.min(packPages - 1, packPage + 1));
            }
        }

        // Bottom: new folder, delete, equip
        int y1 = height - 52;
        nameBox = new EditBox(font, left + 4, y1, leftW - 34, 20, Component.literal("Folder name"));
        nameBox.setHint(Component.literal("e.g. Cart"));
        addRenderableWidget(nameBox);
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            String name = nameBox.getValue().trim();
            // Without a typed name the folder gets a number, so the button always does something
            for (int n = folders.size() + 1; name.isEmpty(); n++) {
                String candidate = "Folder " + n;
                if (folders.stream().noneMatch(f -> f.name.equals(candidate))) name = candidate;
            }
            current = new Folders.Folder(name);
            folders.add(current);
            folderPage = Integer.MAX_VALUE; // jump to the page with the new folder
            packPage = 0;
            changed();
        }).bounds(left + leftW - 26, y1, 22, 20).build());

        Button equip = Button.builder(Component.literal("§aEquip"), b -> equip(current))
                .bounds(right + 4, y1, rightW - 148, 20).build();
        Button delete = Button.builder(Component.literal("§cDelete"), b -> confirmDelete())
                .bounds(right + rightW - 68, y1, 64, 20).build();
        equip.active = current != null && !current.sortOnly;
        Button type = Button.builder(Component.literal(current != null && current.sortOnly ? "Sort only" : "Equip set"), b -> {
            current.sortOnly = !current.sortOnly;
            changed();
        }).bounds(right + rightW - 140, y1, 68, 20).build();
        type.active = current != null;
        addRenderableWidget(type);
        delete.active = current != null;
        addRenderableWidget(equip);
        addRenderableWidget(delete);

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 122, height - 26, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Settings"),
                b -> minecraft.setScreen(new SettingsScreen(this)))
                .bounds(width / 2 + 2, height - 26, 120, 20).build());
    }

    private static int pages(int size, int rows) {
        return Math.max(1, (size + rows - 1) / rows);
    }

    private String fit(String text, int max) {
        return font.width(text) <= max ? text : font.plainSubstrByWidth(text, max - 8) + "...";
    }

    private void small(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private void changed() {
        Folders.save();
        rebuildWidgets();
    }

    private void confirmDelete() {
        Folders.Folder folder = current;
        minecraft.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                Folders.all().remove(folder);
                Folders.save();
            }
            minecraft.setScreen(this);
        }, Component.literal("Delete folder?"), Component.literal(folder.name)));
    }

    private void equip(Folders.Folder folder) {
        if (Settings.get().closeAfterEquip) minecraft.setScreen(null);
        Folders.equip(folder);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (bindingFolder != null) {
            bind(Keys.clears(event.key()) ? 0 : event.key());
            return true;
        }
        if (!nameBox.isFocused() && (searchBox == null || !searchBox.isFocused())) {
            for (Folders.Folder folder : Folders.all()) {
                if (!folder.sortOnly && folder.key > 0 && folder.key == event.key()) {
                    equip(folder);
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (bindingFolder != null) {
            if (event.button() >= 2) { // middle and side buttons can be bound
                bind(Keys.mouse(event.button()));
            } else { // left or right click cancels
                bindingFolder = null;
                rebuildWidgets();
            }
            return true;
        }
        if (event.button() == 1) { // right click on a key button removes the key
            for (Map.Entry<Button, Folders.Folder> entry : keyButtons.entrySet()) {
                if (entry.getKey().isMouseOver(event.x(), event.y())) {
                    entry.getValue().key = 0;
                    changed();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void bind(int code) {
        // One key can only belong to one folder
        if (code != 0) {
            for (Folders.Folder other : Folders.all()) {
                if (other.key == code) other.key = 0;
            }
        }
        bindingFolder.key = code;
        bindingFolder = null;
        changed();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(left, 4, left + leftW, height - 30, 0xB0101018);
        g.fill(right, 4, right + rightW, height - 30, 0xB0101018);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        packButtons.forEach((button, id) -> PackIcons.draw(g, id, button.getX() + 2, button.getY() + 2, 16));
        g.drawCenteredString(font, bindingFolder == null ? "Folders" : "Esc = no key",
                left + leftW / 2, 10, 0xFFAAAAAA);
        g.drawCenteredString(font, current == null ? "Create a folder first" : fit("Packs in " + current.name, rightW - 8),
                right + rightW / 2, 10, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
