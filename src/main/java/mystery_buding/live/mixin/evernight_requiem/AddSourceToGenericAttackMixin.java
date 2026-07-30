package mystery_buding.live.mixin.evernight_requiem;

import mystery_buding.live.damage.CosmicDamageTypes;
import mystery_buding.live.util.LiveDoomedEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class AddSourceToGenericAttackMixin {

    /**
     * 拦截 die 方法传入的伤害源。
     */
    @ModifyVariable(method = "die", at = @At("HEAD"), argsOnly = true)
    private DamageSource live$addSourceToDie(DamageSource originalSource) {
        return live$replaceSourceIfNeeded((LivingEntity) (Object) this, originalSource);
    }

    /**
     * 顺便拦截 hurt 方法传入的伤害源（防止其他模组在血量为0时调用 hurt 补刀）。
     */
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private DamageSource live$addSourceToHurt(DamageSource originalSource) {
        return live$replaceSourceIfNeeded((LivingEntity) (Object) this, originalSource);
    }

    private DamageSource live$replaceSourceIfNeeded(LivingEntity entity, DamageSource originalSource) {
        // 1. 检查这个实体是否是受我们这把剑影响的实体（使用了你提供的 LiveDoomedEntity 接口）
        if (entity instanceof LiveDoomedEntity doomed && doomed.live$isDoomed()) {

            // 2. 核心：如果当前的攻击“没有来源”（getEntity() == null），这就是你说的第二下空攻击
            if (originalSource.getEntity() == null) {

                // 3. 因为你在 CosmicDeathManager 里已经写了 target.setLastHurtByPlayer(player)，
                // 原版游戏会自动把这个玩家存到 getLastHurtByMob() 里，我们现在把它取出来。
                LivingEntity attacker = entity.getLastHurtByMob();

                if (attacker != null && attacker.getServer() != null) {
                    // 4. 偷天换日：用你存下来的这个真正的攻击者，重新构造一个带有来源的虚空伤害，替换掉原本没来源的！
                    return CosmicDamageTypes.create(attacker.getServer(), attacker);
                }
            }
        }
        // 如果不是上述情况，就原样返回，不影响游戏其他逻辑
        return originalSource;
    }
}