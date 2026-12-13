package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.content.copycat.bytes.CopycatByteBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CopycatByteBlock.class, remap = false)
public abstract class CopycatByteBlockMixin {
    @Inject(method = "getColorIndex", at = @At("HEAD"), cancellable = true)
    private void copycats$guardColorIndex(String property, CallbackInfoReturnable<Integer> cir) {
        if (!CopycatByteBlock.byteMap.containsKey(property)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getVectorFromProperty", at = @At("HEAD"), cancellable = true)
    private void copycats$guardVector(BlockState state, String property, CallbackInfoReturnable<Vec3i> cir) {
        if (!CopycatByteBlock.byteMap.containsKey(property)) {
            cir.setReturnValue(Vec3i.ZERO);
        }
    }
}
