package com.kishku7.spawnshift;

import org.jspecify.annotations.Nullable;

/**
 * The spot of the original seed that should end up at spawn. The world is moved by whole chunks (so
 * chunk-seeded generation can be moved with it), which leaves the chosen spot a few blocks off 0,0.
 */
public record SpawnShift(int x, @Nullable Integer y, int z) {
    public static final int LIMIT = 29_000_000;

    public SpawnShift {
        if (Math.abs((long) x) > LIMIT || Math.abs((long) z) > LIMIT) {
            throw new IllegalArgumentException("X and Z must be within +/-" + LIMIT);
        }
        if (y != null && (y < -64 || y > 319)) {
            throw new IllegalArgumentException("Y must be between -64 and 319");
        }
    }

    public int offsetX() {
        return nearestChunkEdge(x);
    }

    public int offsetZ() {
        return nearestChunkEdge(z);
    }

    public int offsetChunkX() {
        return offsetX() >> 4;
    }

    public int offsetChunkZ() {
        return offsetZ() >> 4;
    }

    public int spawnX() {
        return x - offsetX();
    }

    public int spawnZ() {
        return z - offsetZ();
    }

    private static int nearestChunkEdge(final int block) {
        return Math.floorDiv(block + 8, 16) * 16;
    }

    public static SpawnShift parse(final String x, final String y, final String z) {
        return new SpawnShift(Integer.parseInt(x.trim()), y.isBlank() ? null : Integer.valueOf(y.trim()), Integer.parseInt(z.trim()));
    }
}
