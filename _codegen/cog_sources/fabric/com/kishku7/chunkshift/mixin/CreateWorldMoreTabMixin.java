package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.client.ChunkShiftScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Chunk Shift" button under the three vanilla buttons of the More tab. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$MoreTab")
public abstract class CreateWorldMoreTabMixin extends GridLayoutTab {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void chunkshift$button(final CallbackInfo ci) {
        this.layout.addChild(Button.builder(Component.literal("Chunk Shift..."), button -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gui.setScreen(new ChunkShiftScreen(minecraft.gui.screen()));
        }).width(210).build(), 3, 0);
    }
}
