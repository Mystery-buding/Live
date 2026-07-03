package mystery_buding.live.mixin.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @Redirect(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/String;valueOf(I)Ljava/lang/String;"
            )
    )
    private String live$formatLargeCount(int count) {
        if (count <= 9999) {
            return String.valueOf(count);
        }
        return formatShort(count);
    }

    private static String formatShort(int count) {
        if (count < 1_000_000) {
            // K
            float val = count / 1000.0f;
            if (val >= 100) return Math.round(val) + "K";
            return String.format("%.1fK", val);
        }
        if (count < 1_000_000_000) {
            // M
            float val = count / 1_000_000.0f;
            if (val >= 100) return Math.round(val) + "M";
            return String.format("%.1fM", val);
        }
        // B
        float val = count / 1_000_000_000.0f;
        if (val >= 100) return Math.round(val) + "B";
        return String.format("%.1fB", val);
    }
}
