package mystery_buding.live.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import mystery_buding.live.Live;
import net.minecraft.client.Minecraft;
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

    public static float[] COSMIC_UVS = new float[40];
    public static TextureAtlasSprite[] COSMIC_SPRITES = new TextureAtlasSprite[10];

    // ---- 液态玻璃 tooltip shader ----
    public static ShaderInstance liquidGlassShader;
    public static Uniform lgRect;
    public static Uniform lgRadius;

    // ---- 结界液态玻璃 + 折射层 shader ----
    public static ShaderInstance liquidGlassWardShader;
    public static Uniform lgWardTime;
    public static Uniform lgWardResolution;

    // ---- 血条 shader（必须在启动时注册，不能渲染时懒加载，否则构造失败会退化成固定满格红条）----
    public static ShaderInstance healthBarShader;

    /** 折射层用的场景抓取离屏缓冲（保存“结界背后”的画面）。
     *  RenderTarget 是抽象类，这里用具体的 TextureTarget（专为“渲染进纹理再采样”设计）。 */
    public static RenderTarget refractionTarget = null;

    // GL 常量（避免引入 lwjgl 依赖）
    private static final int GL_TEXTURE_2D = 3553;
    private static final int GL_CLAMP_TO_EDGE = 33071;
    private static final int GL_TEXTURE_WRAP_S = 10242;
    private static final int GL_TEXTURE_WRAP_T = 10243;
    private static final int GL_LINEAR = 9729;   // 线性过滤，折射更平滑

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
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Live.MODID, "liquid_glass"), DefaultVertexFormat.POSITION_TEX),
                    shader -> {
                        liquidGlassShader = shader;
                        lgRect = shader.getUniform("Rect");
                        lgRadius = shader.getUniform("Radius");
                    }
            );
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Live.MODID, "liquid_glass_ward"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> {
                        liquidGlassWardShader = shader;
                        lgWardTime = shader.getUniform("Time");
                        lgWardResolution = shader.getUniform("Resolution");
                    }
            );
            event.registerShader(
                    new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Live.MODID, "health_bar"), DefaultVertexFormat.POSITION_TEX),
                    shader -> { healthBarShader = shader; }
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

    /**
     * 在绘制结界之前调用：把当前主帧缓冲（即“结界背后”已经渲染好的世界）
     * 拷贝进离屏缓冲，供液态玻璃着色器做折射层采样。
     */
    public static void captureSceneForWard() {
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        if (main == null) return;

        if (refractionTarget == null) {
            // TextureTarget(宽, 高, useDepth, linearFiltering)
            // 折射层只需颜色附件（拷贝主帧缓冲的颜色），不需要深度缓冲；
            // 开启线性过滤让折射后的画面更平滑。
            refractionTarget = new TextureTarget(Math.max(main.width, 1), Math.max(main.height, 1), false, true);
        }
        int w = main.width;
        int h = main.height;
        if (refractionTarget.width != w || refractionTarget.height != h) {
            refractionTarget.resize(w, h, false);
            refractionTarget.setFilterMode(GL_LINEAR); // 9729 = GL_LINEAR，resize 后过滤模式会被重置，需重设
        }

        // 边缘用 CLAMP，避免屏幕边缘折射时把对面拉过来
        RenderSystem.bindTexture(refractionTarget.getColorTextureId());
        RenderSystem.texParameter(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        RenderSystem.texParameter(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

        // 把离屏场景缓冲作为“折射层”采样器动态绑定（窗口缩放会重建纹理，故每帧绑定）
        if (liquidGlassWardShader != null) {
            liquidGlassWardShader.setSampler("SceneTex", refractionTarget.getColorTextureId());
        }

        // 从主帧缓冲读取颜色 -> 拷进离屏纹理
        main.bindRead();
        RenderSystem.bindTexture(refractionTarget.getColorTextureId());
        GlStateManager._glCopyTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);
        main.bindWrite(false);
    }
}
