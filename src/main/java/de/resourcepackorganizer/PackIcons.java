package de.resourcepackorganizer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Loads each pack's pack.png once and draws it. */
public final class PackIcons {
    private static final Identifier UNKNOWN = Identifier.withDefaultNamespace("textures/misc/unknown_pack.png");
    private static final Map<String, Identifier> CACHE = new HashMap<>();
    private static int counter;

    public static void draw(GuiGraphics g, String packId, int x, int y, int size) {
        Identifier icon = CACHE.computeIfAbsent(packId, PackIcons::load);
        g.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, size, size, size, size);
    }

    private static Identifier load(String packId) {
        Minecraft mc = Minecraft.getInstance();
        Pack pack = mc.getResourcePackRepository().getPack(packId);
        if (pack == null) return UNKNOWN;
        try (PackResources resources = pack.open()) {
            IoSupplier<InputStream> file = resources.getRootResource("pack.png");
            if (file == null) return UNKNOWN;
            try (InputStream in = file.get()) {
                Identifier id = Identifier.fromNamespaceAndPath("resourcepackorganizer", "icon/" + counter++);
                NativeImage image = NativeImage.read(in);
                mc.getTextureManager().register(id, new DynamicTexture(id::toString, image));
                return id;
            }
        } catch (Exception e) {
            return UNKNOWN;
        }
    }
}
