package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import net.minecraft.world.level.levelgen.SurfaceExtensions;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Eroded badlands pillars and frozen ocean icebergs sample their noise by block position. */
@Mixin(SurfaceExtensions.class)
public class SurfaceExtensionsMixin implements Shiftable {
    @Unique
    private volatile @Nullable SpawnShift spawnshift$shift;

    @Override
    public void spawnshift$setShift(final SpawnShift shift) {
        this.spawnshift$shift = shift;
    }

    @Override
    public @Nullable SpawnShift spawnshift$getShift() {
        return this.spawnshift$shift;
    }

    @ModifyVariable(method = "extendErodedBadlands", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int spawnshift$badlandsX(final int x) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = "extendErodedBadlands", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int spawnshift$badlandsZ(final int z) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }

    @ModifyVariable(method = "extendFrozenOcean", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int spawnshift$oceanX(final int x) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = "extendFrozenOcean", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int spawnshift$oceanZ(final int z) {
        SpawnShift shift = this.spawnshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }
}
