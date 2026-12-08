package com.kishku7.chunkshift.mixin;

import com.kishku7.chunkshift.Shiftable;
import com.kishku7.chunkshift.ChunkShift;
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
// Mojang deprecated SurfaceExtensions but it still does the badlands/iceberg pass.
@SuppressWarnings("deprecation")
@Mixin(MaterialSystem.class)
public class MaterialSystemMixin implements Shiftable {
    @Shadow
    @Final
    private SurfaceExtensions surfaceExtensions;

    @Unique
    private volatile @Nullable ChunkShift chunkshift$shift;

    @Override
    public void chunkshift$setShift(final ChunkShift shift) {
        this.chunkshift$shift = shift;
        ((Shiftable) (Object) this.surfaceExtensions).chunkshift$setShift(shift);
    }

    @Override
    public @Nullable ChunkShift chunkshift$getShift() {
        return this.chunkshift$shift;
    }

    @ModifyVariable(method = {"getSurfaceDepth", "getSurfaceSecondary", "getBand"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int chunkshift$x(final int x) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyVariable(method = {"getSurfaceDepth", "getSurfaceSecondary"}, at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int chunkshift$z(final int z) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }

    @ModifyVariable(method = "getBand", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int chunkshift$bandZ(final int z) {
        ChunkShift shift = this.chunkshift$shift;
        return shift == null ? z : z + shift.offsetZ();
    }
}
