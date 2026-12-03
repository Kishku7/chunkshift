package com.kishku7.spawnshift;

import org.jspecify.annotations.Nullable;

/** Added to RandomState: the shift its samplers apply. */
public interface Shiftable {
    void spawnshift$setShift(SpawnShift shift);

    @Nullable
    SpawnShift spawnshift$getShift();
}
