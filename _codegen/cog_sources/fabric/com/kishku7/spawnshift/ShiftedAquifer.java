package com.kishku7.spawnshift;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import org.jspecify.annotations.Nullable;

/**
 * Water and lava pockets are laid out on a randomised grid, so the whole aquifer works in original
 * coordinates: it is built for the shifted volume and asked about shifted positions.
 */
public record ShiftedAquifer(Aquifer inner, int dx, int dz) implements Aquifer {
    @Override
    public @Nullable BlockState computeSubstance(final int posX, final int posY, final int posZ, final double density) {
        return this.inner.computeSubstance(posX + this.dx, posY, posZ + this.dz, density);
    }

    @Override
    public boolean shouldScheduleFluidUpdate() {
        return this.inner.shouldScheduleFluidUpdate();
    }

    /** The same samplers without the shift, for a caller that already passes original coordinates. */
    public static DensitySamplerSet unshifted(final DensitySamplerSet shifted) {
        return function -> {
            DensitySampler.Bound bound = shifted.get(function);
            return bound.sampler() instanceof ShiftedSampler s ? new DensitySampler.Bound(s.inner(), bound.context()) : bound;
        };
    }
}
