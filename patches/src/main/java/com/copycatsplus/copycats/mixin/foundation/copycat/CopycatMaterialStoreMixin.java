package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.CopycatMaterialStore;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = CopycatMaterialStore.class, remap = false)
public abstract class CopycatMaterialStoreMixin {
    @Shadow
    @Final
    private Map<ChunkPos, Map<BlockPos, Either<BlockState, Map<String, BlockState>>>> materialMap;

    @Inject(method = "setMaterial(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("HEAD"), cancellable = true)
    private void copycats$removeAirMaterial(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!state.isAir()) {
            return;
        }
        Map<BlockPos, Either<BlockState, Map<String, BlockState>>> materials = this.materialMap.get(ChunkPos.containing(pos));
        if (materials != null) {
            materials.remove(pos);
        }
        ci.cancel();
    }
}
