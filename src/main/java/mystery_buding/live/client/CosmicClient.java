package mystery_buding.live.client;

import mystery_buding.live.client.cosmic.GeometryLoaderCosmic;
import mystery_buding.live.item.evernight_requiem.EvernightRequiemWorldRenderer;
import mystery_buding.live.render.CosmicShaders;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

public class CosmicClient {

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CosmicClient::onRegisterGeometryLoaders);
        modEventBus.addListener(CosmicClient::onRegisterShaders);
        modEventBus.addListener(CosmicClient::onTextureAtlasStitched);

        MinecraftForge.EVENT_BUS.addListener(CosmicClient::onScreenRenderPre);
        MinecraftForge.EVENT_BUS.addListener(CosmicClient::onScreenRenderPost);
        MinecraftForge.EVENT_BUS.addListener(EvernightRequiemWorldRenderer::onRenderLevel);
    }

    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("cosmic", new GeometryLoaderCosmic());
    }

    public static void onRegisterShaders(RegisterShadersEvent event) {
        CosmicShaders.onRegisterShaders(event);
    }

    public static void onTextureAtlasStitched(TextureStitchEvent event) {
        CosmicShaders.onTextureAtlasStitched(event);
    }

    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        CosmicShaders.cosmicInventoryRender = true;
    }

    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        CosmicShaders.cosmicInventoryRender = false;
    }
}
