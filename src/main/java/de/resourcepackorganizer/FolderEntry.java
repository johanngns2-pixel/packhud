package de.resourcepackorganizer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** A folder shown at the top of "Available" in the vanilla resource pack menu. */
public class FolderEntry extends TransferableSelectionList.Entry {
    private final PackSelectionScreen screen;
    private final Folders.Folder folder;

    public FolderEntry(TransferableSelectionList list, PackSelectionScreen screen, Folders.Folder folder) {
        list.super();
        this.screen = screen;
        this.folder = folder;
    }

    @Override
    public void renderContent(GuiGraphics g, int mouseX, int mouseY, boolean hovered, float delta) {
        int x = getContentX();
        int y = getContentY();
        g.fill(x, y, getContentRight(), y + 32, hovered ? 0x80408040 : 0x60204020);
        if (folder.packs.isEmpty()) {
            g.fill(x, y, x + 32, y + 32, 0xFF404040);
        } else {
            PackIcons.draw(g, folder.packs.get(0), x, y, 32);
        }
        var font = Minecraft.getInstance().font;
        g.drawString(font, font.plainSubstrByWidth(folder.name, getContentWidth() - 40), x + 36, y + 2, 0xFF55FF55);
        g.drawString(font, (folder.sortOnly ? "Sort folder, " : "Folder, ") + folder.packs.size() + " packs", x + 36, y + 13, 0xFFAAAAAA);
        String hint = !folder.sortOnly ? "Click to equip" : PackMenu.OPEN.contains(folder.name) ? "Click to close" : "Click to open";
        g.drawString(font, hint, x + 36, y + 23, 0xFF808080);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (folder.sortOnly) {
            PackMenu.toggle(screen, folder);
            return true;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ConfirmScreen(yes -> {
            if (yes) PackMenu.equip(screen, folder);
            else mc.setScreen(screen);
        }, Component.literal("Equip folder \"" + folder.name + "\"?"),
                Component.literal("This replaces your current packs with the " + folder.packs.size() + " packs in this folder."),
                Component.literal("Equip"), Component.literal("Cancel")));
        return true;
    }

    @Override
    public Component getNarration() {
        return Component.literal("Folder " + folder.name);
    }

    @Override
    public String getPackId() {
        return "resourcepackorganizer:folder/" + folder.name;
    }
}
