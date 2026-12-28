package sk.klient.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sk.klient.More;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/renderer/state/level/CameraRenderState;F)V",
            at = @At("RETURN"))
    private void klient$xray(CameraRenderState state, float partialTicks, CallbackInfo ci) {
        if (More.xray.enabled) state.smartCull = false;
    }
}
