package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.world.level.levelgen.SurfaceExtensions;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Surface depth, badlands bands and pillars, icebergs: all read from their original position. */
@Mixin(MaterialSystem.class)
public class MaterialSystemMixin implements Shiftable {
    @Shadow
    @Final
    private SurfaceExtensions surfaceExtensions;

    @Unique
    private volatile @Nullable SpawnShift spawnshift$shift;

    @Override
    public void spawnshift$setShift(final SpawnShift shift) {
        this.spawnshift$shift = shift;
        ((Shiftable) (Object) this.surfaceExtensions).spawnshift$setShift(shift);
    }

    @Override
    public @Nullable SpawnShift spawnshift$getShift() {
        return this.spawnshift$shift;
    }

    @ModifyVariable(method = {"getSurfaceDepth", "getSurfaceSecondary", "getBand"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int spawnshift$x(final int x) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = {"getSurfaceDepth", "getSurfaceSecondary"}, at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int spawnshift$z(final int z) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }

    @ModifyVariable(method = "getBand", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int spawnshift$bandZ(final int z) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }
}
