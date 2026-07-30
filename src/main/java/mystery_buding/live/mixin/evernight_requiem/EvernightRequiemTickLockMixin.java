package mystery_buding.live.mixin.evernight_requiem;

import mystery_buding.live.death.RealHealthReader;
import mystery_buding.live.util.LiveDoomedEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class EvernightRequiemTickLockMixin implements LiveDoomedEntity {

    // 【核心】注入到对象内存中的私有变量，玩家重生（创建新实例）时绝对不会被克隆！
    @Unique
    private boolean live$isDoomed = false;

    @Unique
    private boolean live$hasDiedOnce = false;

    // 实现接口方法
    @Override
    public boolean live$isDoomed() { return this.live$isDoomed; }
    @Override
    public void live$setDoomed(boolean doomed) { this.live$isDoomed = doomed; }
    @Override
    public boolean live$hasDiedOnce() { return this.live$hasDiedOnce; }
    @Override
    public void live$setDiedOnce(boolean died) { this.live$hasDiedOnce = died; }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void live$lockDieOnce(DamageSource pDamageSource, CallbackInfo ci) {
        if (this.live$isDoomed) {
            if (this.live$hasDiedOnce) {
                ci.cancel(); // 已经死过，没收后续的掉落和事件
            } else {
                LivingEntity self = (LivingEntity) (Object) this;
                if (pDamageSource != null) {
                    self.getCombatTracker().recordDamage(pDamageSource, Float.MAX_VALUE);
                }
                this.live$hasDiedOnce = true;
            }
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void live$deathLockTick(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (this.live$isDoomed) {
            if (entity.isRemoved()) return;
            if (entity.deathTime >= 20) {
                this.live$isDoomed = false; // 解除诅咒
                this.live$hasDiedOnce = false;
                return;
            }

            // 无情压制 Boss 锁血
            entity.setHealth(0.0F);
            RealHealthReader.zeroAllHealth(entity);
            if (entity.deathTime < 20) {
                entity.deathTime++;
            }
        }
    }
}