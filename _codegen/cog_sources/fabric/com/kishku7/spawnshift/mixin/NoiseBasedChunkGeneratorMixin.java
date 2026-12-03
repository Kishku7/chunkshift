package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.kishku7.spawnshift.UnshiftedBeardifier;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin {
    @WrapOperation(method = "createNoiseChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/Beardifier;forStructuresInChunk(Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/ChunkPos;)Lnet/minecraft/world/level/levelgen/Beardifier;"))
    private Beardifier spawnshift$beard(final StructureManager structures, final ChunkPos pos, final Operation<Beardifier> original,
            @Local(argsOnly = true) final RandomState randomState) {
        Beardifier beardifier = original.call(structures, pos);
        SpawnShift shift = ((Shiftable) (Object) randomState).spawnshift$getShift();
        if (shift == null || beardifier == Beardifier.EMPTY) {
            return beardifier;
        }
        return new UnshiftedBeardifier(beardifier, shift.offsetX(), shift.offsetZ());
    }

    /** Carvers (ravines, tunnel caves) are seeded by the chunk they start in. */
    @WrapOperation(method = "generateCarvers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setLargeFeatureSeed(JII)V"))
    private void spawnshift$carverSeed(final WorldgenRandom random, final long seed, final int chunkX, final int chunkZ,
            final Operation<Void> original, @Local(argsOnly = true) final RandomState randomState) {
        SpawnShift shift = ((Shiftable) (Object) randomState).spawnshift$getShift();
        if (shift == null) {
            original.call(random, seed, chunkX, chunkZ);
        } else {
            original.call(random, seed, chunkX + (shift.offsetX() >> 4), chunkZ + (shift.offsetZ() >> 4));
        }
    }
}
