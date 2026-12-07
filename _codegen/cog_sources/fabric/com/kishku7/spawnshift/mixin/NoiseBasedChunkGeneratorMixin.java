package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.util.context.ContextMap;
import com.kishku7.spawnshift.ShiftScope;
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
    /** The terrain fields are built by a static helper that no longer sees the RandomState: hand it over. */
    @WrapOperation(method = "buildTerrain*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/NoiseBasedChunkGenerator;chunkSamplerFields(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/densityfunction/DensityVolume;)Lnet/minecraft/util/context/ContextMap;"))
    private ContextMap spawnshift$fields(final ChunkAccess chunk, final Blender blender, final StructureManager structures,
            final DensityVolume volume, final Operation<ContextMap> original, @Local(argsOnly = true) final RandomState randomState) {
        SpawnShift previous = ShiftScope.enter(Shiftable.of(randomState));
        try {
            return original.call(chunk, blender, structures, volume);
        } finally {
            ShiftScope.restore(previous);
        }
    }

    @WrapOperation(method = "chunkSamplerFields", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/Beardifier;forStructuresInChunk(Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/ChunkPos;)Lnet/minecraft/world/level/levelgen/Beardifier;"))
    private static Beardifier spawnshift$beard(final StructureManager structures, final ChunkPos pos, final Operation<Beardifier> original) {
        Beardifier beardifier = original.call(structures, pos);
        SpawnShift shift = ShiftScope.current();
        if (shift == null || beardifier == Beardifier.EMPTY) {
            return beardifier;
        }
        return new UnshiftedBeardifier(beardifier, shift.offsetX(), shift.offsetZ());
    }

    /** Carvers (ravines, tunnel caves) are seeded by the chunk they start in. */
    @WrapOperation(method = "generateCarvingMask", at = @At(value = "INVOKE",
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
