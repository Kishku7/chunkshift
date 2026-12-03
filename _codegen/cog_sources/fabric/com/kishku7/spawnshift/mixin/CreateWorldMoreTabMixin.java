package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.client.SpawnShiftScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Spawn Shift" button under the three vanilla buttons of the More tab. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$MoreTab")
public abstract class CreateWorldMoreTabMixin extends GridLayoutTab {
    private CreateWorldMoreTabMixin(final Component title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spawnshift$button(final CallbackInfo ci) {
        this.layout.addChild(Button.builder(Component.literal("Spawn Shift..."), button -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gui.setScreen(new SpawnShiftScreen(minecraft.gui.screen()));
        }).width(210).build(), 3, 0);
    }
}
