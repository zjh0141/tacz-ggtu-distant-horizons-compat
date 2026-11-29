package scopefix;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod("ggtu_tacz_scopefix")
public final class ScopeFix {
    static final ForgeConfigSpec.DoubleValue LENS_VIGNETTE_MULTIPLIER;

    private static final ForgeConfigSpec CLIENT_CONFIG;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        LENS_VIGNETTE_MULTIPLIER = builder
                .comment("Strength multiplier for the TaCZ lens-edge vignette when an Oculus shader pack is active.",
                        "1.0 keeps the scope's original shading, 0.0 disables the vignette.")
                .defineInRange("lensVignetteMultiplier", 0.6, 0.0, 1.0);
        CLIENT_CONFIG = builder.build();
    }

    public ScopeFix() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_CONFIG);
    }

    public static float lensVignetteMultiplier() {
        return LENS_VIGNETTE_MULTIPLIER.get().floatValue();
    }
}
