package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Which structure of a set gets tried first. */
@Mixin(StructureSet.class)
public class StructureSetMixin {
    @WrapOperation(method = "tryGenerateStartInChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setLargeFeatureSeed(JII)V"))
    private void chunkshift$selectionSeed(final WorldgenRandom random, final long seed, final int chunkX, final int chunkZ,
            final Operation<Void> original, @Local(argsOnly = true) final ChunkGeneratorStructureState state) {
        ChunkShift shift = Shiftable.of(state.randomState());
        if (shift == null) {
            original.call(random, seed, chunkX, chunkZ);
        } else {
            original.call(random, seed, chunkX + shift.offsetChunkX(), chunkZ + shift.offsetChunkZ());
        }
    }
}
