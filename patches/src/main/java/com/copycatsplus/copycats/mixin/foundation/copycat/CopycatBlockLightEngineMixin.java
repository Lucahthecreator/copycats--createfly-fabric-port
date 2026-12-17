package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.compat.CopycatLightSources;
import com.copycatsplus.copycats.compat.debug.CopycatsDebug;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockLightEngine.class)
public abstract class CopycatBlockLightEngineMixin {
    @Redirect(
            method = "getEmission",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"
            )
    )
    private int copycats$getCopiedMaterialEmission(BlockState state, long packedPos, BlockState ignoredState) {
        int emission = state.getLightEmission();
        if (!(state.getBlock() instanceof ICopycatBlock)) {
            return emission;
        }

        // Never read the live block-entity or multipart maps on a lighting worker.
        LightChunkGetter source = ((CopycatLightEngineAccessor) this).copycats$getChunkSource();
        BlockPos pos = BlockPos.of(packedPos);
        CopycatLightSources lights = CopycatLightSources.find(source, pos);
        int result = lights == null ? emission : Math.max(emission, lights.copycats$getEmission(pos));
        CopycatsDebug.log("light", () -> "emission pos=" + pos + " state=" + state + " result=" + result);
        return result;
    }
}
