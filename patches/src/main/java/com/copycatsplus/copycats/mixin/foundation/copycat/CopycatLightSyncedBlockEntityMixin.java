package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.compat.CopycatLightSources;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.zurrtum.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SyncedBlockEntity.class, remap = false)
public abstract class CopycatLightSyncedBlockEntityMixin {
    @Inject(method = "onDataPacket", at = @At("RETURN"))
    private void copycats$publishClientLight(CallbackInfo ci) {
        if (!(this instanceof ICopycatBlockEntity)) return;
        BlockEntity entity = (BlockEntity) (Object) this;
        Level level = entity.getLevel();
        if (entity.isRemoved() || level == null) return;

        CopycatLightSources lights = CopycatLightSources.find(level.getChunkSource(), entity.getBlockPos());
        if (lights != null) lights.copycats$refreshEmission(entity);
    }
}
