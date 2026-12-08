package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftScope;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Block replacement rules (mossy and cracked variants) are seeded by block position. */
@Mixin(RuleProcessor.class)
public class RuleProcessorMixin {
    @ModifyArg(method = "processBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Mth;getSeed(Lnet/minecraft/core/Vec3i;)J"))
    private Vec3i chunkshift$originalPos(final Vec3i pos) {
        return ShiftScope.original(pos);
    }
}
