package mystery_buding.live.tooltip;

import com.mojang.datafixers.util.Either;
import mystery_buding.live.VoidSword;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import org.joml.Matrix4f;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VoidSwordToolTip {

    private static int customHighlightTimer = 0;
    private static ItemStack lastHeldItem = ItemStack.EMPTY;

    public static class OutlinedTooltipData implements TooltipComponent {
        public final String prefix;
        public final String animatedText;
        public final String suffix;

        public OutlinedTooltipData(String prefix, String animatedText, String suffix) {
            this.prefix = prefix;
            this.animatedText = animatedText;
            this.suffix = suffix;
        }
    }

    public static class OutlinedTooltipRenderer implements ClientTooltipComponent {
        private final OutlinedTooltipData data;

        public OutlinedTooltipRenderer(OutlinedTooltipData data) {
            this.data = data;
        }

        @Override
        public int getHeight() { return 10; }

        @Override
        public int getWidth(Font font) {
            return font.width(data.prefix) + font.width(data.animatedText) + font.width(data.suffix);
        }

        @Override
        public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
            int currentX = x;

            if (!data.prefix.isEmpty()) {
                guiGraphics.drawString(font, Component.literal(data.prefix).withStyle(ChatFormatting.DARK_GREEN), currentX, y, 0xFFFFFF, true);
                currentX += font.width(data.prefix);
            }

            if (!data.animatedText.isEmpty()) {
                Matrix4f matrix = guiGraphics.pose().last().pose();
                MultiBufferSource bufferSource = guiGraphics.bufferSource();
                font.drawInBatch8xOutline(
                        FormattedCharSequence.forward(data.animatedText, Style.EMPTY),
                        currentX, y,
                        0xFFFFFF,
                        0xFFAAAAAA,
                        matrix,
                        bufferSource,
                        0xF000F0
                );
                currentX += font.width(data.animatedText);
            }

            if (!data.suffix.isEmpty()) {
                guiGraphics.drawString(font, Component.literal(data.suffix).withStyle(ChatFormatting.DARK_GREEN), currentX, y, 0xFFFFFF, true);
            }
        }
    }

    @Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerTooltipComponent(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(OutlinedTooltipData.class, OutlinedTooltipRenderer::new);
        }
    }

    @SubscribeEvent
    public static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().getItem() instanceof VoidSword) {
            List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
            elements.clear();
            elements.add(Either.left(event.getItemStack().getHoverName()));
            elements.add(Either.left(Component.literal("这只是一把普普通通的剑！").withStyle(ChatFormatting.GRAY)));
            elements.add(Either.left(Component.literal("无尽的虚空！").withStyle(ChatFormatting.DARK_GRAY)));
            elements.add(Either.left(Component.literal("在主手时:").withStyle(ChatFormatting.GRAY)));
            elements.add(Either.right(new OutlinedTooltipData(" + ", "Infinite Universe", " 攻击伤害")));
            elements.add(Either.right(new OutlinedTooltipData(" + ", "Infinite Universe", " 攻击距离")));
            elements.add(Either.right(new OutlinedTooltipData(" + ", "Infinite Universe", " 耐久")));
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
                        // 手持物品名：8x 勾边，纯白文字
                        int outlineColor = (alpha << 24) | 0xAAAAAA;
                        Matrix4f matrix = event.getGuiGraphics().pose().last().pose();
                        MultiBufferSource bufferSource = event.getGuiGraphics().bufferSource();
                        font.drawInBatch8xOutline(
                                FormattedCharSequence.forward(nameText, Style.EMPTY),
                                x, y,
                                0xFFFFFF,
                                outlineColor,
                                matrix,
                                bufferSource,
                                0xF000F0
                        );
                    }
                }
            }
        }
    }
}