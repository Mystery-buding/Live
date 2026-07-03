package mystery_buding.live.mixin;

import net.minecraft.world.SimpleContainer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SimpleContainer.class)
public abstract class SimpleContainerMixin {

    private static final int INFINITE_STACK_SIZE = 2_100_000_000;

    public int getMaxStackSize() {
        return INFINITE_STACK_SIZE;
    }
}