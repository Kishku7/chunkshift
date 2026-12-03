package com.kishku7.spawnshift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.jspecify.annotations.Nullable;

/**
 * The shift in force on this thread while structures of a shifted world are being worked on, for the
 * places in the game that seed from a block position without knowing which world they are in.
 */
public final class ShiftScope {
    private static final ThreadLocal<SpawnShift> CURRENT = new ThreadLocal<>();

    private ShiftScope() {
    }

    public static @Nullable SpawnShift current() {
        return CURRENT.get();
    }

    /** @return the previous value, to be handed to {@link #restore} */
    public static @Nullable SpawnShift enter(final @Nullable SpawnShift shift) {
        SpawnShift previous = CURRENT.get();
        restore(shift);
        return previous;
    }

    public static void restore(final @Nullable SpawnShift shift) {
        if (shift == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(shift);
        }
    }

    public static BlockPos original(final BlockPos pos) {
        SpawnShift shift = CURRENT.get();
        return shift == null ? pos : pos.offset(shift.offsetX(), 0, shift.offsetZ());
    }

    public static Vec3i original(final Vec3i pos) {
        SpawnShift shift = CURRENT.get();
        return shift == null ? pos : pos.offset(shift.offsetX(), 0, shift.offsetZ());
    }
}
