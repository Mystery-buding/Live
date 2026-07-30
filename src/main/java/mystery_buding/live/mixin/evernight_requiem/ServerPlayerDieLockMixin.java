package mystery_buding.live.mixin.evernight_requiem;

import mystery_buding.live.util.LiveDoomedEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerDieLockMixin {

    /**
     * 专门拦截 ServerPlayer 的 die 方法。
     * ServerPlayer 会在调用 super.die() 之前广播全服死亡消息，
     * 所以必须在这里（HEAD）进行拦截，没收它发第二次通用死亡消息的权利。
     */
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void live$lockServerPlayerDieOnce(DamageSource cause, CallbackInfo ci) {
        LiveDoomedEntity doomed = (LiveDoomedEntity) this;

        if (doomed.live$isDoomed()) {
            if (doomed.live$hasDiedOnce()) {
                // 已经死过，没收后续的死亡消息广播
                ci.cancel();
            } else {
                // 关键：在 ServerPlayer.die 方法体执行之前，先把 source 写入 CombatTracker。
                // ServerPlayer.die 方法体内会调用 getCombatTracker().getDeathMessage()
                // 来广播全服死亡消息，这个调用发生在 super.die()（LivingEntity.die）之前。
                // 如果 recordDamage 放在 LivingEntity.die 的 HEAD（TickLockMixin），
                // 那时 getDeathMessage() 早已执行完，CombatTracker 还是空的，
                // 死亡消息只会输出 "X 死了" 而看不到击杀者。
                // 必须在这里提前写入，getDeathMessage() 才能拿到带 entity 的 source。
                ((LivingEntity) (Object) this).getCombatTracker().recordDamage(cause, Float.MAX_VALUE);
            }
        }
    }
}