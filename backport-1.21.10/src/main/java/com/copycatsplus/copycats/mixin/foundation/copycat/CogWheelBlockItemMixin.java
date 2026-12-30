package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.content.copycat.cogwheel.CopycatCogWheelBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.zurrtum.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CogwheelBlockItem.class)
public abstract class CogWheelBlockItemMixin {
    @Inject(method = "onItemUseFirst", at = @At("HEAD"), cancellable = true)
    private static void copycats$fillGear(Level level, Player player, ItemStack stack, InteractionHand hand,
                                          BlockHitResult hit, BlockPos pos,
                                          CallbackInfoReturnable<InteractionResult> cir) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CopycatCogWheelBlock block)
                || !(level.getBlockEntity(pos) instanceof IMultiStateCopycatBlockEntity blockEntity)) {
            return;
        }
        String property = block.getPropertyFromInteraction(state, level, pos, hit, true);
        if (!blockEntity.getMaterialItemStorage().hasCustomMaterial(property)
                && block.getAcceptedBlockState(property, level, pos, stack, hit.getDirection()) != null) {
            cir.setReturnValue(null);
        }
    }
}
