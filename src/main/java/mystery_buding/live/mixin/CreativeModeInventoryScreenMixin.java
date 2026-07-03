package mystery_buding.live.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {

    // 拦截在创造模式物品栏中点击、Shift点击生成物品的动作
    @Redirect(
            method = "slotClicked",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"
            ),
            require = 0
    )
    private int live$limitCreativeClick(ItemStack instance) {
        // instance.getItem().getMaxStackSize() 会返回物品未经修改的原始上限（比如64）
        return instance.getItem().getMaxStackSize();
    }
}