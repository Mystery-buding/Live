package mystery_buding.live.item.void_sword;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.lang.Double.POSITIVE_INFINITY;

public class VoidSword extends SwordItem {

    //自定义伤害类型
    public static final ResourceKey<DamageType> VOID_KILL = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("mystery_buding", "void_kill"));

    private static final UUID REACH_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000000");
    private static final UUID STEP_HEIGHT_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-239000000001");
    private static final UUID BLOCK_REACH_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000002");
    private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000003");
    private static final UUID ARMOR_TOUGHNESS_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000004");
    private static final UUID KNOCKBACK_RES_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000005");
    private static final UUID HEALTH_MODIFIER_UUID = UUID.fromString("23900000-2390-2390-2390-240000000006");

    public VoidSword() {
        super(Tiers.WOOD, (int) POSITIVE_INFINITY, (float) POSITIVE_INFINITY, new Item.Properties().fireResistant());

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

    //生存破坏-1硬度方块
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof VoidSword) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);

            if (!player.isCreative() && state.getDestroySpeed(level, pos) < 0.0F) {
                if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                    boolean removed = level.removeBlock(pos, false);
                    if (removed) {
                        state.getBlock().destroy(level, pos, state);
                        ItemStack blockDrop = new ItemStack(state.getBlock());
                        if (!blockDrop.isEmpty()) {
                            Block.popResource(serverLevel, pos, blockDrop);
                        }
                    }
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Player player = event.player;
            boolean hasVoidSword = false;

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() instanceof VoidSword) {
                    hasVoidSword = true;
                    break;
                }
            }

            if (!player.level().isClientSide) {
                if (!hasVoidSword) {
                    // 清除夜视
                    if (player.hasEffect(MobEffects.NIGHT_VISION)) {
                        player.removeEffect(MobEffects.NIGHT_VISION);
                    }

                    // 清除台阶高度的属性修饰符
                    AttributeInstance stepHeightAttr = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
                    if (stepHeightAttr != null && stepHeightAttr.getModifier(STEP_HEIGHT_MODIFIER_UUID) != null) {
                        stepHeightAttr.removeModifier(STEP_HEIGHT_MODIFIER_UUID);
                    }

                    // 清除护甲值修饰符
                    AttributeInstance armorAttr = player.getAttribute(Attributes.ARMOR);
                    if (armorAttr != null && armorAttr.getModifier(ARMOR_MODIFIER_UUID) != null) {
                        armorAttr.removeModifier(ARMOR_MODIFIER_UUID);
                    }

                    // 清除盔甲韧性修饰符
                    AttributeInstance armorToughnessAttr = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
                    if (armorToughnessAttr != null && armorToughnessAttr.getModifier(ARMOR_TOUGHNESS_MODIFIER_UUID) != null) {
                        armorToughnessAttr.removeModifier(ARMOR_TOUGHNESS_MODIFIER_UUID);
                    }

                    // 清除击退抗性修饰符
                    AttributeInstance knockbackAttr = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
                    if (knockbackAttr != null && knockbackAttr.getModifier(KNOCKBACK_RES_MODIFIER_UUID) != null) {
                        knockbackAttr.removeModifier(KNOCKBACK_RES_MODIFIER_UUID);
                    }

                    AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
                    if (healthAttr != null && healthAttr.getModifier(HEALTH_MODIFIER_UUID) != null) {
                        healthAttr.removeModifier(HEALTH_MODIFIER_UUID);
                    }

                    // 清除伤害吸收
                    if (player.getAbsorptionAmount() > 0.0F) {
                        player.setAbsorptionAmount(0.0F);
                    }
                }
            }
        }
    }

    @Override
    public @NotNull Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(super.getDefaultAttributeModifiers(slot));

            // 实体攻击距离 (Entity Reach)
            builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(
                    REACH_MODIFIER_UUID, "Weapon reach", POSITIVE_INFINITY, AttributeModifier.Operation.ADDITION));

            // 方块交互距离 (Block Reach)
            builder.put(ForgeMod.BLOCK_REACH.get(), new AttributeModifier(
                    BLOCK_REACH_MODIFIER_UUID, "Block reach", POSITIVE_INFINITY, AttributeModifier.Operation.ADDITION));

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
                    if (instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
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

                //饱食度和饥饿值每刻20
                player.getFoodData().setFoodLevel(20);
                player.getFoodData().setSaturation(20.0f);
                //跑步不掉饥饿值和饱食度
                player.getFoodData().setExhaustion(0.0f);

                //每刻回复20生命
                if (player.getHealth() < player.getMaxHealth()) {
                    player.heal(20.0f);
                }

                //永久夜视
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));

                // +1台阶高度
                AttributeInstance stepHeightAttr = player.getAttribute(ForgeMod.STEP_HEIGHT_ADDITION.get());
                if (stepHeightAttr != null && stepHeightAttr.getModifier(STEP_HEIGHT_MODIFIER_UUID) == null) {
                    stepHeightAttr.addTransientModifier(new AttributeModifier(
                            STEP_HEIGHT_MODIFIER_UUID, "Step height addition", 5.0D, AttributeModifier.Operation.ADDITION));
                }

                // 无限护甲值
                AttributeInstance armorAttr = player.getAttribute(Attributes.ARMOR);
                if (armorAttr != null && armorAttr.getModifier(ARMOR_MODIFIER_UUID) == null) {
                    armorAttr.addTransientModifier(new AttributeModifier(
                            ARMOR_MODIFIER_UUID, "Armor addition", Float.POSITIVE_INFINITY, AttributeModifier.Operation.ADDITION));
                }

                // 无限盔甲韧性
                AttributeInstance armorToughnessAttr = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
                if (armorToughnessAttr != null && armorToughnessAttr.getModifier(ARMOR_TOUGHNESS_MODIFIER_UUID) == null) {
                    armorToughnessAttr.addTransientModifier(new AttributeModifier(
                            ARMOR_TOUGHNESS_MODIFIER_UUID, "Armor toughness addition", Float.POSITIVE_INFINITY, AttributeModifier.Operation.ADDITION));
                }

                // 抗击退和击飞
                AttributeInstance knockbackAttr = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
                if (knockbackAttr != null && knockbackAttr.getModifier(KNOCKBACK_RES_MODIFIER_UUID) == null) {
                    knockbackAttr.addTransientModifier(new AttributeModifier(
                            KNOCKBACK_RES_MODIFIER_UUID, "Knockback resistance addition", 1.0D, AttributeModifier.Operation.ADDITION));
                }

                //无限生命
                AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
                if (healthAttr != null && healthAttr.getModifier(HEALTH_MODIFIER_UUID) == null) {
                    healthAttr.addTransientModifier(new AttributeModifier(
                            HEALTH_MODIFIER_UUID, "Health addition", 2980, AttributeModifier.Operation.ADDITION));
                }

                //无限伤害吸收
                player.setAbsorptionAmount(Float.POSITIVE_INFINITY);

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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.getCooldowns().isOnCooldown(this)) {
            if (!level.isClientSide) {
                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.scale(2.5D));
                player.hurtMarked = true;
                player.getCooldowns().addCooldown(this, 0);
            }
            player.startUsingItem(hand);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    //破坏方块速度
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return Float.POSITIVE_INFINITY;
    }
    //破坏方块等级
    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return true;
    }

    //创造破坏方块
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return true;
    }

    //破坏方块判定
    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        BlockState state = level.getBlockState(pos);

        if (state.isAir()) {
            return false;
        }

        float destroySpeed = state.getDestroySpeed(level, pos);
        boolean unbreakable = destroySpeed < 0.0F;
        boolean creative = player.getAbilities().instabuild;

        if (unbreakable || creative) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                BlockEntity be = level.getBlockEntity(pos);
                boolean removed = level.removeBlock(pos, false);
                if (removed) {
                    state.getBlock().destroy(level, pos, state);
                    if (unbreakable) {
                        ItemStack blockDrop = new ItemStack(state.getBlock());
                        if (!blockDrop.isEmpty()) {
                            Block.popResource(serverLevel, pos, blockDrop);
                        }
                    } else {
                        state.getBlock().playerDestroy(serverLevel, player, pos, state, be, stack);
                    }
                }
            }
            return true;
        }
        return false;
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

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onLivingTickEnforceWound(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide && entity.getPersistentData().contains("Live_VoidLock")) {
            float lockedHealth = entity.getPersistentData().getFloat("Live_VoidLock");
            if (entity.invulnerableTime > 0) {
                entity.invulnerableTime = 0;
            }
            var maxHealthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealthAttr != null && maxHealthAttr.getBaseValue() > lockedHealth) {
                maxHealthAttr.setBaseValue(lockedHealth);
            }
            if (entity.getHealth() > lockedHealth) {
                entity.setHealth(lockedHealth);
            }
        }
    }

}