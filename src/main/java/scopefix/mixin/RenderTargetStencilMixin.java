package scopefix.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scopefix.ScaledStencil;

@Mixin(value = RenderTarget.class, remap = false)
abstract class RenderTargetStencilMixin {
    @Shadow
    private boolean stencilEnabled;

    @Inject(method = "<init>(Z)V", at = @At("RETURN"))
    private void scopefix$useInitialStencil(boolean depth, CallbackInfo info) {
        if (ScaledStencil.takeRequest() && depth) {
            // TextureTarget will allocate the attachments after the superclass returns.
            stencilEnabled = true;
        }
    }
}
