package mystery_buding.live.mixin.entity;

import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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

    private static DamageSource live$voidDamage(Player player, LivingEntity target) {
        return new DamageSource(
                target.level().registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(VoidSword.VOID_KILL),
                player
        );
    }

    @Inject(method = "resetAttackStrengthTicker", at = @At("HEAD"), cancellable = true)
    private void live$cancelWoodSwordCooldown(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof VoidSword) ci.cancel();
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void live$nukeEntityDefenses(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof VoidSword) {
            target.invulnerableTime = 0;
            if (target instanceof LivingEntity living) living.setAbsorptionAmount(0.0f);
        }
    }

    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/ForgeHooks;onPlayerAttackTarget(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)Z"),
            remap = false
    )
    private boolean live$bypassForgeAttackEvent(Player player, Entity target) {
        return player.getMainHandItem().getItem() instanceof VoidSword || net.minecraftforge.common.ForgeHooks.onPlayerAttackTarget(player, target);
    }

    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isAttackable()Z")
    )
    private boolean live$forceAttackable(Entity target) {
        Player player = (Player) (Object) this;
        return player.getMainHandItem().getItem() instanceof VoidSword || target.isAttackable();
    }

    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;skipAttackInteraction(Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean live$forceNoSkip(Entity target, Entity entity) {
        Player player = (Player) (Object) this;
        return !(player.getMainHandItem().getItem() instanceof VoidSword) && target.skipAttackInteraction(entity);
    }

    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean live$forceMainTargetDamage(Entity target, DamageSource originalSource, float amount) {
        Player player = (Player) (Object) this;
        if (!(player.getMainHandItem().getItem() instanceof VoidSword)) {
            return target.hurt(originalSource, amount);
        }

        if (target instanceof LivingEntity livingTarget) {
            if (livingTarget.level().isClientSide) return true;

            float maxHp = livingTarget.getMaxHealth();
            float voidDamage = maxHp < 100.0f ? 9999999.0f : maxHp * 0.5f;
            float newHealth = Math.max(0.0F, livingTarget.getHealth() - voidDamage);

            livingTarget.getPersistentData().putFloat("Live_VoidLock", newHealth);

            var maxHealthAttr = livingTarget.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.setBaseValue(Math.min(maxHealthAttr.getBaseValue(), newHealth));
            }

            livingTarget.setHealth(newHealth);
            livingTarget.invulnerableTime = 0;
            livingTarget.hurtMarked = true;

            if (newHealth <= 0.0F) {
                DamageSource voidSrc = live$voidDamage(player, livingTarget);
                livingTarget.getCombatTracker().recordDamage(voidSrc, voidDamage);
                livingTarget.die(voidSrc);
                livingTarget.deathTime = 19;
                int customExp = Math.max(1, player.getXpNeededForNextLevel() / 2);
                livingTarget.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                        livingTarget.level(),
                        livingTarget.getX(),
                        livingTarget.getY(),
                        livingTarget.getZ(),
                        customExp
                ));
            } else {
                livingTarget.level().broadcastEntityEvent(livingTarget, (byte) 2);
            }

            return true;
        }

        return target.hurt(originalSource, 999999.0f);
    }

    @Redirect(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean live$modifySweepingDamage(LivingEntity instance, DamageSource originalSource, float originalAmount) {
        Player player = (Player) (Object) this;
        if (player.getMainHandItem().getItem() instanceof VoidSword) {
            if (instance.level().isClientSide) return true;

            float voidDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float newHealth = Math.max(0.0F, instance.getHealth() - voidDamage);

            instance.getPersistentData().putFloat("Live_VoidLock", newHealth);

            var maxHealthAttr = instance.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.setBaseValue(Math.min(maxHealthAttr.getBaseValue(), newHealth));
            }

            instance.setHealth(newHealth);
            instance.invulnerableTime = 0;
            instance.hurtMarked = true;

            if (newHealth <= 0.0F) {
                DamageSource voidSrc = live$voidDamage(player, instance);
                instance.getCombatTracker().recordDamage(voidSrc, voidDamage);
                instance.die(voidSrc);
                instance.deathTime = 19;
                int customExp = Math.max(1, player.getXpNeededForNextLevel() / 2);
                instance.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(
                        instance.level(),
                        instance.getX(),
                        instance.getY(),
                        instance.getZ(),
                        customExp
                ));
            } else {
                instance.level().broadcastEntityEvent(instance, (byte) 2);
            }

            return true;
        }
        return instance.hurt(originalSource, originalAmount);
    }
}