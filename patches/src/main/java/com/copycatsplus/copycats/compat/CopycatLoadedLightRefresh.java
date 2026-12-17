package com.copycatsplus.copycats.compat;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.IdentityHashMap;
import java.util.Map;

/** Rechecks copied emitters after chunk activation, without loading chunks from lighting. */
public final class CopycatLoadedLightRefresh {
    private static final Map<LevelChunk, Integer> PENDING = new IdentityHashMap<>();

    private CopycatLoadedLightRefresh() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, newlyGenerated) -> {
            if (chunk.getBlockEntities().values().stream().anyMatch(be -> be instanceof ICopycatBlockEntity)) {
                // The load callback can precede light-section activation. Wait through
                // the following server tick before asking the lighting worker to recheck.
                PENDING.put(chunk, 2);
            }
        });
        ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> PENDING.remove(chunk));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> PENDING.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var iterator = PENDING.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                if (entry.getValue() > 1) {
                    entry.setValue(entry.getValue() - 1);
                    continue;
                }
                LevelChunk chunk = entry.getKey();
                iterator.remove();
                for (var blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof ICopycatBlockEntity) {
                        ((CopycatLightSources) chunk).copycats$refreshEmission(blockEntity);
                        chunk.getLevel().getLightEngine().checkBlock(blockEntity.getBlockPos());
                    }
                }
            }
        });
    }
}
