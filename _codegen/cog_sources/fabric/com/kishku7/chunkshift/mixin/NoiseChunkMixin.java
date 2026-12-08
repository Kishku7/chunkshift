package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftedAquifer;
import com.kishku7.chunkshift.ShiftedSampler;
import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NoiseChunk.class)
public class NoiseChunkMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/Aquifer$Config;create(Lnet/minecraft/world/level/levelgen/densityfunction/DensitySamplerSet;Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;Lnet/minecraft/world/level/levelgen/densityfunction/DensityVolume;Lnet/minecraft/world/level/levelgen/Aquifer$FluidPicker;)Lnet/minecraft/world/level/levelgen/Aquifer;"))
    private Aquifer chunkshift$aquifer(final Aquifer.Config config, final DensitySamplerSet samplers, final PositionalRandomFactory random,
            final DensityVolume volume, final Aquifer.FluidPicker fluids, final Operation<Aquifer> original,
            @Local(argsOnly = true) final RandomState randomState) {
        ChunkShift shift = ((Shiftable) (Object) randomState).chunkshift$getShift();
        if (shift == null) {
            return original.call(config, samplers, random, volume, fluids);
        }
        int dx = shift.offsetX();
        int dz = shift.offsetZ();
        Aquifer aquifer = original.call(config, ShiftedAquifer.unshifted(samplers), random, ShiftedSampler.move(volume, dx, dz), fluids);
        return new ShiftedAquifer(aquifer, dx, dz);
    }
}
