package com.kishku7.spawnshift.mixin;

import com.kishku7.spawnshift.ShiftedNoise;
import com.kishku7.spawnshift.Shiftable;
import com.kishku7.spawnshift.SpawnShift;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Surface rules (grass and snow patches, bedrock, the deepslate fade). Their noises are read, and the
 * public blockX/blockZ (used only to roll per-block randomness) are answered, in original coordinates.
 */
@Mixin(MaterialRuleContext.class)
public class MaterialRuleContextMixin {
    @Shadow
    @Final
    private RandomState randomState;

    @WrapOperation(method = {"createNoiseSampler2d", "createNoiseSampler3d"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/RandomState;getOrCreateNoise(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/level/levelgen/synth/Noise;"))
    private Noise spawnshift$noise(final RandomState state, final ResourceKey<NormalNoise> key, final Operation<Noise> original) {
        Noise noise = original.call(state, key);
        SpawnShift shift = ((Shiftable) (Object) state).spawnshift$getShift();
        return shift == null ? noise : new ShiftedNoise(noise, shift.offsetX(), shift.offsetZ());
    }

    @ModifyReturnValue(method = "blockX", at = @At("RETURN"))
    private int spawnshift$blockX(final int x) {
        SpawnShift shift = ((Shiftable) (Object) this.randomState).spawnshift$getShift();
        return shift == null ? x : x + shift.offsetX();
    }

    @ModifyReturnValue(method = "blockZ", at = @At("RETURN"))
    private int spawnshift$blockZ(final int z) {
        SpawnShift shift = ((Shiftable) (Object) this.randomState).spawnshift$getShift();
        return shift == null ? z : z + shift.offsetZ();
    }
}
