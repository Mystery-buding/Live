package mystery_buding.live.mixin.cosmic;

import com.mojang.blaze3d.vertex.PoseStack;
import mystery_buding.live.client.compat.oculus.CosmicItemLateRenderQueue;
import mystery_buding.live.client.compat.oculus.HexagramLateRenderQueue;
import mystery_buding.live.client.compat.oculus.ItemShaderModCompat;
import mystery_buding.live.client.compat.oculus.RingLateRenderQueue;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GameRenderer.class, priority = 500)
public abstract class CosmicAfterLevelMixin {

    @Inject(method = "renderLevel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/GameRenderer;renderHand:Z", ordinal = 0))
    private void live$renderCosmicBeforeHand(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        if (ItemShaderModCompat.isOculusShaderPackActive()) {
            CosmicItemLateRenderQueue.renderNonFirstPerson();
            HexagramLateRenderQueue.renderAll();
            RingLateRenderQueue.renderAll();
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void live$renderCosmicAfterHand(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        if (ItemShaderModCompat.isOculusShaderPackActive()) {
            CosmicItemLateRenderQueue.renderAll();
            HexagramLateRenderQueue.renderAll();
            RingLateRenderQueue.renderAll();
        }
    }
}
