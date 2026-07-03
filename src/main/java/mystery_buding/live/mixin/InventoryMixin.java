package mystery_buding.live.mixin;

import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;


@Mixin(Inventory.class)
public abstract class InventoryMixin {

    private static final int INFINITE_STACK_SIZE = 2_100_000_000;

    public int getMaxStackSize() {
        return INFINITE_STACK_SIZE;
    }
}