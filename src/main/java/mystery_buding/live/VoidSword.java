package mystery_buding.live;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class VoidSword extends SwordItem {

    private static final UUID REACH_MODIFIER_UUID = UUID.fromString("24000000-2400-2400-2400-240000000000");
    private static final UUID STEP_HEIGHT_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-239000000001");

    public VoidSword() {
        super(Tiers.WOOD, 9, 0.0f, new Item.Properties().fireResistant());

        MinecraftForge.EVENT_BUS.register(VoidSword.class);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId(stack));
    }

    //取消挖掘惩罚
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        boolean VoidSword = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                VoidSword = true;
                break;
            }
        }

        if (VoidSword) {
            float speed = event.getNewSpeed();
            if (!player.onGround()) {
                speed *= 5.0F;
            }
            if (player.isEyeInFluid(FluidTags.WATER) && !EnchantmentHelper.hasAquaAffinity(player)) {
                speed *= 5.0F;
            }
            event.setNewSpeed(speed);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
            Player player = event.player;

            boolean VoidSword = false;

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    VoidSword = true;
                    break;
                }
            }

            if (!VoidSword) {
                // 清除夜视
                if (player.hasEffect(MobEffects.NIGHT_VISION)) {
                    player.removeEffect(MobEffects.NIGHT_VISION);
                }

                // 清除台阶高度的属性修饰符
                AttributeInstance stepHeightAttr = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
                if (stepHeightAttr != null && stepHeightAttr.getModifier(STEP_HEIGHT_MODIFIER_UUID) != null) {
                    stepHeightAttr.removeModifier(STEP_HEIGHT_MODIFIER_UUID);
                }
            }
        }
    }

    //64格攻击距离
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(super.getDefaultAttributeModifiers(slot));

            builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(
                    REACH_MODIFIER_UUID, "Weapon reach", 64.0D, AttributeModifier.Operation.ADDITION));

            return builder.build();
        }
        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof Player player) {
            if (!level.isClientSide) {
                // 清除负面效果
                List<MobEffect> negativeEffects = new ArrayList<>();
                for (MobEffectInstance instance : player.getActiveEffects()) {
                    if (!instance.getEffect().isBeneficial()) {
                        negativeEffects.add(instance.getEffect());
                    }
                }
                for (MobEffect effect : negativeEffects) {
                    player.removeEffect(effect);
                }

                // 修复背包物品
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack invStack = player.getInventory().getItem(i);
                    if (!invStack.isEmpty() && invStack.isDamageableItem() && invStack.isDamaged()) {
                        int newDamage = Math.max(0, invStack.getDamageValue() - 9);
                        invStack.setDamageValue(newDamage);
                    }
                }

                //饱食度核饥饿值每刻20
                player.getFoodData().setFoodLevel(20);
                player.getFoodData().setSaturation(20.0f);
                //跑步不掉饥饿值和饱食度
                player.getFoodData().setExhaustion(0.0f);

                //每刻回复2生命
                if (player.getHealth() < player.getMaxHealth()) {
                    player.heal(2.0f);
                }

                //永久夜视
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));

                // +1台阶高度
                AttributeInstance stepHeightAttr = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
                if (stepHeightAttr != null && stepHeightAttr.getModifier(STEP_HEIGHT_MODIFIER_UUID) == null) {
                    stepHeightAttr.addTransientModifier(new AttributeModifier(
                            STEP_HEIGHT_MODIFIER_UUID, "Step height addition", 1.0D, AttributeModifier.Operation.ADDITION));
                }

                //自动熄灭火焰
                BlockState feetState = level.getBlockState(player.blockPosition());
                BlockState torsoState = level.getBlockState(player.blockPosition().above());

                boolean isInFireBlock = feetState.is(BlockTags.FIRE)
                        || torsoState.is(BlockTags.FIRE)
                        || feetState.getBlock() instanceof CampfireBlock
                        || torsoState.getBlock() instanceof CampfireBlock;

                if (!player.isInLava() && !isInFireBlock) {
                    if (player.getRemainingFireTicks() > 0) {
                        player.clearFire();
                    }
                }
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }



    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.tickCount <= 1) {
            entity.setPickUpDelay(5);
        }
        return false;
    }

    @Override
    public boolean isDamageable(ItemStack stack) { return false; }

    @Override
    public boolean canBeDepleted() { return false; }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {return true;}

    //最大燃烧次数
    @Override
    public int getBurnTime(ItemStack itemStack, @org.jetbrains.annotations.Nullable RecipeType<?> recipeType) {
        return Integer.MAX_VALUE;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        ItemStack remainder = itemStack.copy();
        remainder.setCount(1);
        return remainder;
    }


}