package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Asks "does a structure start here?" with the original chunk position. Strongholds are left alone: their
 * rings are drawn around 0,0, and the original ones would be millions of blocks away.
 */
@Mixin(AbstractSpreadingStructurePlacement.class)
public class StructurePlacementMixin {
    @WrapOperation(method = "isStructureChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/placement/AbstractSpreadingStructurePlacement;isPlacementChunk("
            + "Lnet/minecraft/world/level/chunk/ChunkGeneratorStructureState;II)Z"))
    private boolean spawnshift$placementChunk(final AbstractSpreadingStructurePlacement placement,
            final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ, final Operation<Boolean> original) {
        SpawnShift shift = Shiftable.of(state.randomState());
        if (shift == null || (Object) placement instanceof ConcentricRingsStructurePlacement) {
            return original.call(placement, state, sourceX, sourceZ);
        }
        return original.call(placement, state, sourceX + shift.offsetChunkX(), sourceZ + shift.offsetChunkZ());
    }

    @WrapOperation(method = "isStructureChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/placement/AbstractSpreadingStructurePlacement;applyAdditionalChunkRestrictions(IIJ)Z"))
    private boolean spawnshift$frequency(final AbstractSpreadingStructurePlacement placement, final int sourceX,
            final int sourceZ, final long seed, final Operation<Boolean> original,
            @Local(argsOnly = true) final ChunkGeneratorStructureState state) {
        SpawnShift shift = Shiftable.of(state.randomState());
        if (shift == null) {
            return original.call(placement, sourceX, sourceZ, seed);
        }
        return original.call(placement, sourceX + shift.offsetChunkX(), sourceZ + shift.offsetChunkZ(), seed);
    }
}
