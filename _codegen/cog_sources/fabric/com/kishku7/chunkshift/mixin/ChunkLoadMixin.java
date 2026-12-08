package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftScope;
import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;

/** Saved structure starts of some types are rebuilt from the chunk position when a chunk is loaded. */
@Mixin(SerializableChunkData.class)
public class ChunkLoadMixin {
    @WrapMethod(method = "read")
    private ProtoChunk chunkshift$loadScope(final ServerLevel level, final PoiManager poiManager,
            final RegionStorageInfo regionInfo, final ChunkPos pos, final Operation<ProtoChunk> original) {
        ChunkShift previous = ShiftScope.enter(Shiftable.of(level.getChunkSource().randomState()));
        try {
            return original.call(level, poiManager, regionInfo, pos);
        } finally {
            ShiftScope.restore(previous);
        }
    }
}
