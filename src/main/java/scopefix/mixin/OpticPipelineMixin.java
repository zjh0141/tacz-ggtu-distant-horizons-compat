package scopefix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import scopefix.OpticPipeline;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
abstract class OpticPipelineMixin {
    private static final String RENDER_ATTACHMENT =
            "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;"
            + "Lnet/minecraft/client/renderer/RenderType;IIFLnet/minecraft/client/renderer/MultiBufferSource;)V";
    private static final String MODEL = "Lcom/tacz/guns/client/model/BedrockAttachmentModel;";
    private static final String OPTIC_ARGS =
            "(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;"
            + "Lnet/minecraft/client/renderer/RenderType;IILnet/minecraft/client/renderer/MultiBufferSource;)V";

    @Shadow
    private void renderBoth(PoseStack pose, ItemDisplayContext context, RenderType type,
                            int light, int overlay, MultiBufferSource buffers) {
        throw new AssertionError("Mixin shadow was not transformed");
    }

    @Shadow
    private void renderScope(PoseStack pose, ItemDisplayContext context, RenderType type,
                             int light, int overlay, MultiBufferSource buffers) {
        throw new AssertionError("Mixin shadow was not transformed");
    }

    @Shadow
    private void renderSight(PoseStack pose, ItemDisplayContext context, RenderType type,
                             int light, int overlay, MultiBufferSource buffers) {
        throw new AssertionError("Mixin shadow was not transformed");
    }

    @Redirect(method = RENDER_ATTACHMENT, at = @At(value = "INVOKE", target = MODEL + "renderBoth" + OPTIC_ARGS))
    private void scopefix$renderBoth(BedrockAttachmentModel model, PoseStack pose, ItemDisplayContext context,
                                    RenderType type, int light, int overlay, MultiBufferSource buffers) {
        OpticPipeline.render(() -> renderBoth(pose, context, type, light, overlay, buffers));
    }

    @Redirect(method = RENDER_ATTACHMENT, at = @At(value = "INVOKE", target = MODEL + "renderScope" + OPTIC_ARGS))
    private void scopefix$renderScope(BedrockAttachmentModel model, PoseStack pose, ItemDisplayContext context,
                                     RenderType type, int light, int overlay, MultiBufferSource buffers) {
        OpticPipeline.render(() -> renderScope(pose, context, type, light, overlay, buffers));
    }

    @Redirect(method = RENDER_ATTACHMENT, at = @At(value = "INVOKE", target = MODEL + "renderSight" + OPTIC_ARGS))
    private void scopefix$renderSight(BedrockAttachmentModel model, PoseStack pose, ItemDisplayContext context,
                                     RenderType type, int light, int overlay, MultiBufferSource buffers) {
        OpticPipeline.render(() -> renderSight(pose, context, type, light, overlay, buffers));
    }
}
