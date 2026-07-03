package mystery_buding.live.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    private static final int INFINITE_STACK_SIZE = 2_100_000_000;

    @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
    private void live$infiniteStackSize(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem().getMaxStackSize() > 1) {
            cir.setReturnValue(INFINITE_STACK_SIZE);
        }
    }

    @Redirect(
            method = "save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/nbt/CompoundTag;putByte(Ljava/lang/String;B)V",
                    ordinal = 0
            )
    )
    private void live$saveCountAsInt(CompoundTag tag, String key, byte byteValue) {
        ItemStack self = (ItemStack) (Object) this;
        tag.putInt(key, self.getCount());
    }

    @Redirect(
            method = "<init>(Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/nbt/CompoundTag;getByte(Ljava/lang/String;)B"
            )
    )
    private byte live$fakeByteForCount(CompoundTag tag, String key) {
        return 1;
    }

    @Inject(
            method = "<init>(Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At("RETURN")
    )
    private void live$loadCountAsInt(CompoundTag tag, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;

        if (tag.contains("Count", 99)) {
            self.setCount(tag.getInt("Count"));
        }
    }
}