package scopefix.mixin;

import com.maxim.resolutionscaler.render.FrameGenerator;
import com.maxim.resolutionscaler.render.FramePacer;
import com.maxim.resolutionscaler.render.FramePresentHook;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scopefix.ScopeComposition;

@Pseudo
@Mixin(value = FramePresentHook.class, remap = false)
abstract class ScopeFramePresentMixin {
    @Unique
    private static boolean scopefix$useRealFrame;
    @Unique
    private static LocalPlayer scopefix$scopedPlayer;
    @Unique
    private static boolean scopefix$loggedRelease;

    @Inject(method = "presentFrame(Lcom/mojang/blaze3d/pipeline/RenderTarget;)V", at = @At("HEAD"))
    private static void scopefix$startPresentation(RenderTarget target, CallbackInfo info) {
        boolean drewLens = ScopeComposition.takeDrawnLens();
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (drewLens || scopefix$scopedPlayer != player) {
            scopefix$scopedPlayer = drewLens ? player : null;
        }

        scopefix$useRealFrame = drewLens || scopefix$scopedPlayer != null;
        if (!drewLens && scopefix$scopedPlayer != null) {
            if (!scopefix$loggedRelease) {
                scopefix$loggedRelease = true;
                LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                        "Presenting real frames through the TaCZ scope release animation");
            }
            // The previous tick must also be at rest to finish the interpolated animation.
            if (IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(0.0F) <= 0.0F) {
                scopefix$scopedPlayer = null;
            }
        }
    }

    @Redirect(
            method = "presentGenerated",
            at = @At(value = "INVOKE", target = "Lcom/maxim/resolutionscaler/render/FramePacer;generationWorthwhile()Z"))
    private static boolean scopefix$shouldInterpolate() {
        if (scopefix$useRealFrame) {
            // Let the next eligible frame seed generation with the settled, unaimed view.
            FrameGenerator.invalidate();
            return false;
        }
        return FramePacer.generationWorthwhile();
    }

    @Redirect(
            method = "presentGenerated",
            at = @At(value = "INVOKE", target = "Lcom/maxim/resolutionscaler/render/FramePacer;bypassAllowed()Z"))
    private static boolean scopefix$allowRealFrame() {
        return scopefix$useRealFrame || FramePacer.bypassAllowed();
    }
}
