package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiStateCopycatBlockEntity.class, remap = false)
public abstract class MultiStateCopycatBlockEntityMixin {
    @Inject(method = "invalidate", at = @At("TAIL"))
    private void copycats$clearStorage(CallbackInfo ci) {
        ((MultiStateCopycatBlockEntity) (Object) this).getMaterialItemStorage().getAllProperties().clear();
    }
}
