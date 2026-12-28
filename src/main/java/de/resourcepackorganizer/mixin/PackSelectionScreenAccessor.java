package de.resourcepackorganizer.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PackSelectionScreen.class)
public interface PackSelectionScreenAccessor {
    @Accessor("model")
    PackSelectionModel rpo$model();

    @Accessor("search")
    EditBox rpo$search();

    @Invoker("populateLists")
    void rpo$populateLists(PackSelectionModel.EntryBase focused);
}
