package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.copycatsplus.copycats.compat.debug.CopycatsDebug;
import com.copycatsplus.copycats.compat.render.CopycatFaceHiding;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public class IndigoBlockRendererMixin {
    @Shadow
    private BlockAndTintGetter level;

    @Shadow
    private BlockPos pos;

    @Shadow
    private BlockState blockState;

    @WrapOperation(
            method = "shouldCullFace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
                    remap = true
            ),
            require = 0
    )
    private boolean copycats$shouldRenderFace(BlockState state, BlockState neighbor, Direction face, Operation<Boolean> original) {
        Optional<Boolean> override = CopycatFaceHiding.getRenderOverride(level, pos, blockState, face);
        if (override.isEmpty()) {
            return original.call(state, neighbor, face);
        }

        CopycatsDebug.log("render", () -> "indigo shouldCullFace pos=" + pos
                + " state=" + blockState + " face=" + face
                + " overrideShouldRender=" + override);
        return override.get();
    }
}
