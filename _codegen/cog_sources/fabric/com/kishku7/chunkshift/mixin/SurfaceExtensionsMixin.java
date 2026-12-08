package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
import net.minecraft.world.level.levelgen.SurfaceExtensions;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Eroded badlands pillars and frozen ocean icebergs sample their noise by block position. */
// Mojang deprecated SurfaceExtensions but it still does the badlands/iceberg pass.
@SuppressWarnings("deprecation")
@Mixin(SurfaceExtensions.class)
public class SurfaceExtensionsMixin implements Shiftable {
    @Unique
    private volatile @Nullable ChunkShift chunkshift$shift;

    @Override
    public void chunkshift$setShift(final ChunkShift shift) {
        this.chunkshift$shift = shift;
    }

    @Override
    public @Nullable ChunkShift chunkshift$getShift() {
        return this.chunkshift$shift;
    }

    @ModifyVariable(method = "extendErodedBadlands", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int chunkshift$badlandsX(final int x) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = "extendErodedBadlands", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int chunkshift$badlandsZ(final int z) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }

    @ModifyVariable(method = "extendFrozenOcean", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int chunkshift$oceanX(final int x) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = "extendFrozenOcean", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int chunkshift$oceanZ(final int z) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }
}
