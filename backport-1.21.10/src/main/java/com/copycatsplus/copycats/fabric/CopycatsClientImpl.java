package com.copycatsplus.copycats.fabric;

import com.copycatsplus.copycats.CopycatsClient;
import com.copycatsplus.copycats.compat.debug.CopycatsDebug;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelVisuals;
import com.copycatsplus.copycats.foundation.copycat.CopycatMaterialStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class CopycatsClientImpl implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CopycatsClient.init();
        ClientTickEvents.END_CLIENT_TICK.register(client -> CopycatsDebug.reloadIfNeeded());
        CopycatCogWheelVisuals.register();
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> CopycatMaterialStore.unloadChunk(level, chunk.getPos()));
    }
}
