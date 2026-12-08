package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Pool aliases (which spawners a trial chamber gets) are picked from the start position. */
@Mixin(JigsawStructure.class)
public class JigsawStructureMixin {
    @ModifyArg(method = "findGenerationPoint", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;create("
            + "Ljava/util/List;Lnet/minecraft/core/BlockPos;J)"
            + "Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;"))
    private BlockPos chunkshift$aliasPos(final BlockPos pos, @Local(argsOnly = true) final Structure.GenerationContext context) {
        ChunkShift shift = Shiftable.of(context.randomState());
        return shift == null ? pos : pos.offset(shift.offsetX(), 0, shift.offsetZ());
    }
}
