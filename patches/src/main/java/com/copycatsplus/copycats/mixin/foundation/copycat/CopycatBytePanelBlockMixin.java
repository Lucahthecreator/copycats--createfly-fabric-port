package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.content.copycat.byte_panel.CopycatBytePanelBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CopycatBytePanelBlock.class, remap = false)
public abstract class CopycatBytePanelBlockMixin {
    @Inject(method = "getColorIndex", at = @At(value = "NEW", target = "java/lang/RuntimeException"), cancellable = true)
    private void copycats$guardColorIndex(String property, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }

    @Inject(method = "fromProperty", at = @At(value = "NEW", target = "java/lang/RuntimeException"), cancellable = true)
    private static void copycats$guardFromProperty(String property, CallbackInfoReturnable<BooleanProperty> cir) {
        cir.setReturnValue(CopycatBytePanelBlock.BOTTOM_RIGHT);
    }

    @Inject(method = "getProperty(II)Ljava/lang/String;", at = @At(value = "NEW", target = "java/lang/RuntimeException"), cancellable = true)
    private static void copycats$guardGetProperty(int x, int y, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(CopycatBytePanelBlock.BOTTOM_RIGHT.getName());
    }

    @Inject(method = "getVector", at = @At(value = "NEW", target = "java/lang/RuntimeException"), cancellable = true)
    private static void copycats$guardVector(String property, CallbackInfoReturnable<Vector2i> cir) {
        cir.setReturnValue(new Vector2i(0, 0));
    }
}
