package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftScope;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The dried ghast beside a nether fossil is seeded by the fossil's position. */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.NetherFossilPieces$NetherFossilPiece")
public class NetherFossilPieceMixin {
    @ModifyArg(method = "placeDriedGhast", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/RandomSource;"))
    private BlockPos chunkshift$originalPos(final BlockPos pos) {
        return ShiftScope.original(pos);
    }
}
