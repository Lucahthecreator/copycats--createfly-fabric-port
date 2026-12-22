package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.compat.CopycatLightSources;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ConcurrentHashMap;

@Mixin(LevelChunk.class)
public abstract class CopycatLightChunkMixin implements CopycatLightSources {
    @Shadow
    @Final
    private Level level;

    @Unique
    private final ConcurrentHashMap<BlockPos, Integer> copycats$emissions = new ConcurrentHashMap<>();

    @Override
    public int copycats$getEmission(BlockPos pos) {
        return copycats$emissions.getOrDefault(pos, 0);
    }

    @Override
    public void copycats$refreshEmission(BlockEntity entity) {
        BlockPos pos = entity.getBlockPos();
        // Ignore detached entities and temporary instances used to preview contraptions.
        if (((LevelChunk) (Object) this).getBlockEntities().get(pos) != entity) return;

        int emission = 0;
        if (entity instanceof IMultiStateCopycatBlockEntity multi) {
            for (var material : multi.getMaterialItemStorage().getAllMaterials()) {
                emission = Math.max(emission, material.getLightEmission());
            }
        } else if (entity instanceof ICopycatBlockEntity copycat) {
            var material = copycat.getMaterial();
            if (material != null) emission = material.getLightEmission();
        }

        Integer previous = emission == 0 ? copycats$emissions.remove(pos) : copycats$emissions.put(pos, emission);
        if (emission != (previous == null ? 0 : previous)) {
            level.getLightEngine().checkBlock(pos);
        }
    }

    @Inject(method = "setBlockEntity", at = @At("TAIL"))
    private void copycats$onPlaced(BlockEntity entity, CallbackInfo ci) {
        if (entity instanceof ICopycatBlockEntity || !copycats$emissions.isEmpty()) {
            copycats$refreshEmission(entity);
        }
    }

    @Inject(method = {"registerAllBlockEntitiesAfterLevelLoad", "replaceWithPacketData"}, at = @At("TAIL"))
    private void copycats$onLoad(CallbackInfo ci) {
        for (BlockEntity entity : ((LevelChunk) (Object) this).getBlockEntities().values()) {
            if (entity instanceof ICopycatBlockEntity) copycats$refreshEmission(entity);
        }
    }

    @Inject(method = "removeBlockEntity", at = @At("TAIL"))
    private void copycats$onRemoved(BlockPos pos, CallbackInfo ci) {
        if (copycats$emissions.remove(pos) != null) level.getLightEngine().checkBlock(pos);
    }

    @Inject(method = "clearAllBlockEntities", at = @At("TAIL"))
    private void copycats$onClear(CallbackInfo ci) {
        copycats$emissions.clear();
    }
}
