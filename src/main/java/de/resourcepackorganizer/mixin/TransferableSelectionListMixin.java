package de.resourcepackorganizer.mixin;

import de.resourcepackorganizer.FolderEntry;
import de.resourcepackorganizer.Folders;
import de.resourcepackorganizer.Settings;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import java.util.stream.Stream;
import java.util.Set;
import java.util.List;
import java.util.HashSet;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.components.EditBox;
import de.resourcepackorganizer.PackMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TransferableSelectionList.class)
public abstract class TransferableSelectionListMixin extends ObjectSelectionList<TransferableSelectionList.Entry> {
    @Shadow @Final private Component title;
    @Shadow @Final PackSelectionScreen screen;

    /** All available packs, including those hidden inside sort folders. */
    @Unique private List<PackSelectionModel.Entry> rpo$all = List.of();

    private TransferableSelectionListMixin() {
        super(null, 0, 0, 0, 0);
    }

    @Unique
    private boolean rpo$showFolders() {
        return Settings.get().foldersInPackMenu
                && title.getString().equals(Component.translatable("pack.available.title").getString());
    }

    // Packs in a sort folder are hidden from the main list, except while searching
    @ModifyVariable(method = "updateList", at = @At("HEAD"), argsOnly = true)
    private Stream<PackSelectionModel.Entry> rpo$hideSorted(Stream<PackSelectionModel.Entry> packs) {
        if (!rpo$showFolders()) return packs;
        rpo$all = packs.toList();
        EditBox search = ((PackSelectionScreenAccessor) screen).rpo$search();
        if (search != null && !search.getValue().isEmpty()) return rpo$all.stream();
        Set<String> sorted = new HashSet<>();
        for (Folders.Folder folder : Folders.all()) {
            if (folder.sortOnly) sorted.addAll(folder.packs);
        }
        return rpo$all.stream().filter(pack -> !sorted.contains(pack.getId()));
    }

    // Right after the "Available" header and before the packs
    @Inject(method = "updateList", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;forEach(Ljava/util/function/Consumer;)V"))
    private void rpo$addFolders(CallbackInfo ci) {
        if (!rpo$showFolders()) return;
        TransferableSelectionList list = (TransferableSelectionList) (Object) this;
        for (Folders.Folder folder : Folders.all()) {
            addEntry(new FolderEntry(list, screen, folder));
            if (!folder.sortOnly || !PackMenu.OPEN.contains(folder.name)) continue;
            for (String id : folder.packs) {
                for (PackSelectionModel.Entry pack : rpo$all) {
                    if (pack.getId().equals(id)) addEntry(list.new PackEntry(minecraft, list, pack));
                }
            }
        }
    }
}
