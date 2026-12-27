package de.resourcepackorganizer.mixin;

import de.resourcepackorganizer.FolderEntry;
import de.resourcepackorganizer.Folders;
import de.resourcepackorganizer.Settings;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TransferableSelectionList.class)
public abstract class TransferableSelectionListMixin extends ObjectSelectionList<TransferableSelectionList.Entry> {
    @Shadow @Final private Component title;
    @Shadow @Final PackSelectionScreen screen;

    private TransferableSelectionListMixin() {
        super(null, 0, 0, 0, 0);
    }

    // Right after the "Available" header and before the packs
    @Inject(method = "updateList", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;forEach(Ljava/util/function/Consumer;)V"))
    private void rpo$addFolders(CallbackInfo ci) {
        if (!Settings.get().foldersInPackMenu
                || !title.getString().equals(Component.translatable("pack.available.title").getString())) {
            return;
        }
        for (Folders.Folder folder : Folders.all()) {
            addEntry(new FolderEntry((TransferableSelectionList) (Object) this, screen, folder));
        }
    }
}
