package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftScope;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import java.util.List;
import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Features, structure choice and /locate are seeded by chunk position; give each chunk its original one. */
@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    /** Structure starts are built on a background thread, so the scope is set there. */
    @WrapMethod(method = "createStructuresForSets")
    private ChunkAccess spawnshift$structureScope(final List<Holder<StructureSet>> sets, final HolderGetter.Provider registryAccess,
            final ChunkGeneratorStructureState state, final StructureManager structureManager, final ChunkAccess centerChunk,
            final StructureTemplateManager templates, final ResourceKey<Level> level, final Operation<ChunkAccess> original) {
        SpawnShift previous = ShiftScope.enter(Shiftable.of(state.randomState()));
        try {
            return original.call(sets, registryAccess, state, structureManager, centerChunk, templates, level);
        } finally {
            ShiftScope.restore(previous);
        }
    }

    @WrapMethod(method = "applyBiomeDecoration")
    private void spawnshift$decorationScope(final WorldGenLevel level, final ChunkAccess chunk,
            final StructureManager structureManager, final Operation<Void> original) {
        SpawnShift previous = ShiftScope.enter(Shiftable.of(level.getLevel().getChunkSource().randomState()));
        try {
            original.call(level, chunk, structureManager);
        } finally {
            ShiftScope.restore(previous);
        }
    }

    @WrapOperation(method = "applyBiomeDecoration", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setDecorationSeed(JII)J"))
    private long spawnshift$decorationSeed(final WorldgenRandom random, final long seed, final int blockX, final int blockZ,
            final Operation<Long> original) {
        SpawnShift shift = ShiftScope.current();
        if (shift == null) {
            return original.call(random, seed, blockX, blockZ);
        }
        return original.call(random, seed, blockX + shift.offsetX(), blockZ + shift.offsetZ());
    }

    @WrapOperation(method = "getNearestGeneratedStructure(Ljava/util/Set;Lnet/minecraft/world/level/LevelReader;"
            + "Lnet/minecraft/world/level/StructureManager;IIIZJLnet/minecraft/world/level/levelgen/structure/placement/RandomSpreadStructurePlacement;)"
            + "Lcom/mojang/datafixers/util/Pair;", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/placement/RandomSpreadStructurePlacement;getPotentialStructureChunk(JII)"
            + "Lnet/minecraft/world/level/ChunkPos;"))
    private static ChunkPos spawnshift$locate(final RandomSpreadStructurePlacement placement, final long seed,
            final int sourceX, final int sourceZ, final Operation<ChunkPos> original,
            @Local(argsOnly = true) final LevelReader level) {
        @Nullable SpawnShift shift = level instanceof ServerLevel server
                ? Shiftable.of(server.getChunkSource().randomState()) : null;
        if (shift == null) {
            return original.call(placement, seed, sourceX, sourceZ);
        }
        ChunkPos found = original.call(placement, seed, sourceX + shift.offsetChunkX(), sourceZ + shift.offsetChunkZ());
        return new ChunkPos(found.x() - shift.offsetChunkX(), found.z() - shift.offsetChunkZ());
    }
}
