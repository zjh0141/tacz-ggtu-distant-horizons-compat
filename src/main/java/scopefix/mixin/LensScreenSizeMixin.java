package scopefix.mixin;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.VertexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import scopefix.ScopeComposition;

@Mixin(value = VertexBuffer.class, remap = false)
abstract class LensScreenSizeMixin {
    @Redirect(
            method = "m_166876_(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/shaders/Uniform;m_7971_(FF)V"))
    private void scopefix$keepLensTargetSize(Uniform uniform, float width, float height) {
        ScopeComposition.setScreenSize(uniform, width, height);
    }
}
