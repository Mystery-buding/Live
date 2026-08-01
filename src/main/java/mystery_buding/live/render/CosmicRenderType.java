package mystery_buding.live.render;

import mystery_buding.live.Live;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public abstract class CosmicRenderType extends RenderType {

    public CosmicRenderType(String pName, VertexFormat pFormat, VertexFormat.Mode pMode, int pBufferSize, boolean pAffectsCrumbling, boolean pSortOnUpload, Runnable pSetupState, Runnable pClearState) {
        super(pName, pFormat, pMode, pBufferSize, pAffectsCrumbling, pSortOnUpload, pSetupState, pClearState);
    }

    private static final RenderStateShard.LayeringStateShard SHADER_LAYER_DEPTH_BIAS = new RenderStateShard.LayeringStateShard(
            "live_shader_layer_depth_bias",
            () -> {
                RenderSystem.polygonOffset(-1.0F, -32.0F);
                RenderSystem.enablePolygonOffset();
            },
            () -> {
                RenderSystem.polygonOffset(0.0F, 0.0F);
                RenderSystem.disablePolygonOffset();
            }
    );

    public static final RenderType COSMIC = RenderType.create(
            new ResourceLocation(Live.MODID, "cosmic").toString(),
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            2097152,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.cosmicShader))
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(BLOCK_SHEET)
                    .setCullState(RenderType.NO_CULL)        // 双面渲染：第三人称转到背面也可见
                    .setLayeringState(SHADER_LAYER_DEPTH_BIAS)
                    .setOutputState(MAIN_TARGET)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(true)
    );

    public static final RenderType COSMIC_AFTER_LEVEL = RenderType.create(
            new ResourceLocation(Live.MODID, "cosmic_after_level").toString(),
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            2097152,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.cosmicShader))
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(BLOCK_SHEET)
                    .setLayeringState(SHADER_LAYER_DEPTH_BIAS)
                    .setOutputState(MAIN_TARGET)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    public static final RenderType COSMIC_HAND_AFTER_LEVEL = RenderType.create(
            new ResourceLocation(Live.MODID, "cosmic_hand_after_level").toString(),
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            2097152,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.cosmicShader))
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(BLOCK_SHEET)
                    .setOutputState(MAIN_TARGET)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    /** 结界液态玻璃 + 折射层：采样"背后场景"做折射，双面绘制。 */
    public static final RenderType LIQUID_GLASS_WARD = RenderType.create(
            new ResourceLocation(Live.MODID, "liquid_glass_ward").toString(),
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            256,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.liquidGlassWardShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setOutputState(MAIN_TARGET)
                    .createCompositeState(false)
    );

    /** 六芒星：透明填充、双面可见、不写深度（不遮挡后方物体） */
    public static final RenderType HEXAGRAM = RenderType.create(
            new ResourceLocation(Live.MODID, "hexagram").toString(),
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLES,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    /** 六芒星星空版：使用 cosmic 着色器，BLOCK 顶点格式，双面可见、不写深度 */
    public static final RenderType HEXAGRAM_COSMIC = RenderType.create(
            new ResourceLocation(Live.MODID, "hexagram_cosmic").toString(),
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.TRIANGLES,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.cosmicShader))
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(BLOCK_SHEET)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    /** 六芒星星空版（光影延迟渲染）：输出到主目标、深度偏移、双面可见 */
    public static final RenderType HEXAGRAM_COSMIC_AFTER_LEVEL = RenderType.create(
            new ResourceLocation(Live.MODID, "hexagram_cosmic_after_level").toString(),
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.TRIANGLES,
            256,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> CosmicShaders.cosmicShader))
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setLightmapState(LIGHTMAP)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setTextureState(BLOCK_SHEET)
                    .setLayeringState(SHADER_LAYER_DEPTH_BIAS)
                    .setOutputState(MAIN_TARGET)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

}
