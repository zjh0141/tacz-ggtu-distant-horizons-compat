package scopefix;

import com.maxim.resolutionscaler.TemporalUpscalerConfig;
import com.maxim.resolutionscaler.compat.IrisCompat;
import com.tacz.guns.compat.ar.ARCompat;
import net.minecraftforge.fml.ModList;
import org.slf4j.LoggerFactory;

public final class OpticPipeline {
    private static boolean loggedFallback;

    private OpticPipeline() {
    }

    public static void render(Runnable draw) {
        if (!ARCompat.shouldAccelerate() || !ModList.get().isLoaded("resolutionscaler")
                || !TemporalUpscalerConfig.get().isUpscalingEnabled() || !IrisCompat.isShaderPackInUse()) {
            draw.run();
            return;
        }
        if (!loggedFallback) {
            loggedFallback = true;
            LoggerFactory.getLogger("GGTUTaCZScopeFix").info(
                    "Using TaCZ standard optic rendering for the scaled shader frame");
        }
        ARCompat.disableAcceleration();
        try {
            draw.run();
        } finally {
            ARCompat.resetAcceleration();
        }
    }
}
