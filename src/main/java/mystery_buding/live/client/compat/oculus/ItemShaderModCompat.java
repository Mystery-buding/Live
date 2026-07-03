package mystery_buding.live.client.compat.oculus;

import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.fml.ModList;

public final class ItemShaderModCompat {

    private static final boolean OCULUS_LOADED    = ModList.get().isLoaded("oculus");
    private static final boolean EMBEDDIUM_LOADED = ModList.get().isLoaded("embeddium");

    public static boolean isOculusShaderPackActive() {
        if (!OCULUS_LOADED) {
            return false;
        }
        try {
            Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object api = apiClass.getMethod("getInstance").invoke(null);
            Object active = apiClass.getMethod("isShaderPackInUse").invoke(api);
            return Boolean.TRUE.equals(active);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    public static boolean isOculusEmbeddiumActive() {
        return OCULUS_LOADED && EMBEDDIUM_LOADED;
    }

    public static boolean shouldDeferItemShaderLayer(ItemDisplayContext context) {
        if (!isOculusShaderPackActive()) {
            return false;
        }
        return context != ItemDisplayContext.GUI;
    }

    private ItemShaderModCompat() {}
}
