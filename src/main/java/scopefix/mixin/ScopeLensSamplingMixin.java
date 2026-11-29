package scopefix.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import com.tacz.guns.client.resource.pojo.display.attachment.ScopeLensConfig;
import com.tacz.guns.compat.oculus.OculusCompat;
import scopefix.ScopeFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import scopefix.ScopeComposition;

@Mixin(value = ScopeLensRenderer.class, remap = false)
abstract class ScopeLensSamplingMixin {
    @Redirect(
            method = "drawLens",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferUploader;m_231202_(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V"))
    private static void scopefix$drawLensSurface(BufferBuilder.RenderedBuffer mesh) {
        ScopeComposition.drawLensSurface(mesh);
    }

    @Redirect(
            method = "drawLens",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/client/resource/pojo/display/attachment/ScopeLensConfig;getVignetteStrength()F"))
    private static float scopefix$adjustVignette(ScopeLensConfig config) {
        float strength = config.getVignetteStrength();
        return OculusCompat.isUsingRenderPack() ? strength * ScopeFix.lensVignetteMultiplier() : strength;
    }
}
