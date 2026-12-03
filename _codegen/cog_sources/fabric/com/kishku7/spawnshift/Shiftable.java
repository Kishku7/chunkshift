package com.kishku7.spawnshift;

import net.minecraft.world.level.levelgen.RandomState;
import org.jspecify.annotations.Nullable;

/** Added to RandomState: the shift its samplers apply. */
public interface Shiftable {
    void spawnshift$setShift(SpawnShift shift);

    @Nullable
    SpawnShift spawnshift$getShift();

    static @Nullable SpawnShift of(final RandomState randomState) {
        return ((Shiftable) (Object) randomState).spawnshift$getShift();
    }
}
