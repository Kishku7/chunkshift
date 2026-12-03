package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Trees, ores and other features are seeded by chunk position; give each chunk its original seed. */
@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @WrapOperation(method = "applyBiomeDecoration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setDecorationSeed(JII)J"))
    private long spawnshift$decorationSeed(final WorldgenRandom random, final long seed, final int blockX, final int blockZ,
            final Operation<Long> original, @Local(argsOnly = true) final WorldGenLevel level) {
        SpawnShift shift = ((Shiftable) (Object) level.getLevel().getChunkSource().randomState()).spawnshift$getShift();
        if (shift == null) {
            return original.call(random, seed, blockX, blockZ);
        }
        return original.call(random, seed, blockX + shift.offsetX(), blockZ + shift.offsetZ());
    }
}
