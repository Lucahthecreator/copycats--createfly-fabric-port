package com.copycatsplus.copycats.compat.render;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.CreateFlyCopycatModel;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.infrastructure.model.BracketedKineticBlockModel;
import com.zurrtum.create.client.infrastructure.model.CTModel;
import com.zurrtum.create.client.infrastructure.model.WrapperBlockStateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class CopycatAnimatedBuffers {
    private static final Cache<Key, Map<BlockState, SuperByteBuffer>> BUFFERS = CacheBuilder.newBuilder()
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .build();
    private static BlockStateModel loadedModels;

    private CopycatAnimatedBuffers() {
    }

    public static Map<BlockState, SuperByteBuffer> get(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                                       ICopycatBlockEntity copycat, String part,
                                                       Supplier<Map<BlockState, SuperByteBuffer>> builder) {
        BlockStateModel missingModel = Minecraft.getInstance().getModelManager().getBlockStateModelSet().missingModel();
        if (loadedModels != missingModel) {
            loadedModels = missingModel;
            BUFFERS.invalidateAll();
        }
        Key key = createKey(level, pos, state, copycat, part);
        if (key == null) {
            return builder.get();
        }
        Map<BlockState, SuperByteBuffer> buffers = BUFFERS.getIfPresent(key);
        if (buffers == null) {
            buffers = builder.get();
            if (!buffers.isEmpty()) {
                BUFFERS.put(key, buffers);
            }
        }
        return buffers;
    }

    private static Key createKey(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                 ICopycatBlockEntity copycat, String part) {
        Map<String, BlockState> materials = materials(copycat);
        List<Object> details = new ArrayList<>();
        boolean connected = false;
        for (BlockState material : materials.values()) {
            BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(material);
            BlockStateModel unwrapped = CreateFlyCopycatModel.unwrapContinuityModel(model);
            if (unwrapped instanceof CTModel || CreateFlyCopycatModel.hasContinuityWrapper(model)) {
                connected = true;
            } else if (unwrapped instanceof WrapperBlockStateModel && !(unwrapped instanceof BracketedKineticBlockModel)) {
                return null;
            }
            if (material.is(Blocks.GRASS_BLOCK)) {
                details.add(CreateFlyCopycatModel.hasGrassMaterial(level, pos.above()));
            }
            for (BlockTintSource tint : Minecraft.getInstance().getBlockColors().getTintSources(material)) {
                details.add(tint.colorInWorld(material, level, pos));
            }
        }
        if (connected) {
            details.add(pos.immutable());
            for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                details.add(level.getBlockState(nearby));
                if (level.getBlockEntity(nearby) instanceof ICopycatBlockEntity neighbor) {
                    details.add(materials(neighbor));
                    details.add(connections(neighbor));
                }
            }
        }
        return new Key(state, part, materials, details);
    }

    private static Map<String, BlockState> materials(ICopycatBlockEntity copycat) {
        return copycat instanceof IMultiStateCopycatBlockEntity multiState
                ? multiState.getMaterialItemStorage().getMaterialMap()
                : Map.of("material", copycat.getMaterial());
    }

    private static List<Boolean> connections(ICopycatBlockEntity copycat) {
        if (!(copycat instanceof IMultiStateCopycatBlockEntity multiState)) {
            return List.of(copycat.isCTEnabled());
        }
        MaterialItemStorage storage = multiState.getMaterialItemStorage();
        return storage.getAllProperties().stream()
                .map(property -> storage.getMaterialItem(property).enableCT())
                .toList();
    }

    private record Key(BlockState state, String part, Map<String, BlockState> materials, List<Object> details) {
    }
}
