package com.copycatsplus.copycats.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;

/** A chunk-local snapshot of copied light levels. Only the owning thread publishes changes. */
public interface CopycatLightSources {
    int copycats$getEmission(BlockPos pos);

    void copycats$refreshEmission(BlockEntity entity);

    static CopycatLightSources find(LightChunkGetter source, BlockPos pos) {
        // getChunkForLighting never loads or promotes a chunk. A full chunk can
        // still be exposed through the generation view after a world reload.
        LightChunk chunk = source.getChunkForLighting(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk instanceof ImposterProtoChunk wrapped) {
            chunk = wrapped.getWrapped();
        }
        return chunk instanceof CopycatLightSources lights ? lights : null;
    }
}
