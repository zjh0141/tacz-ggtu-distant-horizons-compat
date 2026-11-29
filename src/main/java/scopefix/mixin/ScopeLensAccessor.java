package scopefix.mixin;

import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ScopeLensRenderer.class, remap = false)
public interface ScopeLensAccessor {
    @Accessor("LENSES")
    static List<?> scopefix$getPendingLenses() {
        throw new AssertionError("Mixin accessor was not transformed");
    }
}
