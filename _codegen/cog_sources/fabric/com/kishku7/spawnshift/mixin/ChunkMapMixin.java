package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftStore;
import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Arms the RandomState of a shifted dimension before anything samples it. */
@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;createState(Lnet/minecraft/core/HolderLookup;Lnet/minecraft/world/level/levelgen/RandomState;J)Lnet/minecraft/world/level/chunk/ChunkGeneratorStructureState;"))
    private ChunkGeneratorStructureState spawnshift$arm(final ChunkGenerator generator, final HolderLookup<StructureSet> sets,
            final RandomState randomState, final long seed, final Operation<ChunkGeneratorStructureState> original,
            @Local(argsOnly = true) final ServerLevel level, @Local(argsOnly = true) final LevelStorageSource.LevelStorageAccess storage) {
        boolean overworld = level.dimension() == Level.OVERWORLD;
        if (overworld || level.dimension() == Level.NETHER) {
            SpawnShift shift = ShiftStore.forWorld(storage.getLevelDirectory().path(),
                    !level.getServer().getWorldData().overworldData().isInitialized(), level.getServer().isDedicatedServer());
            if (shift != null && !overworld) {
                shift = shift.forNether();
            }
            if (shift != null) {
                ShiftStore.report(overworld ? "Overworld" : "Nether", shift);
                ((Shiftable) (Object) randomState).spawnshift$setShift(shift);
            }
        }
        return original.call(generator, sets, randomState, seed);
    }
}
