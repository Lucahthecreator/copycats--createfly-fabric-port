package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.compat.CopycatLightSources;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class CopycatLightBlockEntityMixin {
    // Contraptions restore NBT after placing the block, when the chunk has
    // already published the empty material. Ordinary edits call setChanged.
    @Inject(method = {"setChanged()V", "loadWithComponents", "loadCustomOnly"}, at = @At("RETURN"))
    private void copycats$publishLight(CallbackInfo ci) {
        if (!(this instanceof ICopycatBlockEntity)) return;
        BlockEntity entity = (BlockEntity) (Object) this;
        if (entity.isRemoved() || !(entity.getLevel() instanceof ServerLevel level)
                || !level.getServer().isSameThread()) return;

        CopycatLightSources lights = CopycatLightSources.find(level.getChunkSource(), entity.getBlockPos());
        if (lights != null) lights.copycats$refreshEmission(entity);
    }
}
