package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.ShiftedSampler;
import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Every top-level density sampler is fetched through getSampler, so this one wrap moves them all. */
@Mixin(RandomState.class)
public class RandomStateMixin implements Shiftable {
    @Shadow
    @Final
    private MaterialSystem materialSystem;

    @Unique
    private volatile @Nullable ChunkShift chunkshift$shift;

    @Unique
    private final Map<DensitySampler, DensitySampler> chunkshift$wrapped = new ConcurrentHashMap<>();

    @Override
    public void chunkshift$setShift(final ChunkShift shift) {
        this.chunkshift$shift = shift;
        ((Shiftable) this.materialSystem).chunkshift$setShift(shift);
    }

    @Override
    public @Nullable ChunkShift chunkshift$getShift() {
        return this.chunkshift$shift;
    }

    @ModifyReturnValue(method = "getSampler", at = @At("RETURN"))
    private DensitySampler chunkshift$wrap(final DensitySampler sampler) {
        ChunkShift shift = this.chunkshift$shift;
        if (shift == null) {
            return sampler;
        }
        return this.chunkshift$wrapped.computeIfAbsent(sampler, s -> new ShiftedSampler(s, shift.offsetX(), shift.offsetZ()));
    }
}
