package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Strongholds reseed from the chunk on every attempt; keep that in step with other structures. */
@Mixin(StrongholdStructure.class)
public class StrongholdStructureMixin {
    @WrapOperation(method = "generatePieces", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setLargeFeatureSeed(JII)V"))
    private static void spawnshift$seed(final WorldgenRandom random, final long seed, final int chunkX, final int chunkZ,
            final Operation<Void> original, @Local(argsOnly = true) final Structure.GenerationContext context) {
        SpawnShift shift = Shiftable.of(context.randomState());
        if (shift == null) {
            original.call(random, seed, chunkX, chunkZ);
        } else {
            original.call(random, seed, chunkX + shift.offsetChunkX(), chunkZ + shift.offsetChunkZ());
        }
    }
}
