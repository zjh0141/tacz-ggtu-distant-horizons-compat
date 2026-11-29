package scopefix;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import com.tacz.guns.compat.oculus.OculusCompat;
import org.slf4j.LoggerFactory;

public final class ScopeComposition {
    // All access is confined to the render thread.
    private static RenderTarget scaledTarget;
    private static boolean drawingLensSurface;
    private static boolean loggedDimensions;
    private static boolean drewLens;

    private ScopeComposition() {
    }

    public static void renderScaled(RenderTarget target) {
        RenderTarget previous = scaledTarget;
        scaledTarget = target;
        try {
            ScopeLensRenderer.render();
        } finally {
            scaledTarget = previous;
        }
    }

    public static void drawLensSurface(BufferBuilder.RenderedBuffer mesh) {
        boolean previous = drawingLensSurface;
        drawingLensSurface = scaledTarget != null;
        try {
            BufferUploader.m_231202_(mesh);
            drewLens |= drawingLensSurface || OculusCompat.isUsingRenderPack();
        } finally {
            drawingLensSurface = previous;
        }
    }

    public static boolean takeDrawnLens() {
        boolean drawn = drewLens;
        drewLens = false;
        return drawn;
    }

    public static void setScreenSize(Uniform uniform, float windowWidth, float windowHeight) {
        if (!drawingLensSurface) {
            uniform.m_7971_(windowWidth, windowHeight);
            return;
        }

        int width = scaledTarget.f_83915_;
        int height = scaledTarget.f_83916_;
        uniform.m_7971_(width, height);
        if (!loggedDimensions) {
            loggedDimensions = true;
            LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                    "TaCZ lens ScreenSize set to {}x{} (window {}x{})",
                    width, height, (int) windowWidth, (int) windowHeight);
        }
    }
}

