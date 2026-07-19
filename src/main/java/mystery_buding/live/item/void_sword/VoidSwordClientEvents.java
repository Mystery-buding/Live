package mystery_buding.live.item.void_sword;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class VoidSwordClientEvents {

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Player player = event.getEntity();

        // 虚空
        boolean VoidSword = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                VoidSword = true;
                break;
            }
        }

        // 抵消拉弓/吃东西/举盾时的强制减速
        if (VoidSword && player.isUsingItem() && !player.isPassenger()) {
            event.getInput().leftImpulse *= 5.0F;
            event.getInput().forwardImpulse *= 5.0F;
        }
    }

    //第一人称右键格挡
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        ItemStack item = event.getItemStack();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.isUsingItem()
                && player.getUseItemRemainingTicks() > 0
                && player.getUsedItemHand() == event.getHand()
                && item.getItem() instanceof VoidSword
                && item.getUseAnimation() == UseAnim.BLOCK) {
            HumanoidArm humanoidarm = event.getHand() == InteractionHand.MAIN_HAND
                    ? player.getMainArm()
                    : player.getMainArm().getOpposite();
            boolean flag = humanoidarm == HumanoidArm.RIGHT;
            int side = flag ? 1 : -1;
            float f = Mth.sin(event.getSwingProgress() * event.getSwingProgress() * (float) Math.PI);
            float f1 = Mth.sin(Mth.sqrt(event.getSwingProgress()) * (float) Math.PI);
            PoseStack poseStack = event.getPoseStack();
            poseStack.translate((double) side * 0.56, -0.52 + (double) event.getEquipProgress() * -0.6, -0.72);
            poseStack.translate((double) side * -0.1414214, 0.08, 0.1414214);
            poseStack.mulPose(Axis.XP.rotationDegrees(-102.25F - f1 * 80.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(side * 13.365F - f * 20.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(side * 78.05F - f1 * 20.0F));
            Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(
                    player,
                    item,
                    flag ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                    !flag,
                    poseStack,
                    event.getMultiBufferSource(),
                    event.getPackedLight());
            event.setCanceled(true);
        }
    }
}