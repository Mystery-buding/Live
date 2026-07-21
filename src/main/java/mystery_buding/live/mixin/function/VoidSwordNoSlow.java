package mystery_buding.live.mixin.function;

import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//禁止减速
@Mixin(Entity.class)
public abstract class VoidSwordNoSlow {

    @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
    private void cancelTerrainSlowness(BlockState state, Vec3 motionMultiplier, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    ci.cancel();
                    return;
                }
            }
        }
    }

    @Inject(method = "getBlockSpeedFactor", at = @At("HEAD"), cancellable = true)
    private void cancelBlockSpeedFactor(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof Player player) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    cir.setReturnValue(1.0F);
                    return;
                }
            }
        }
    }
}