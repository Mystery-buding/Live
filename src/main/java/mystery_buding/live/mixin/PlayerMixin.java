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
                // 建议：直接改血和死亡逻辑最好只在服务端运行以防止客户端出现“幽灵实体”
                if (!livingTarget.level().isClientSide()) {
                    float voidDamage = livingTarget.getMaxHealth() < 20.0f ? 9999999.0f : livingTarget.getMaxHealth() * 0.5f;
                    livingTarget.setHealth(livingTarget.getHealth() - voidDamage);
                    livingTarget.invulnerableTime = 0;
                    livingTarget.level().broadcastEntityEvent(livingTarget, (byte) 2);

                    // 击杀生物获得当前最大经验值的50%经验
                    if (livingTarget.getHealth() <= 0.0F) {
                        livingTarget.die(source);
                        int bonusXp = player.getXpNeededForNextLevel() / 2;
                        // 修复点：在这里进行类型匹配判断，确保只在 ServerLevel 生成经验球
                        if (bonusXp > 0 && livingTarget.level() instanceof ServerLevel serverLevel) {
                            ExperienceOrb.award(serverLevel, livingTarget.position(), bonusXp);
                        }
                    }
                }
            } else {
                if (!target.level().isClientSide()) {
                    target.kill();
                }
            }
            return true;
        }

        return hurtResult;
    }
}