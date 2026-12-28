package de.resourcepackorganizer;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/** Folder keybinds. Code: 0 = unbound, above 0 = keyboard key, below 0 = mouse button -(button + 1). */
public final class Keys {
    private static final Set<Integer> down = new HashSet<>();

    public static int mouse(int button) {
        return -(button + 1);
    }

    /** Keys that remove a binding instead of being bound. */
    public static boolean clears(int key) {
        return key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_BACKSPACE
                || key == InputConstants.KEY_DELETE;
    }

    public static String name(int code) {
        if (code == 0) return "None";
        InputConstants.Key key = code > 0
                ? InputConstants.Type.KEYSYM.getOrCreate(code)
                : InputConstants.Type.MOUSE.getOrCreate(-code - 1);
        return key.getDisplayName().getString();
    }

    private static boolean isDown(Minecraft mc, int code) {
        if (code > 0) return InputConstants.isKeyDown(mc.getWindow(), code);
        return GLFW.glfwGetMouseButton(mc.getWindow().handle(), -code - 1) == GLFW.GLFW_PRESS;
    }

    /** Equips a folder when its key is newly pressed while no screen is open. */
    public static void tick(Minecraft mc) {
        for (Folders.Folder folder : Folders.all()) {
            if (folder.key == 0 || folder.sortOnly) continue;
            if (!isDown(mc, folder.key)) {
                down.remove(folder.key);
            } else if (down.add(folder.key) && mc.screen == null) {
                Folders.equip(folder);
                return;
            }
        }
    }
}
