package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftedSampler;
import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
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
    private volatile @Nullable SpawnShift spawnshift$shift;

    @Unique
    private final Map<DensitySampler, DensitySampler> spawnshift$wrapped = new ConcurrentHashMap<>();

    @Override
    public void spawnshift$setShift(final SpawnShift shift) {
        this.spawnshift$shift = shift;
        ((Shiftable) this.materialSystem).spawnshift$setShift(shift);
    }

    @Override
    public @Nullable SpawnShift spawnshift$getShift() {
        return this.spawnshift$shift;
    }

    @ModifyReturnValue(method = "getSampler", at = @At("RETURN"))
    private DensitySampler spawnshift$wrap(final DensitySampler sampler) {
        SpawnShift shift = this.spawnshift$shift;
        if (shift == null) {
            return sampler;
        }
        return this.spawnshift$wrapped.computeIfAbsent(sampler, s -> new ShiftedSampler(s, shift.offsetX(), shift.offsetZ()));
    }
}
