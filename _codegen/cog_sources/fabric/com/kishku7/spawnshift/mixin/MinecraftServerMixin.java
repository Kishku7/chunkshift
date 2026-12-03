package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts world spawn on the chosen spot. */
@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @Inject(method = "setInitialSpawn", at = @At("TAIL"))
    private static void spawnshift$spawn(final ServerLevel level, final ServerLevelData levelData, final boolean spawnBonusChest,
            final boolean isDebug, final LevelLoadListener listener, final CallbackInfo ci) {
        SpawnShift shift = ((Shiftable) (Object) level.getChunkSource().randomState()).spawnshift$getShift();
        if (shift == null || isDebug) {
            return;
        }
        int x = shift.spawnX();
        int z = shift.spawnZ();
        Integer y = shift.y();
        if (y == null) {
            level.getChunk(x >> 4, z >> 4);
            y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        }
        levelData.setSpawn(LevelData.RespawnData.of(level.dimension(), new BlockPos(x, y, z), 0.0F, 0.0F));
    }
}
