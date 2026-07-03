package mystery_buding.live.mixin;

import mystery_buding.live.VoidSword;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {

    // 1.拦截并取消冷却重置
    @Inject(method = "resetAttackStrengthTicker", at = @At("HEAD"), cancellable = true)
    private void live$cancelWoodSwordCooldown(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof VoidSword) {
            ci.cancel();
        }
    }

    // 2.拦截横扫攻击的伤害结算
    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean live$modifySweepingDamage(LivingEntity instance, DamageSource source, float originalAmount) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof VoidSword) {
            float realWeaponDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            return instance.hurt(source, realWeaponDamage);
        }
        return instance.hurt(source, originalAmount);
    }

    // 3.攻击创造模式
    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"
            )
    )

    //允许攻击无敌标签
    private boolean live$bypassCreativeInvulnerability(DamageSource instance, TagKey<DamageType> tagKey) {
        if (tagKey == DamageTypeTags.BYPASSES_INVULNERABILITY) {
            if (instance.getDirectEntity() instanceof Player attacker && attacker.getMainHandItem().getItem() instanceof VoidSword) {

                return true;
            }
        }
        return instance.is(tagKey);
    }

    //改血
    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean live$forceMainTargetDamage(Entity target, DamageSource source, float amount) {
        Player player = (Player) (Object) this;
        boolean isWoodSword = player.getMainHandItem().getItem() instanceof VoidSword;

        // 虚空剑对非生物实体（船、末地水晶等）造成10点固定伤害
        float damageAmount = amount;
        if (isWoodSword && !(target instanceof LivingEntity)) {
            damageAmount = 10.0f;
        }

        boolean hurtResult = target.hurt(source, damageAmount);
        if (!hurtResult && isWoodSword) {
            if (target instanceof LivingEntity livingTarget) {
                // 生物实体的伤害由 LivingEntityMixin 处理，此处为兜底
                // 最大生命值 < 20 直接秒杀，否则 50% 最大生命值
                float voidDamage = livingTarget.getMaxHealth() < 20.0f ? 9999999.0f : livingTarget.getMaxHealth() * 0.5f;
                livingTarget.setHealth(livingTarget.getHealth() - voidDamage);
                livingTarget.invulnerableTime = 0;
                livingTarget.level().broadcastEntityEvent(livingTarget, (byte) 2);

                if (livingTarget.getHealth() <= 0.0F) {
                    livingTarget.die(source);
                    // 虚空剑击杀：额外掉落当前等级升到下一级所需经验一半的经验球
                    int bonusXp = player.getXpNeededForNextLevel() / 2;
                    if (bonusXp > 0) {
                        ExperienceOrb.award((ServerLevel) livingTarget.level(), livingTarget.position(), bonusXp);
                    }
                }
            } else {
                target.kill();
            }
            return true;
        }

        return hurtResult;
    }
}
