package mystery_buding.live.mixin.renderer;

import mystery_buding.live.client.cosmic.BakedModelRendererBase;
import mystery_buding.live.client.cosmic.CosmicGlitchRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight, int packedOverlay, BakedModel model, CallbackInfo ci) {
        if (model instanceof BakedModelRendererBase renderer) {
            ci.cancel();
            poseStack.pushPose();
            model = net.minecraftforge.client.ForgeHooksClient.handleCameraTransforms(poseStack, model, context, leftHand);
            poseStack.translate(-0.5F, -0.5F, -0.5F);

            CosmicGlitchRenderer.applyGlitch(poseStack, stack, context);

            renderer.render(stack, context, leftHand, poseStack, multiBufferSource, packedLight, packedOverlay, model);

            poseStack.popPose();
        }
    }
}