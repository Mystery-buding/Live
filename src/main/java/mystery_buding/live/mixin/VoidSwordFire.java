package mystery_buding.live.mixin;

import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class VoidSwordFire {

    @Shadow int litTime;           // 炉子当前的残余燃烧时间
    @Shadow int litDuration;       // 这堆火的总燃烧时间上限
    @Shadow int cookingProgress;   // 当前物品的烧炼进度
    @Shadow int cookingTotalTime;  // 烧完当前物品所需的总时间

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void checkExclusiveWoodSwordFire(Level level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity blockEntity, CallbackInfo ci) {
        VoidSwordFire mixinEntity = (VoidSwordFire) (Object) blockEntity;

        ItemStack fuelStack = blockEntity.getItem(1);

        if (fuelStack.getItem() instanceof VoidSword) {
            blockEntity.getPersistentData().putBoolean("IsWoodSwordFire", true);
            mixinEntity.litTime = 32767;
            mixinEntity.litDuration = 32767;
        }

        if (blockEntity.getPersistentData().getBoolean("IsWoodSwordFire")) {

            if (state.hasProperty(AbstractFurnaceBlock.LIT) && !state.getValue(AbstractFurnaceBlock.LIT)) {
                level.setBlock(pos, state.setValue(AbstractFurnaceBlock.LIT, true), 3);
            }

            if (mixinEntity.litTime > 0) {
                mixinEntity.litDuration = 32767;
            } else {
                blockEntity.getPersistentData().putBoolean("IsWoodSwordFire", false);
            }
            if (mixinEntity.cookingTotalTime > 0 && mixinEntity.cookingProgress < mixinEntity.cookingTotalTime) {
                mixinEntity.cookingProgress = mixinEntity.cookingTotalTime - 1;
            }
        }
    }
}