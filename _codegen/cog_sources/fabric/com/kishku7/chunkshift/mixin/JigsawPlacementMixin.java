package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The game halves a start piece's bounds rounding towards zero, so the column it measures the ground at
 * depends on the sign of the coordinate. Round with the original coordinate's sign.
 */
@Mixin(JigsawPlacement.class)
public class JigsawPlacementMixin {
    @Unique
    private static final String ADD_PIECES = "addPieces(Lnet/minecraft/world/level/levelgen/structure/Structure$GenerationContext;Lnet/minecraft/core/Holder;Ljava/util/Optional;ILnet/minecraft/core/BlockPos;ZLjava/util/Optional;Lnet/minecraft/world/level/levelgen/structure/structures/JigsawStructure$MaxDistance;Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/pools/DimensionPadding;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)Ljava/util/Optional;";

    @ModifyVariable(method = ADD_PIECES, at = @At("STORE"), ordinal = 1)
    private static int chunkshift$centerX(final int center, @Local(argsOnly = true) final Structure.GenerationContext context,
            @Local final BoundingBox box) {
        ChunkShift shift = Shiftable.of(context.randomState());
        return shift == null ? center : (box.maxX() + box.minX() + 2 * shift.offsetX()) / 2 - shift.offsetX();
    }

    @ModifyVariable(method = ADD_PIECES, at = @At("STORE"), ordinal = 2)
    private static int chunkshift$centerZ(final int center, @Local(argsOnly = true) final Structure.GenerationContext context,
            @Local final BoundingBox box) {
        ChunkShift shift = Shiftable.of(context.randomState());
        return shift == null ? center : (box.maxZ() + box.minZ() + 2 * shift.offsetZ()) / 2 - shift.offsetZ();
    }
}
