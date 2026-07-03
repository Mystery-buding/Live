package mystery_buding.live.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import mystery_buding.live.Live;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import com.mojang.blaze3d.shaders.Uniform;
import java.io.IOException;
import java.lang.reflect.Method;

import net.minecraft.client.renderer.texture.TextureAtlas;

public class CosmicShaders {
    public static ShaderInstance cosmicShader;
    public static Uniform timeUniform;
    public static Uniform yawUniform;
    public static Uniform pitchUniform;
    public static Uniform externalScaleUniform;
    public static Uniform opacityUniform;
    public static Uniform cosmicuvsUniform;

    public static boolean cosmicInventoryRender = false;

    public static float[] COSMIC_UVS = new float[48];
    public static TextureAtlasSprite[] COSMIC_SPRITES = new TextureAtlasSprite[12];

    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Live.MODID, "cosmic"), DefaultVertexFormat.BLOCK),
                    shader -> {
                        cosmicShader = shader;
                        timeUniform = shader.getUniform("time");
                        yawUniform = shader.getUniform("yaw");
                        pitchUniform = shader.getUniform("pitch");
                        externalScaleUniform = shader.getUniform("externalScale");
                        opacityUniform = shader.getUniform("opacity");
                        cosmicuvsUniform = shader.getUniform("cosmicuvs");
                    }
            );
        } catch (IOException e) {
            throw new RuntimeException("无法加载 Cosmic 着色器！请检查 assets/live/shaders/core/ 目录下的文件是否完整和正确。", e);
        }
    }

    public static void onTextureAtlasStitched(TextureStitchEvent event) {
        if (!event.getAtlas().location().equals(InventoryMenu.BLOCK_ATLAS)) return;
        TextureAtlas atlas = event.getAtlas();

        for (int i = 0; i < COSMIC_SPRITES.length; i++) {
            COSMIC_SPRITES[i] = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(Live.MODID, "shader/cosmic_" + i));
            COSMIC_UVS[i * 4 + 0] = COSMIC_SPRITES[i].getU0();
            COSMIC_UVS[i * 4 + 1] = COSMIC_SPRITES[i].getV0();
            COSMIC_UVS[i * 4 + 2] = COSMIC_SPRITES[i].getU1();
            COSMIC_UVS[i * 4 + 3] = COSMIC_SPRITES[i].getV1();
        }
    }

    private static volatile Method markSpriteActiveMethod;
    private static volatile boolean markSpriteActiveResolved;

    private static void resolveMarkSpriteActive() {
        if (!markSpriteActiveResolved) {
            try {
                markSpriteActiveMethod = Class.forName("me.jellysquid.mods.sodium.client.render.texture.SpriteUtil")
                        .getMethod("markSpriteActive", TextureAtlasSprite.class);
            } catch (Throwable ignored) {
            }
            markSpriteActiveResolved = true;
        }
    }

    public static void markCosmicSpritesActive() {
        resolveMarkSpriteActive();
        if (markSpriteActiveMethod == null) return;
        try {
            for (TextureAtlasSprite sprite : COSMIC_SPRITES) {
                if (sprite != null) {
                    markSpriteActiveMethod.invoke(null, sprite);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
