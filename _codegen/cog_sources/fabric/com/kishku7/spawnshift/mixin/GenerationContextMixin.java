package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A structure's shape comes from a random seeded by its start chunk. Reseeding is repeatable, so it does
 * not matter that both constructors run this.
 */
@Mixin(Structure.GenerationContext.class)
public class GenerationContextMixin {
    @Shadow
    @Final
    private RandomState randomState;

    @Shadow
    @Final
    private WorldgenRandom random;

    @Shadow
    @Final
    private long seed;

    @Shadow
    @Final
    private ChunkPos chunkPos;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void spawnshift$reseed(final CallbackInfo info) {
        SpawnShift shift = Shiftable.of(this.randomState);
        if (shift != null) {
            this.random.setLargeFeatureSeed(this.seed,
                    this.chunkPos.x() + shift.offsetChunkX(), this.chunkPos.z() + shift.offsetChunkZ());
        }
    }
}
