package mystery_buding.live.mixin;

import mystery_buding.live.VoidSword;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 1)
public abstract class LivingEntityMixin {

    @Shadow protected int lastHurtByPlayerTime;
    @Shadow protected Player lastHurtByPlayer;
    @Shadow protected abstract void dropAllDeathLoot(DamageSource pDamageSource);
    @Shadow protected abstract void dropExperience();

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void live$absoluteGodSwordAttack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;

        // 防弹射物
        if (target instanceof Player player && source.is(DamageTypeTags.IS_PROJECTILE)) {
            boolean Void = false;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    Void = true;
                    break;
                }
            }
            if (Void) {
                cir.setReturnValue(false);
                return;
            }
        }

        if (source.getDirectEntity() instanceof Player attacker && attacker.getMainHandItem().getItem() instanceof VoidSword) {
            if (target.level().isClientSide) {
                cir.setReturnValue(true);
                return;
            }

            // 判断生命值是否小于20，小于就造成9999999.0f点伤害，否则造成目标生命值的50%伤害
            float voidDamage = target.getMaxHealth() < 20.0f ? 9999999.0f : target.getMaxHealth() * 0.5f;

            this.lastHurtByPlayerTime = 100;
            this.lastHurtByPlayer = attacker;
            target.getCombatTracker().recordDamage(source, voidDamage);

            target.setHealth(target.getHealth() - voidDamage);
            target.invulnerableTime = 0;
            target.hurtMarked = true;
            target.level().broadcastEntityEvent(target, (byte) 2);

            if (target.getHealth() <= 0.0F) {
                target.die(source);
                if (target.isAlive()) {
                    this.dropAllDeathLoot(source);
                    this.dropExperience();
                    target.remove(Entity.RemovalReason.KILLED);
                }
                // 虚空剑击杀：额外掉落当前等级升到下一级所需经验一半的经验球
                int bonusXp = attacker.getXpNeededForNextLevel() / 2;
                if (bonusXp > 0) {
                    ExperienceOrb.award((ServerLevel) target.level(), target.position(), bonusXp);
                }
            }
            cir.setReturnValue(true);
        }
    }
}
