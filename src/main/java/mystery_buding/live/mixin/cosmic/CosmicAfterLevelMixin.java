package mystery_buding.live.mixin.cosmic;

import com.mojang.blaze3d.vertex.PoseStack;
import mystery_buding.live.client.compat.oculus.CosmicItemLateRenderQueue;
import mystery_buding.live.client.compat.oculus.ItemShaderModCompat;
import mystery_buding.live.item.evernight_requiem.EvernightRequiemWorldRenderer;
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
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void live$renderCosmicAfterHand(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        if (ItemShaderModCompat.isOculusShaderPackActive()) {
            CosmicItemLateRenderQueue.renderAll();
            // 光影包激活时，永夜挽歌的世界光环也延迟到主帧缓冲重绘，绕开其延迟合成裁剪
            EvernightRequiemWorldRenderer.drawDeferredAura(partialTick);
        }
    }
}
