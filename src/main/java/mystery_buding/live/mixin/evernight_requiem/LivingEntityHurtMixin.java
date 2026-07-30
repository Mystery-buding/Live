package mystery_buding.live.mixin.evernight_requiem;

import mystery_buding.live.death.CosmicDeathManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityHurtMixin {

    /**
     * 拦截实体的 hurt 方法。
     * 只要受到伤害，就先让 CosmicDeathManager 掌眼。
     */
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void live$interceptHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;

        // 丢给你的管理器处理
        boolean executedKill = CosmicDeathManager.handleCosmicDamage(target, source, amount);

        // 正如你注释所说：如果已执行击杀，阻止后续受伤逻辑[cite: 14]
        if (executedKill) {
            // 因为 hurt() 返回的是 boolean，所以用 setReturnValue(false) 并 cancel
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}