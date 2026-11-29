package scopefix;

import com.maxim.resolutionscaler.compat.IrisCompat;
import com.maxim.resolutionscaler.render.GpuCompat;
import com.mojang.blaze3d.pipeline.TextureTarget;
import org.slf4j.LoggerFactory;

public final class ScaledStencil {
    // The factory calls the base target constructor synchronously on the render thread.
    private static boolean pending;

    private ScaledStencil() {
    }

    public static TextureTarget createTarget(String name, int width, int height, boolean depth) {
        boolean previous = pending;
        boolean needsStencil = depth && IrisCompat.isShaderPackInUse();
        pending = needsStencil;
        try {
            TextureTarget target = GpuCompat.createTarget(name, width, height, depth);
            if (needsStencil) {
                LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                        "Allocated scaled target {}x{} with initial stencil={}",
                        width, height, target.isStencilEnabled());
            }
            return target;
        } finally {
            pending = previous;
        }
    }

    public static boolean takeRequest() {
        boolean requested = pending;
        pending = false;
        return requested;
    }
}
