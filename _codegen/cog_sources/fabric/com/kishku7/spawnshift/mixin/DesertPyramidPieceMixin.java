package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftScope;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The collapsed roof of a desert pyramid is seeded by its position. */
@Mixin(DesertPyramidPiece.class)
public class DesertPyramidPieceMixin {
    @ModifyArg(method = "placeCollapsedRoof", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/RandomSource;"))
    private BlockPos spawnshift$originalPos(final BlockPos pos) {
        return ShiftScope.original(pos);
    }
}
