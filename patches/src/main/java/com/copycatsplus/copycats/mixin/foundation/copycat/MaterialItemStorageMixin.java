package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.zurrtum.create.AllBlocks;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = MaterialItemStorage.class, remap = false)
public abstract class MaterialItemStorageMixin {
    @Shadow
    @Mutable
    private Map<String, MaterialItemStorage.MaterialItem> storage;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void copycats$concurrentStorage(CallbackInfo ci) {
        this.storage = new ConcurrentHashMap<>(this.storage);
    }

    @Inject(method = "remapStorage", at = @At("TAIL"))
    private void copycats$concurrentRemap(CallbackInfo ci) {
        this.storage = new ConcurrentHashMap<>(this.storage);
    }

    @Inject(method = "getMaterialItem", at = @At("HEAD"), cancellable = true)
    private void copycats$safeGetMaterialItem(String property, CallbackInfoReturnable<MaterialItemStorage.MaterialItem> cir) {
        MaterialItemStorage.MaterialItem materialItem = property == null ? null : this.storage.get(property);
        cir.setReturnValue(materialItem != null ? materialItem : new MaterialItemStorage.MaterialItem(AllBlocks.COPYCAT_BASE.defaultBlockState(), ItemStack.EMPTY));
    }

    @Inject(method = "hasCustomMaterial", at = @At("HEAD"), cancellable = true)
    private void copycats$safeHasCustomMaterial(String property, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(((MaterialItemStorage) (Object) this).getMaterialItem(property).hasCustomMaterial());
    }
}
