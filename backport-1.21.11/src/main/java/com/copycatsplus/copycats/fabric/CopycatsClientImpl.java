package com.copycatsplus.copycats.fabric;

import com.copycatsplus.copycats.CopycatsClient;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelVisuals;
import com.copycatsplus.copycats.foundation.copycat.CopycatMaterialStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;

public class CopycatsClientImpl implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CopycatsClient.init();
        CopycatCogWheelVisuals.register();
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> CopycatMaterialStore.unloadChunk(level, chunk.getPos()));
    }
}
