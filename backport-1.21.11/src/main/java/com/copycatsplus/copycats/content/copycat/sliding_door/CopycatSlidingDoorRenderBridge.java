/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.zurrtum.create.catnip.math.AngleHelper
 *  com.zurrtum.create.client.catnip.render.SuperBufferFactory
 *  com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState
 *  com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer
 *  com.zurrtum.create.content.decoration.slidingDoor.SlidingDoorBlock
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
 *  net.minecraft.core.Direction
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.DoorBlock
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.DoorHingeSide
 *  net.minecraft.world.level.block.state.properties.DoubleBlockHalf
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.copycatsplus.copycats.content.copycat.sliding_door;

import com.copycatsplus.copycats.CopycatsClient;
import com.copycatsplus.copycats.compat.debug.CopycatsDebug;
import com.copycatsplus.copycats.compat.render.CopycatAnimatedBuffers;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatFoldingDoorModelCore;
import com.copycatsplus.copycats.content.copycat.sliding_door.CopycatSlidingDoorBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.model.CreateFlyCopycatModel;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.catnip.render.SuperBufferFactory;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.content.decoration.slidingDoor.SlidingDoorBlock;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Matrix4f;

public class CopycatSlidingDoorRenderBridge
implements BlockEntityRenderer<CopycatSlidingDoorBlockEntity, CopycatSlidingDoorRenderBridge.RenderState> {
    public CopycatSlidingDoorRenderBridge(BlockEntityRendererProvider.Context context) {
    }

    public RenderState createRenderState() {
        return new RenderState();
    }

    public void extractRenderState(CopycatSlidingDoorBlockEntity blockEntity, RenderState renderState, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        // Do not use Create Fly's manual extractor here. Besides duplicating vanilla's setup,
        // it bypasses BlockEntityRenderState.extractBase, which rendering integrations use to
        // associate this state with its source block entity (e.g. BBE's breaking overlay).
        BlockEntityRenderState.extractBase(blockEntity, renderState, breakProgress);
        Level level = blockEntity.getLevel();
        BlockState lowerState = (BlockState)((BlockState)blockEntity.getBlockState().setValue((Property)DoorBlock.HALF, DoubleBlockHalf.LOWER)).setValue((Property)DoorBlock.OPEN, Boolean.valueOf(false));
        BlockState upperState = (BlockState)lowerState.setValue((Property)DoorBlock.HALF, DoubleBlockHalf.UPPER);
        renderState.lowerLayer = ItemBlockRenderTypes.getMovingBlockRenderType(getMaterialForHalf(blockEntity, lowerState));
        renderState.upperLayer = ItemBlockRenderTypes.getMovingBlockRenderType(getMaterialForHalf(blockEntity, upperState));
        Direction facing = (Direction)lowerState.getValue((Property)DoorBlock.FACING);
        BlockPos lowerPos = blockEntity.getBlockPos();
        BlockPos upperPos = lowerPos.above();
        float value = blockEntity.animation().getValue(partialTick);
        float forwardOffset = Mth.clamp((float)(value * 10.0f), (float)0.0f, (float)1.0f) / 32.0f;
        renderState.folding = ((SlidingDoorBlock)lowerState.getBlock()).isFoldingDoor();
        renderState.facing = facing;
        renderState.flip = lowerState.getValue((Property)DoorBlock.HINGE) == DoorHingeSide.RIGHT;
        renderState.progress = value * value;
        renderState.forwardOffset = forwardOffset;
        if (renderState.folding) {
            renderState.lower = null;
            renderState.upper = null;
            // useLevelLight combines this world transform with the render pose submitted below.
            // Supplying the folding motion here as well applies it twice and samples light inside
            // adjacent blocks, which produces a black strip along a closed folding door.
            Matrix4f lowerLightTransform = CopycatSlidingDoorRenderBridge.getLightTransform(lowerPos);
            Matrix4f upperLightTransform = CopycatSlidingDoorRenderBridge.getLightTransform(upperPos);
            Matrix4f lowerLeftLightTransform = lowerLightTransform;
            Matrix4f upperLeftLightTransform = upperLightTransform;
            Matrix4f lowerRightLightTransform = lowerLightTransform;
            Matrix4f upperRightLightTransform = upperLightTransform;
            renderState.lowerLeft = CopycatSlidingDoorRenderBridge.createModel(level, lowerPos, lowerState, blockEntity, lowerLeftLightTransform, renderState.lightCoords, true);
            renderState.upperLeft = CopycatSlidingDoorRenderBridge.createModel(level, upperPos, upperState, blockEntity, upperLeftLightTransform, renderState.lightCoords, true);
            renderState.lowerRight = CopycatSlidingDoorRenderBridge.createModel(level, lowerPos, lowerState, blockEntity, lowerRightLightTransform, renderState.lightCoords, false);
            renderState.upperRight = CopycatSlidingDoorRenderBridge.createModel(level, upperPos, upperState, blockEntity, upperRightLightTransform, renderState.lightCoords, false);
            return;
        }
        renderState.lowerLeft = null;
        renderState.upperLeft = null;
        renderState.lowerRight = null;
        renderState.upperRight = null;
        Direction movement = renderState.flip ? facing.getClockWise() : facing.getCounterClockWise();
        float sideOffset = renderState.progress * 13.0f / 16.0f;
        renderState.offsetX = (float)movement.getStepX() * sideOffset + (float)facing.getStepX() * forwardOffset;
        renderState.offsetZ = (float)movement.getStepZ() * sideOffset + (float)facing.getStepZ() * forwardOffset;
        Matrix4f lowerLightTransform = CopycatSlidingDoorRenderBridge.getLightTransform(lowerPos);
        Matrix4f upperLightTransform = CopycatSlidingDoorRenderBridge.getLightTransform(upperPos);
        renderState.lower = CopycatSlidingDoorRenderBridge.createModel(level, lowerPos, lowerState, blockEntity, lowerLightTransform, renderState.lightCoords);
        renderState.upper = CopycatSlidingDoorRenderBridge.createModel(level, upperPos, upperState, blockEntity, upperLightTransform, renderState.lightCoords);
    }

    private static Panel createModel(Level level, BlockPos pos, BlockState state, CopycatSlidingDoorBlockEntity blockEntity, Matrix4f lightTransform, int baseLight) {
        BlockState material = getMaterialForHalf(blockEntity, state);
        int materialLight = material.getLightEmission();
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        CreateFlyCopycatModel copycatModel = CreateFlyCopycatModel.findCopycatModel(model, state);
        if (copycatModel == null) {
            CopycatsDebug.log("door", () -> "missing animated door model pos=" + pos
                    + " state=" + state + " registered=" + model.getClass().getName());
            return null;
        }
        SuperByteBuffer buffer = CopycatAnimatedBuffers.get(level, pos, state, blockEntity, "sliding", () -> {
            ArrayList<BlockModelPart> parts = new ArrayList<BlockModelPart>();
            copycatModel.addAnimationParts((BlockAndTintGetter)level, pos, state, RandomSource.create((long)42L), parts, blockEntity);
            if (parts.isEmpty()) {
                CopycatsDebug.log("door", () -> "empty animated door model pos=" + pos + " state=" + state);
                return Map.of();
            }
            return Map.of(material, CopycatsClient.withAnimatedTint(material, level, pos,
                    () -> SuperBufferFactory.getInstance().createForBlock(parts, state, new PoseStack())));
        }).get(material);
        if (buffer == null) {
            return null;
        }
        // Packed light avoids sampling inside the thin door's solid wrapper.
        return new Panel(buffer, materialLight > 0 ? CopycatSlidingDoorRenderBridge.emissionLight(baseLight, materialLight) : baseLight);
    }

    private static Panel createModel(Level level, BlockPos pos, BlockState state, CopycatSlidingDoorBlockEntity blockEntity, Matrix4f lightTransform, int baseLight, boolean left) {
        BlockState material = getMaterialForHalf(blockEntity, state);
        int materialLight = material.getLightEmission();
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        CreateFlyCopycatModel copycatModel = CreateFlyCopycatModel.findCopycatModel(model, state);
        if (copycatModel == null) {
            CopycatsDebug.log("door", () -> "missing animated folding-door model pos=" + pos
                    + " state=" + state + " registered=" + model.getClass().getName());
            return null;
        }
        SuperByteBuffer buffer = CopycatAnimatedBuffers.get(level, pos, state, blockEntity, left ? "left" : "right", () -> {
            ArrayList<BlockModelPart> parts = new ArrayList<BlockModelPart>();
            copycatModel.addAnimationParts((BlockAndTintGetter)level, pos, state, RandomSource.create((long)42L), parts, blockEntity, new CopycatFoldingDoorModelCore(left, true));
            if (parts.isEmpty()) {
                CopycatsDebug.log("door", () -> "empty animated folding-door model pos=" + pos + " state=" + state);
                return Map.of();
            }
            return Map.of(material, CopycatsClient.withAnimatedTint(material, level, pos,
                    () -> SuperBufferFactory.getInstance().createForBlock(parts, state, new PoseStack())));
        }).get(material);
        if (buffer == null) {
            return null;
        }
        return new Panel(buffer, materialLight > 0 ? CopycatSlidingDoorRenderBridge.emissionLight(baseLight, materialLight) : baseLight);
    }

    private static int emissionLight(int baseLight, int materialLight) {
        return LightTexture.lightCoordsWithEmission(baseLight, materialLight);
    }

    private static BlockState getMaterialForHalf(CopycatSlidingDoorBlockEntity blockEntity, BlockState state) {
        if (blockEntity instanceof IMultiStateCopycatBlockEntity multiState) {
            String property = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? "upper" : "lower";
            return multiState.getMaterialItemStorage().getMaterialItem(property).material();
        }
        return blockEntity.getMaterial();
    }

    private static Matrix4f getLightTransform(BlockPos origin) {
        return new Matrix4f().translation(origin.getX(), origin.getY(), origin.getZ());
    }

    public void submit(RenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        if (renderState.folding) {
            CopycatSlidingDoorRenderBridge.submitFoldingPanel(renderState, poseStack, submitNodeCollector, true);
            CopycatSlidingDoorRenderBridge.submitFoldingPanel(renderState, poseStack, submitNodeCollector, false);
            return;
        }
        poseStack.pushPose();
        poseStack.translate(renderState.offsetX, 0.0f, renderState.offsetZ);
        if (renderState.lower != null) {
            submitNodeCollector.submitCustomGeometry(poseStack, renderState.lowerLayer, renderState.lower::render);
        }
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.translate(renderState.offsetX, 1.0f, renderState.offsetZ);
        if (renderState.upper != null) {
            submitNodeCollector.submitCustomGeometry(poseStack, renderState.upperLayer, renderState.upper::render);
        }
        poseStack.popPose();
    }

    private static void submitFoldingPanel(RenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, boolean left) {
        Panel upper;
        float direction = renderState.flip ? -1.0f : 1.0f;
        poseStack.pushPose();
        poseStack.translate(0.0f, -0.001953125f, 0.0f);
        poseStack.translate((float)renderState.facing.getStepX() * renderState.forwardOffset, 0.0f, (float)renderState.facing.getStepZ() * renderState.forwardOffset);
        CopycatSlidingDoorRenderBridge.rotateCenteredY(poseStack, AngleHelper.horizontalAngle((Direction)renderState.facing.getClockWise()));
        if (renderState.flip) {
            poseStack.translate(0.0f, 0.0f, 1.0f);
        }
        CopycatSlidingDoorRenderBridge.rotateY(poseStack, 91.0f * direction * renderState.progress);
        if (!left) {
            poseStack.translate(0.0f, 0.0f, direction / 2.0f);
            CopycatSlidingDoorRenderBridge.rotateY(poseStack, -181.0f * direction * renderState.progress);
        }
        if (renderState.flip) {
            poseStack.translate(0.0f, 0.0f, -0.5f);
        }
        Panel lower = left ? renderState.lowerLeft : renderState.lowerRight;
        upper = left ? renderState.upperLeft : renderState.upperRight;
        if (lower != null) {
            submitNodeCollector.submitCustomGeometry(poseStack, renderState.lowerLayer, lower::render);
        }
        poseStack.translate(0.0f, 1.0f, 0.0f);
        if (upper != null) {
            submitNodeCollector.submitCustomGeometry(poseStack, renderState.upperLayer, upper::render);
        }
        poseStack.popPose();
    }

    private static void rotateCenteredY(PoseStack poseStack, float degrees) {
        poseStack.rotateAround((Quaternionfc)new Quaternionf().rotationY(AngleHelper.rad((double)degrees)), 0.5f, 0.5f, 0.5f);
    }

    private static void rotateY(PoseStack poseStack, float degrees) {
        poseStack.mulPose((Quaternionfc)new Quaternionf().rotationY(AngleHelper.rad((double)degrees)));
    }

    public static class RenderState
    extends BlockEntityRenderState {
        Panel lower;
        Panel upper;
        Panel lowerLeft;
        Panel upperLeft;
        Panel lowerRight;
        Panel upperRight;
        RenderType lowerLayer;
        RenderType upperLayer;
        Direction facing = Direction.NORTH;
        boolean folding;
        boolean flip;
        float progress;
        float forwardOffset;
        float offsetX;
        float offsetZ;
    }

    private record Panel(SuperByteBuffer buffer, int light) {
        void render(PoseStack.Pose pose, VertexConsumer consumer) {
            this.buffer.light(this.light);
            this.buffer.renderInto(pose, consumer);
        }
    }

}
