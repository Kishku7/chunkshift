package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftScope;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Suspicious sand in desert pyramids is seeded by structure position. */
@Mixin(DesertPyramidStructure.class)
public class DesertPyramidStructureMixin {
    @ModifyArg(method = "afterPlace", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;at(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/util/RandomSource;"))
    private BlockPos spawnshift$originalPos(final BlockPos pos) {
        return ShiftScope.original(pos);
    }

    @ModifyArg(method = "lambda$placeSuspiciousSand$0", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/BrushableBlockEntity;setLootTable("
            + "Lnet/minecraft/resources/ResourceKey;J)V"))
    private static long spawnshift$lootSeed(final long seed) {
        return ShiftScope.original(BlockPos.of(seed)).asLong();
    }
}
