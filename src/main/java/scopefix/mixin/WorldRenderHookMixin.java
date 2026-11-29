package scopefix.mixin;

import com.maxim.resolutionscaler.compat.IrisCompat;
import com.maxim.resolutionscaler.render.AsyncPresenter;
import com.maxim.resolutionscaler.render.Denoiser;
import com.maxim.resolutionscaler.render.FrameGenerator;
import com.maxim.resolutionscaler.render.FramePacer;
import com.maxim.resolutionscaler.render.GeometryHistory;
import com.maxim.resolutionscaler.render.TemporalJitter;
import com.maxim.resolutionscaler.render.WorldRenderHook;
import scopefix.ScaledStencil;
import com.mojang.blaze3d.pipeline.TextureTarget;
import scopefix.ScopeComposition;
import net.minecraft.client.Minecraft;
import net.irisshaders.iris.Iris;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = WorldRenderHook.class, remap = false)
abstract class WorldRenderHookMixin {
    @Shadow
    private static TextureTarget worldTarget;
    @Shadow
    private static boolean hasPrevFrame;
    @Shadow
    private static boolean hasAccumFrame;

    @Unique
    private static int scopefix$pipelineVersion = -1;

    @Shadow
    private static void releaseWorldTarget() {
        throw new AssertionError("Mixin shadow was not transformed");
    }

    @Inject(method = "beforeLevelRenderUnguarded(DDD)V", at = @At("HEAD"))
    private static void scopefix$resetAfterShaderReload(double x, double y, double z, CallbackInfo info) {
        int version = Iris.getPipelineManager().getVersionCounterForSodiumShaderReload();
        int previousVersion = scopefix$pipelineVersion;
        scopefix$pipelineVersion = version;
        if (previousVersion == -1 || previousVersion == version) {
            return;
        }

        AsyncPresenter.drain();
        FramePacer.handOffMids();
        FrameGenerator.invalidate();
        hasPrevFrame = false;
        hasAccumFrame = false;
        TemporalJitter.reset();
        GeometryHistory.release();
        Denoiser.release();
        if (worldTarget != null && Minecraft.m_91087_().m_91385_() != worldTarget) {
            releaseWorldTarget();
        }
        LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                "Reset GGTU render targets and history after Oculus pipeline reload ({} -> {})",
                previousVersion, version);
    }

    @Inject(method = "ensureWorldTarget(IIF)V", at = @At("HEAD"))
    private static void scopefix$replaceOldDepthTarget(int width, int height, float scale, CallbackInfo info) {
        if (worldTarget != null && !worldTarget.isStencilEnabled() && IrisCompat.isShaderPackInUse()) {
            // Shader enable can reuse a target previously allocated without a stencil.
            releaseWorldTarget();
        }
    }

    @Redirect(method = "ensureWorldTarget(IIF)V", at = @At(
            value = "INVOKE",
            target = "Lcom/maxim/resolutionscaler/render/GpuCompat;createTarget(Ljava/lang/String;IIZ)Lcom/mojang/blaze3d/pipeline/TextureTarget;"))
    private static TextureTarget scopefix$allocateScaledTarget(String name, int width, int height, boolean depth) {
        return ScaledStencil.createTarget(name, width, height, depth);
    }

    @Unique
    private static boolean scopefix$loggedComposition;

    @Inject(
            method = "afterLevelRenderUnguarded()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/maxim/resolutionscaler/compat/VersionCompat;setMainTarget(Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/pipeline/RenderTarget;)V"))
    private static void scopefix$composeBeforeUpscaling(CallbackInfo info) {
        if (worldTarget == null || Minecraft.m_91087_().m_91385_() != worldTarget
                || !IrisCompat.isShaderPackInUse()) {
            return;
        }
        int pending = ScopeLensAccessor.scopefix$getPendingLenses().size();
        if (pending == 0) {
            return;
        }

        // Captures contain a stencil mask in the scaled target's coordinate space.
        ScopeComposition.renderScaled(worldTarget);
        if (!scopefix$loggedComposition) {
            scopefix$loggedComposition = true;
            LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                    "Composited {} TaCZ scope lens capture(s) at {}x{} before upscaling",
                    pending, worldTarget.f_83915_, worldTarget.f_83916_);
        }
    }
}
