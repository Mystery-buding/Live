package mystery_buding.live.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(FriendlyByteBuf.class)
public abstract class FriendlyByteBufMixin {

    @Inject(
            method = "writeItemStack(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/network/FriendlyByteBuf;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void live$writeItemStackAsInt(ItemStack stack, boolean limitedTag,
                                          CallbackInfoReturnable<FriendlyByteBuf> cir) {
        FriendlyByteBuf self = (FriendlyByteBuf) (Object) this;
        if (stack.isEmpty()) {
            self.writeBoolean(false);
        } else {
            self.writeBoolean(true);
            Item item = stack.getItem();
            self.writeId(BuiltInRegistries.ITEM, item);
            self.writeInt(stack.getCount());   // ★ byte → int
            CompoundTag compoundtag = null;
            if (item.isDamageable(stack) || item.shouldOverrideMultiplayerNbt()) {
                compoundtag = limitedTag ? stack.getShareTag() : stack.getTag();
            }
            self.writeNbt(compoundtag);
        }
        cir.setReturnValue(self);
    }

    @Inject(
            method = "readItem()Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void live$readItemAsInt(CallbackInfoReturnable<ItemStack> cir) {
        FriendlyByteBuf self = (FriendlyByteBuf) (Object) this;
        if (!self.readBoolean()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        Item item = self.readById(BuiltInRegistries.ITEM);
        int count = self.readInt();   // ★ byte → int
        ItemStack itemstack = new ItemStack(item, count);
        itemstack.readShareTag(self.readNbt());
        cir.setReturnValue(itemstack);
    }
}