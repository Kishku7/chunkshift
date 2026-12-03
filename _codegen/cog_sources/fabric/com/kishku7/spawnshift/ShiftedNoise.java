package com.kishku7.spawnshift;

import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.synth.Noise;

/** A surface-rule noise read at the original position. */
public record ShiftedNoise(Noise inner, int dx, int dz) implements Noise {
    @Override
    public Interval range() {
        return this.inner.range();
    }

    @Override
    public float get(final double x, final double y) {
        return this.inner.get(x, y);
    }

    @Override
    public float get(final double x, final double y, final double z) {
        return this.inner.get(x + this.dx, y, z + this.dz);
    }
}
