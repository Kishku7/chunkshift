package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftStore;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void spawnshift$fresh(final CallbackInfo ci) {
        ShiftStore.reset();
    }

    @Inject(method = "onCreate", at = @At("HEAD"))
    private void spawnshift$commit(final CallbackInfo ci) {
        ShiftStore.commitDraft();
    }
}
