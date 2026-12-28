package sk.klient.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sk.klient.More;
import sk.klient.XRay;

@Mixin(Block.class)
public class XRayMixin {
    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void klient$xray(BlockState state, BlockState other, Direction side,
            CallbackInfoReturnable<Boolean> cir) {
        if (More.xray.enabled) cir.setReturnValue(XRay.visible(state));
    }
}
