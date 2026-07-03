package mystery_buding.live.mixin;

import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {

    private static final int INFINITE_STACK_SIZE = 2_100_000_000;

    @Inject(method = "getMaxStackSize()I", at = @At("HEAD"), cancellable = true)
    private void live$infiniteSlotSize(CallbackInfoReturnable<Integer> cir) {
        Slot self = (Slot) (Object) this;

        if (self instanceof ResultSlot) {
            cir.setReturnValue(self.getItem().getItem().getMaxStackSize());
            return;
        }

        cir.setReturnValue(INFINITE_STACK_SIZE);
    }
}