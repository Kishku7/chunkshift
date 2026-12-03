package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftScope;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Block rot and palette choice are seeded by block position. */
@Mixin(StructurePlaceSettings.class)
public class StructurePlaceSettingsMixin {
    @ModifyArg(method = "getRandom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;getSeed(Lnet/minecraft/core/Vec3i;)J"))
    private Vec3i spawnshift$originalPos(final Vec3i pos) {
        return ShiftScope.original(pos);
    }
}
