package mystery_buding.live.client;

import com.mojang.blaze3d.platform.InputConstants;
import mystery_buding.live.Live;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Live.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class AuraKeyBindings {

    public static final KeyMapping TOGGLE_DOMAIN_KEY = new KeyMapping(
            "key." + Live.MODID + ".toggle_domain",
            KeyConflictContext.IN_GAME,
            KeyModifier.SHIFT,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.category." + Live.MODID
    );

    /** Shift+T：切换陨石雨开关。 */
    public static final KeyMapping TOGGLE_METEOR_KEY = new KeyMapping(
            "key." + Live.MODID + ".toggle_meteor",
            KeyConflictContext.IN_GAME,
            KeyModifier.SHIFT,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_T,
            "key.category." + Live.MODID
    );

    @SubscribeEvent
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_DOMAIN_KEY);
        event.register(TOGGLE_METEOR_KEY);
    }
}