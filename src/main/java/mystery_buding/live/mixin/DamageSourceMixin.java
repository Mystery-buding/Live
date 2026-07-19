package mystery_buding.live.mixin;

import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 虚空斩伤害类型
@Mixin(DamageSource.class)
public abstract class DamageSourceMixin {

    @Shadow public abstract Entity getDirectEntity();

    @Inject(method = "is", at = @At("HEAD"), cancellable = true)
    private void live$addVoidSwordTags(TagKey<DamageType> tagKey, CallbackInfoReturnable<Boolean> cir) {
        Entity attacker = this.getDirectEntity();

        if (attacker instanceof Player player && player.getMainHandItem().getItem() instanceof VoidSword) {

            if (tagKey == DamageTypeTags.BYPASSES_INVULNERABILITY ||     // 无视无敌
                    tagKey == DamageTypeTags.BYPASSES_ARMOR ||           // 无视护甲
                    tagKey == DamageTypeTags.BYPASSES_SHIELD ||          // 无视盾牌
                    tagKey == DamageTypeTags.BYPASSES_ENCHANTMENTS ||    // 无视附魔
                    tagKey == DamageTypeTags.BYPASSES_EFFECTS            // 无视魔法效果
            ) {
                cir.setReturnValue(true);
            }
        }
    }
}