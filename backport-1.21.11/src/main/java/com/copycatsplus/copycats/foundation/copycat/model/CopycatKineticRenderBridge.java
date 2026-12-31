/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.zurrtum.create.client.catnip.render.SuperBufferFactory
 *  com.zurrtum.create.client.catnip.render.SuperByteBuffer
 *  com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState
 *  com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer
 *  com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer
 *  com.zurrtum.create.content.kinetics.base.KineticBlockEntity
 *  com.zurrtum.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.OrderedSubmitNodeCollector
 *  net.minecraft.client.renderer.SubmitNodeCollector
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.client.renderer.block.model.BlockStateModel
 *  net.minecraft.client.renderer.block.model.BlockModelPart
 *  net.minecraft.client.renderer.blockentity.BlockEntityRenderer
 *  net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider$Context
 *  net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
 *  net.minecraft.client.renderer.feature.ModelFeatureRenderer$CrumblingOverlay
 *  net.minecraft.client.renderer.state.CameraRenderState
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite$Baked
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.copycatsplus.copycats.foundation.copycat.model;

import com.copycatsplus.copycats.CopycatsClient;
import com.copycatsplus.copycats.compat.render.CopycatAnimatedBuffers;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlockEntity;
import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelVisuals;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.CreateFlyCopycatModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.SuperBufferFactory;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class CopycatKineticRenderBridge
implements BlockEntityRenderer<BracketedKineticBlockEntity, CopycatKineticRenderBridge.RenderState> {
    public CopycatKineticRenderBridge(BlockEntityRendererProvider.Context context) {
    }

    public RenderState createRenderState() {
        return new RenderState();
    }

    public void extractRenderState(BracketedKineticBlockEntity blockEntity, RenderState renderState, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(blockEntity, renderState, breakProgress);
        Level level = blockEntity.getLevel();
        renderState.models.clear();
        if (blockEntity instanceof CopycatCogWheelBlockEntity cogwheel
                && CopycatCogWheelVisuals.shouldUseVisualization(cogwheel)) {
            return;
        }
        if (!(blockEntity instanceof ICopycatBlockEntity)) {
            return;
        }
        ICopycatBlockEntity copycat = (ICopycatBlockEntity)blockEntity;
        BlockState state = blockEntity.getBlockState();
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        CreateFlyCopycatModel copycatModel = CreateFlyCopycatModel.findCopycatModel(model, state);
        if (copycatModel == null) {
            return;
        }
        BlockPos pos = blockEntity.getBlockPos();
        Map<BlockState, SuperByteBuffer> buffers = CopycatAnimatedBuffers.get(level, pos, state, copycat, "kinetic", () -> {
            Map<BlockState, SuperByteBuffer> built = new HashMap<>();
            copycatModel.getAnimationPartsByMaterial((BlockAndTintGetter)level, pos, state, RandomSource.create((long)42L), copycat).forEach((material, parts) ->
                    built.put(material, CopycatsClient.withAnimatedTint(material, level, pos,
                            () -> SuperBufferFactory.getInstance().createForBlock(parts, state, new PoseStack()))));
            return built;
        });
        if (buffers.isEmpty()) {
            return;
        }
        Direction.Axis axis = KineticBlockEntityRenderer.getRotationAxisOf((KineticBlockEntity)blockEntity);
        float angle = KineticBlockEntityRenderer.getAngleForBe(blockEntity, pos, axis);
        buffers.forEach((material, buffer) -> renderState.models.add(new ModelRender(buffer, angle, axis.getPositive(),
                renderState.lightCoords, ItemBlockRenderTypes.getMovingBlockRenderType(material))));
    }

    public void submit(RenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        renderState.models.forEach(model -> submitNodeCollector.submitCustomGeometry(poseStack, model.layer,
                (pose, consumer) -> {
                    model.buffer.rotateCentered(model.angle, model.direction);
                    model.buffer.light(model.light);
                    model.buffer.renderInto(pose, consumer);
                }));
    }

    public static class RenderState
    extends BlockEntityRenderState {
        final List<ModelRender> models = new ArrayList<>();
    }

    private record ModelRender(SuperByteBuffer buffer, float angle, Direction direction, int light, RenderType layer) {}
}
