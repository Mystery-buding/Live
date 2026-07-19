package mystery_buding.live.item.void_sword.tooltip;

import com.mojang.datafixers.util.Either;
import mystery_buding.live.item.void_sword.VoidSword;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VoidSwordToolTip {

    private static int customHighlightTimer = 0;
    private static ItemStack lastHeldItem = ItemStack.EMPTY;

    @SubscribeEvent
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().getItem() instanceof VoidSword) {
            List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
            elements.clear();

            elements.add(Either.left(event.getItemStack().getHoverName()));
            elements.add(Either.left(Component.literal("这只是一把普普通通的剑！").withStyle(ChatFormatting.GRAY)));
            elements.add(Either.left(Component.literal("无尽的虚空！").withStyle(ChatFormatting.DARK_GRAY)));
            elements.add(Either.left(Component.literal("在主手时:").withStyle(ChatFormatting.GRAY)));

            elements.add(Either.left(Component.literal(" + ").withStyle(ChatFormatting.DARK_GREEN)
                    .append(Component.literal("Infinite Universe").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" 攻击伤害").withStyle(ChatFormatting.DARK_GREEN))));

            elements.add(Either.left(Component.literal(" + ").withStyle(ChatFormatting.DARK_GREEN)
                    .append(Component.literal("Infinite Universe").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" 攻击距离").withStyle(ChatFormatting.DARK_GREEN))));

            elements.add(Either.left(Component.literal(" + ").withStyle(ChatFormatting.DARK_GREEN)
                    .append(Component.literal("Infinite Universe").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" 耐久").withStyle(ChatFormatting.DARK_GREEN))));

            ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
            String itemId = registryName != null ? registryName.toString() : "mystery_buding:void_sword";
            String modId = registryName != null ? registryName.getNamespace() : "mystery_buding";

            elements.add(Either.left(Component.literal(itemId).withStyle(ChatFormatting.DARK_GRAY)));
            elements.add(Either.left(Component.literal(modId).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC)));
        }
    }

    @SubscribeEvent
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
        if (event.getItemStack().getItem() instanceof VoidSword) {
            event.setBackgroundStart(0x99000000);
            event.setBackgroundEnd(0x99000000);
            event.setBorderStart(0x55FFFFFF);
            event.setBorderEnd(0x22FFFFFF);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && !mc.isPaused()) {
                ItemStack currentItem = mc.player.getMainHandItem();
                boolean isSame = ItemStack.isSameItem(currentItem, lastHeldItem)
                        && currentItem.getHoverName().getString().equals(lastHeldItem.getHoverName().getString());

                if (!isSame) {
                    lastHeldItem = currentItem.copy();
                    customHighlightTimer = 80;
                } else if (customHighlightTimer > 0) {
                    customHighlightTimer--;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        if (VanillaGuiOverlay.ITEM_NAME.id().equals(event.getOverlay().id())) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof VoidSword) {
                event.setCanceled(true);

                if (customHighlightTimer > 0) {
                    int alpha = (int) ((float) customHighlightTimer * 256.0F / 10.0F);
                    if (alpha > 255) alpha = 255;

                    if (alpha > 0) {
                        Font font = mc.font;
                        Component hoverName = mc.player.getMainHandItem().getHoverName();
                        String nameText = hoverName.getString();

                        int screenWidth = event.getWindow().getGuiScaledWidth();
                        int screenHeight = event.getWindow().getGuiScaledHeight();
                        int textWidth = font.width(nameText);
                        int x = (screenWidth - textWidth) / 2;
                        int y = screenHeight - 59;
                        if (!mc.gameMode.canHurtPlayer()) {
                            y += 14;
                        }

                        int color = (alpha << 24) | 0xFFFFFF;
                        event.getGuiGraphics().drawString(font, nameText, x, y, color, true);
                    }
                }
            }
        }
    }
}