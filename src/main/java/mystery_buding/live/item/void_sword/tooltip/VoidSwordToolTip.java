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
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VoidSwordToolTip {

    /** 剑 tooltip 的三行 lore 描述（LiquidGlassTooltip 渲染时需要引用原文做变色） */
    public static final String[] LORE_TEXTS = {
            "起初，人们只是发现了一些会诡异抽搐表面带有星空的神秘金属。",
            "随后发现这些金属居然这么柔软。",
            "但是制作成剑以后才知道这把剑有多锋利！"
    };

    private static int customHighlightTimer = 0;
    private static ItemStack lastHeldItem = ItemStack.EMPTY;

    @SubscribeEvent
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().getItem() instanceof VoidSword) {
            List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();

            // 保留其他 mod 的自定义 TooltipComponent（如等价交换 EMC）
            List<TooltipComponent> customComponents = new ArrayList<>();
            for (Either<FormattedText, TooltipComponent> e : elements) {
                e.right().ifPresent(customComponents::add);
            }

            elements.clear();

            elements.add(Either.left(event.getItemStack().getHoverName()));
            for (String lore : LORE_TEXTS) {
                elements.add(Either.left(Component.literal(lore).withStyle(ChatFormatting.GRAY)));
            }

            elements.add(Either.left(Component.empty()));

            elements.add(Either.left(Component.literal("在主手时:").withStyle(ChatFormatting.GRAY)));

            elements.add(Either.left(Component.literal("+ ").withStyle(ChatFormatting.DARK_GREEN)
                    .append(VoidRainbowText.avaritia("诡异虚空"))
                    .append(Component.literal(" 攻击伤害").withStyle(ChatFormatting.DARK_GREEN))));
            elements.add(Either.left(Component.literal("+ ").withStyle(ChatFormatting.DARK_GREEN)
                    .append(VoidRainbowText.avaritia("诡异虚空"))
                    .append(Component.literal(" 攻击距离").withStyle(ChatFormatting.DARK_GREEN))));

            ResourceLocation registryName = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
            String itemId = registryName != null ? registryName.toString() : "live:requiem_of_the_evernight";
            String modId = registryName != null ? registryName.getNamespace() : "live";

            elements.add(Either.left(Component.literal(itemId).withStyle(ChatFormatting.DARK_GRAY)));
            elements.add(Either.left(Component.literal(modId).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC)));

            event.getItemStack().getItem().builtInRegistryHolder().tags()
                    .forEach(tagKey -> elements.add(Either.left(
                            Component.literal("#" + tagKey.location()).withStyle(ChatFormatting.DARK_GRAY))));

            // 还原其他 mod 的自定义组件
            for (TooltipComponent tc : customComponents) {
                elements.add(Either.right(tc));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTooltipPre(RenderTooltipEvent.Pre event) {
        if (event.getItemStack().getItem() instanceof VoidSword) {
            event.setCanceled(true);
            // 夸克会在 tooltip 中插入额外行（如物品描述），需将 lore 的 component 索引后移 1
            int lineOffset = ModList.get().isLoaded("quark") ? 1 : 0;
            LiquidGlassTooltip.render(
                    event.getGraphics(),
                    event.getFont(),
                    event.getComponents(),
                    event.getX(), event.getY(),
                    event.getScreenWidth(), event.getScreenHeight(),
                    LORE_TEXTS,
                    lineOffset
            );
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

                        VoidTextGlitch.drawGlitchName(event.getGuiGraphics(), font, nameText, x, y, alpha);
                    }
                }
            }
        }
    }
}