package com.kishku7.chunkshift;

import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/** Answers for world position (x, z) with the inner sampler's value at (x + dx, z + dz). */
public record ShiftedSampler(DensitySampler inner, int dx, int dz) implements DensitySampler {
    @Override
    public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
        this.inner.sampleVolume(context, outputBuffer, move(volume, this.dx, this.dz));
    }

    @Override
    public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
        return this.inner.sampleValue(context, blockX + this.dx, blockY, blockZ + this.dz);
    }

    public static DensityVolume move(final DensityVolume v, final int dx, final int dz) {
        return new DensityVolume(v.sizeX(), v.sizeY(), v.sizeZ(), v.minBlockX() + dx, v.minBlockY(), v.minBlockZ() + dz,
                v.stepBlockX(), v.stepBlockY(), v.stepBlockZ());
    }
}
