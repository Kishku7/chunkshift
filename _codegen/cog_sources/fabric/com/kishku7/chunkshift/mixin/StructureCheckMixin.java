package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The quick presence check behind /locate and explorer maps. */
@Mixin(StructureCheck.class)
public class StructureCheckMixin {
    @Shadow
    @Final
    private RandomState randomState;

    @WrapOperation(method = "checkStart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/placement/StructurePlacement;applyAdditionalChunkRestrictions(IIJ)Z"))
    private boolean chunkshift$frequency(final StructurePlacement placement, final int chunkX, final int chunkZ,
            final long seed, final Operation<Boolean> original) {
        ChunkShift shift = Shiftable.of(this.randomState);
        if (shift == null) {
            return original.call(placement, chunkX, chunkZ, seed);
        }
        return original.call(placement, chunkX + shift.offsetChunkX(), chunkZ + shift.offsetChunkZ(), seed);
    }
}
