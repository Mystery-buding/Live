package mystery_buding.live.client.cosmic;

import mystery_buding.live.client.compat.oculus.CosmicItemLateRenderQueue;
import mystery_buding.live.client.compat.oculus.ItemShaderModCompat;
import mystery_buding.live.client.itemoutline.ItemOutlineDispatcher;
import mystery_buding.live.client.itemoutline.ItemOutlinePostProcessor;
import mystery_buding.live.client.itemoutline.ItemRenderCompatibilityContext;
import mystery_buding.live.render.CosmicRenderType;
import mystery_buding.live.render.CosmicRenderUtils;
import mystery_buding.live.render.CosmicShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Function;

public class BakedModelCosmic extends BakedModelRendererBase {

    private final ResourceLocation maskTexture;

    public BakedModelCosmic(BakedModel inner, ResourceLocation maskTexture) {
        super(inner);
        this.maskTexture = maskTexture;
    }

    @Override
    public void render(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, int packedOverlay, BakedModel model) {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        TextureAtlas blockAtlas = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);

        ItemRenderCompatibilityContext.beginItemRender(context);
        try {
            ItemOutlineDispatcher.renderIfNeeded(itemRenderer, stack, context, poseStack, model);

            Function<BakedQuad, Integer> colorizer = CosmicGlitchRenderer.getColorizer(stack);

            for (BakedModel pass : model.getRenderPasses(stack, true)) {
                for (RenderType renderType : pass.getRenderTypes(stack, true)) {
                    VertexConsumer consumer = multiBufferSource.getBuffer(renderType);
                    if (colorizer != null) {
                        renderModelWithColorizer(pass, poseStack, consumer, packedLight, packedOverlay, colorizer);
                    } else {
                        itemRenderer.renderModelLists(pass, stack, packedLight, packedOverlay, poseStack, consumer);
                    }
                }
            }

            if (multiBufferSource instanceof MultiBufferSource.BufferSource bufferSource) {
                bufferSource.endBatch();
            }

            if (!CosmicShaders.cosmicInventoryRender && ItemShaderModCompat.shouldDeferItemShaderLayer(context)) {
                if (CosmicShaders.cosmicShader != null) {
                    CosmicItemLateRenderQueue.enqueue(this, stack, context, poseStack, packedLight, packedOverlay, model);
                }
                return;
            }

            renderShaderLayer(stack, context, poseStack, multiBufferSource, packedLight, packedOverlay, model, false);
        } finally {
            ItemOutlinePostProcessor.compositeItemMaskIfActive(context);
            ItemRenderCompatibilityContext.endItemRender();
        }
    }

    public void renderShaderLayer(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, int packedOverlay, BakedModel model, boolean lateRender) {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        TextureAtlas blockAtlas = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);

        if (!lateRender) {
            mc.getMainRenderTarget().bindWrite(false);
            RenderSystem.disableScissor();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.defaultBlendFunc();
        }

        CosmicShaders.markCosmicSpritesActive();

        float yaw   = 0.0F;
        float pitch = 0.0F;
        float scale = 1.0F;

        if (CosmicShaders.cosmicInventoryRender || context == ItemDisplayContext.GUI) {
            scale = 100.0F;
        } else if (mc.player != null) {
            yaw   =  (float) (mc.player.getYRot() * 2.0F * Math.PI / 360.0);
            pitch = -(float) (mc.player.getXRot() * 2.0F * Math.PI / 360.0);
        }

        if (CosmicShaders.timeUniform != null) {
            float timeValue = (float) (mc.level.getGameTime() % Integer.MAX_VALUE);
            CosmicShaders.timeUniform.set(timeValue);
        }
        if (CosmicShaders.yawUniform != null)         CosmicShaders.yawUniform.set(yaw);
        if (CosmicShaders.pitchUniform != null)       CosmicShaders.pitchUniform.set(pitch);
        if (CosmicShaders.externalScaleUniform != null) CosmicShaders.externalScaleUniform.set(scale);
        if (CosmicShaders.opacityUniform != null)     CosmicShaders.opacityUniform.set(1.0F);
        if (CosmicShaders.cosmicuvsUniform != null)   CosmicShaders.cosmicuvsUniform.set(CosmicShaders.COSMIC_UVS);

        RenderType renderType = lateRender ? lateRenderType(context) : CosmicRenderType.COSMIC;
        TextureAtlasSprite maskSprite = blockAtlas.getSprite(maskTexture);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);
        itemRenderer.renderQuadList(poseStack, vertexConsumer, CosmicRenderUtils.bakeItem(maskSprite), stack, packedLight, packedOverlay);

        if (!lateRender && multiBufferSource instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(renderType);
        }
    }

    private static RenderType lateRenderType(ItemDisplayContext context) {
        boolean firstPerson = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        return firstPerson ? CosmicRenderType.COSMIC_HAND_AFTER_LEVEL : CosmicRenderType.COSMIC_AFTER_LEVEL;
    }

    private static final RandomSource GLITCH_QUAD_RANDOM = RandomSource.create();

    private static void renderModelWithColorizer(BakedModel model, PoseStack poseStack, VertexConsumer consumer,
                                                 int packedLight, int packedOverlay, Function<BakedQuad, Integer> colorizer) {
        PoseStack.Pose pose = poseStack.last();
        for (Direction face : Direction.values()) {
            GLITCH_QUAD_RANDOM.setSeed(42);
            renderQuadsWithColorizer(pose, consumer, model.getQuads(null, face, GLITCH_QUAD_RANDOM),
                    packedLight, packedOverlay, colorizer);
        }
        GLITCH_QUAD_RANDOM.setSeed(42);
        renderQuadsWithColorizer(pose, consumer, model.getQuads(null, null, GLITCH_QUAD_RANDOM),
                packedLight, packedOverlay, colorizer);
    }

    private static void renderQuadsWithColorizer(PoseStack.Pose pose, VertexConsumer consumer, List<BakedQuad> quads,
                                                 int packedLight, int packedOverlay, Function<BakedQuad, Integer> colorizer) {
        for (BakedQuad quad : quads) {
            int color = colorizer.apply(quad);
            float r = ((color >> 16) & 0xFF) / 255f;
            float g = ((color >> 8) & 0xFF) / 255f;
            float b = (color & 0xFF) / 255f;
            float a = ((color >> 24) & 0xFF) / 255f;
            consumer.putBulkData(pose, quad, r, g, b, a, packedLight, packedOverlay, true);
        }
    }
}
