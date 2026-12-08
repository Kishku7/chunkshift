package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftScope;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A monument's rooms are not saved; they are rebuilt from the same seed it was generated with. */
@Mixin(OceanMonumentStructure.class)
public class OceanMonumentMixin {
    @WrapOperation(method = "regeneratePiecesAfterLoad", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setLargeFeatureSeed(JII)V"))
    private static void chunkshift$seed(final WorldgenRandom random, final long seed, final int chunkX, final int chunkZ,
            final Operation<Void> original) {
        ChunkShift shift = ShiftScope.current();
        if (shift == null) {
            original.call(random, seed, chunkX, chunkZ);
        } else {
            original.call(random, seed, chunkX + shift.offsetChunkX(), chunkZ + shift.offsetChunkZ());
        }
    }
}
