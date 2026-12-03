package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftScope;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.CappedProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Limited replacements such as suspicious gravel are seeded by structure position. */
@Mixin(CappedProcessor.class)
public class CappedProcessorMixin {
    @ModifyArg(method = "finalizeProcessing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/RandomSource;"))
    private BlockPos spawnshift$originalPos(final BlockPos pos) {
        return ShiftScope.original(pos);
    }
}
