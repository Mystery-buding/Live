package mystery_buding.live.mixin.evernight_requiem;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    // 强行暴露出 protected 字段 lastHurtByPlayerTime 的写入权限
    @Accessor("lastHurtByPlayerTime")
    void live$setLastHurtByPlayerTime(int time);

    // 暴露 protected boolean dead 字段的写入权限：
    //  die 之前置 false，防原版 die() 因 this.dead 提前 return（已死早退）；
    //  die 之后置 true，防止其他 mod 在 LivingDeathEvent 里二次调用 die() 改写掉落表。
    @Accessor("dead")
    void live$setDead(boolean value);

    // 暴露 protected getHurtSound，用于在绕过 hurt 时手动播放生物受击音效
    @Invoker("getHurtSound")
    SoundEvent live$getHurtSound(DamageSource source);
}