package com.kishku7.spawnshift;

import java.util.List;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * The beardifier shapes terrain around structures, which sit at real world positions, but it is sampled
 * from inside the shifted density tree. This takes the shift back off.
 */
public final class UnshiftedBeardifier extends Beardifier {
    private final Beardifier inner;
    private final int dx;
    private final int dz;

    public UnshiftedBeardifier(final Beardifier inner, final int dx, final int dz) {
        super(List.of(), List.of(), null);
        this.inner = inner;
        this.dx = dx;
        this.dz = dz;
    }

    @Override
    public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
        this.inner.sampleVolume(context, outputBuffer, ShiftedSampler.move(volume, -this.dx, -this.dz));
    }

    @Override
    public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
        return this.inner.sampleValue(context, blockX - this.dx, blockY, blockZ - this.dz);
    }
}
