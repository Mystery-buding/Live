package mystery_buding.live.mixin;

import mystery_buding.live.VoidSword;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = -88888)
public abstract class LivingEntityMixin {

    @Shadow @Final private static EntityDataAccessor<Float> DATA_HEALTH_ID;
    @Shadow public abstract float getHealth();
    @Shadow public abstract void die(DamageSource damageSource);

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void live$defendGodSword(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (target instanceof Player player && source.is(DamageTypeTags.IS_PROJECTILE)) {
            boolean hasVoid = false;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    hasVoid = true;
                    break;
                }
            }
            if (hasVoid) cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void live$executeAbsoluteDamage(CallbackInfo ci) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (target.level().isClientSide) return;

        CompoundTag nbt = target.getPersistentData();

        if (nbt.getBoolean("Live_VoidHit")) {
            float pendingDamage = nbt.getFloat("Live_VoidPendingDamage");
            float currentHealth = this.getHealth();
            float newHealth = Math.max(0.0F, currentHealth - pendingDamage);

            target.getEntityData().set(DATA_HEALTH_ID, newHealth);

            nbt.putFloat("Live_VoidLock", newHealth);
            nbt.putBoolean("Live_VoidHit", false);
        }

        if (nbt.contains("Live_VoidLock")) {
            float lockedHealth = nbt.getFloat("Live_VoidLock");
            if (this.getHealth() > lockedHealth) {
                target.getEntityData().set(DATA_HEALTH_ID, lockedHealth);
            }
        }
    }
}