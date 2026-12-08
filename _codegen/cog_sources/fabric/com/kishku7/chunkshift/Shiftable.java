package com.kishku7.chunkshift;

import net.minecraft.world.level.levelgen.RandomState;
import org.jspecify.annotations.Nullable;

/** Added to RandomState: the shift its samplers apply. */
public interface Shiftable {
    void chunkshift$setShift(ChunkShift shift);

    @Nullable
    ChunkShift chunkshift$getShift();

    static @Nullable ChunkShift of(final RandomState randomState) {
        return ((Shiftable) (Object) randomState).chunkshift$getShift();
    }
}
