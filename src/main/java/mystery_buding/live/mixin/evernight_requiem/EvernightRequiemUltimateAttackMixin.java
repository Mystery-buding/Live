package mystery_buding.live.mixin.evernight_requiem;

import mystery_buding.live.damage.CosmicDamageTypes;
import mystery_buding.live.death.RealHealthReader;
import mystery_buding.live.item.evernight_requiem.EvernightRequiem;
import mystery_buding.live.util.LiveDoomedEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

// 优先级设为 10，确保抢在各大服务器插件的最前面
@Mixin(value = ServerGamePacketListenerImpl.class, priority = 10)
public abstract class EvernightRequiemUltimateAttackMixin {

    @Shadow public ServerPlayer player;

    // 【方式一：拦截常规攻击】
    @Inject(method = "handleInteract", at = @At("HEAD"), cancellable = true)
    private void live$handleInteract(ServerboundInteractPacket packet, CallbackInfo ci) {
        boolean holding = isHoldingRequiem();
        Entity target = packet.getTarget(this.player.serverLevel());
        System.out.println("[UltAtk] handleInteract: holding=" + holding
                + " target=" + (target == null ? "null" : target.getClass().getSimpleName() + "/" + target.getId())
                + " deadOrDying=" + (target instanceof LivingEntity l && l.isDeadOrDying()));
        if (!holding) return;

        if (target instanceof LivingEntity living && !living.isDeadOrDying()) {
            ci.cancel(); // 抢在领地/反作弊插件前拦截，没收后续所有事件
            executeDoomedExecution(living);
        }
    }

    // 【方式二：绕过反作弊 —— 拦截“空挥”动作数据包】
    // 很多插件只防 Interact(交互)，不管 Animate(动画)。我们直接在服务端打出射线。
    @Inject(method = "handleAnimate", at = @At("HEAD"))
    private void live$handleAnimate(ServerboundSwingPacket packet, CallbackInfo ci) {
        boolean holding = isHoldingRequiem();
        System.out.println("[UltAtk] handleAnimate: holding=" + holding);
        if (!holding) return;

        // 服务端强制射线检测（距离 6 格，可穿透部分方块限制）
        Vec3 eye = this.player.getEyePosition();
        Vec3 view = this.player.getViewVector(1.0F);
        Vec3 end = eye.add(view.scale(6.0));
        AABB aabb = this.player.getBoundingBox().expandTowards(view.scale(6.0)).inflate(1.0);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                this.player, eye, end, aabb,
                e -> e instanceof LivingEntity && !e.isSpectator(),
                36.0 // 6 的平方
        );

        System.out.println("[UltAtk] handleAnimate rayHit=" + (hit != null
                ? hit.getEntity().getClass().getSimpleName() + "/" + hit.getEntity().getId()
                : "null"));
        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            if (!target.isDeadOrDying()) {
                executeDoomedExecution(target);
            }
        }
    }

    private boolean isHoldingRequiem() {
        return this.player.getMainHandItem().getItem() instanceof EvernightRequiem ||
                this.player.getOffhandItem().getItem() instanceof EvernightRequiem;
    }

    private void executeDoomedExecution(LivingEntity target) {
        executeDoomedExecution(target, true);
    }

    private void executeDoomedExecution(LivingEntity target, boolean allowSweep) {
        System.out.println("[UltAtk] executeDoomedExecution START target=" + target.getClass().getSimpleName()
                + "/" + target.getId() + " hpBefore=" + target.getHealth() + " allowSweep=" + allowSweep);
        // 0. 播放生物受击音效（原版 hurt 被 ci.cancel() 绕过，getHurtSound 不会自动触发）
        try {
            DamageSource src = CosmicDamageTypes.create(this.player.getServer(), this.player);
            SoundEvent hurtSound = ((LivingEntityAccessor) target).live$getHurtSound(src);
            this.player.level().playSound(
                    null,
                    target.getX(), target.getY(), target.getZ(),
                    hurtSound,
                    target.getSoundSource(),
                    1.0F, 1.0F
            );
        } catch (Throwable t) {
            System.out.println("[UltAtk] step0 hurtSound FAILED: " + t);
        }

        // 1. 使用内存变量标记，不写入 NBT。重生后因为是新对象，变量会自动重置！
        ((LiveDoomedEntity) target).live$setDoomed(true);

        ((LivingEntityAccessor) target).live$setLastHurtByPlayerTime(100);
        target.setLastHurtByPlayer(this.player);

        // 3. 内存状态强杀：直写 SynchedEntityData + 反射清零所有自定义血量字段，绕过 setHealth 拦截
        RealHealthReader.zeroAllHealth(target);
        // deathTime = 19：让下一 tick aiStep 直接推进到 20 触发原版 remove(KILLED)，跳过死亡动画延迟
        target.deathTime = 19;
        System.out.println("[UltAtk] step3 zeroAllHealth+deathTime=19 done hpAfter=" + target.getHealth()
                + " deathTime=" + target.deathTime);

        // 4. 兜底触发死亡掉落逻辑
        //    die 前 dead=false：防原版 die() 因 this.dead 已为 true 而提前 return（已死早退）
        //    die 后 dead=true：防其他 mod 在 LivingDeathEvent 里二次调 die() 改写掉落表
        DamageSource dieSource = CosmicDamageTypes.create(this.player.getServer(), this.player);
        ((LivingEntityAccessor) target).live$setDead(false);
        try {
            ((LivingEntityDieInvoker) target).live$die(dieSource);
            System.out.println("[UltAtk] step4 live$die OK isAlive=" + target.isAlive()
                    + " isDeadOrDying=" + target.isDeadOrDying() + " removed=" + target.isRemoved());
        } catch (Throwable t) {
            System.out.println("[UltAtk] step4 live$die FAILED: " + t);
        } finally {
            ((LivingEntityAccessor) target).live$setDead(true);
        }

        // 4.5 终极兜底：某些 mod Boss 覆写 getHealth()/die()/remove()，导致 die() 后仍 isAlive=true。
        //     手动直调 dropAllDeathLoot 生成掉落物，再 remove(KILLED)；
        //     若 remove() 也被覆写拦截，则反射直写 Entity.removalReason 字段强制标记为已移除。
        if (target.isAlive() && !target.isRemoved()) {
            System.out.println("[UltAtk] step4.5 die ineffective, manual dropAllDeathLoot + force remove for "
                    + target.getClass().getName() + "/" + target.getId());
            try {
                ((LivingEntityDieInvoker) target).live$dropAllDeathLoot(dieSource);
                System.out.println("[UltAtk] step4.5 dropAllDeathLoot OK");
            } catch (Throwable t) {
                System.out.println("[UltAtk] step4.5 dropAllDeathLoot FAILED: " + t);
            }
            target.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            if (!target.isRemoved()) {
                System.out.println("[UltAtk] step4.5 remove() overridden, force set removalReason field");
                try {
                    ((EntityRemovalAccessor) target).live$setRemovalReason(
                            net.minecraft.world.entity.Entity.RemovalReason.KILLED);
                    System.out.println("[UltAtk] step4.5 removalReason set, isRemoved=" + target.isRemoved());
                } catch (Throwable t) {
                    System.out.println("[UltAtk] step4.5 setRemovalReason FAILED: " + t);
                }
            }

            // 4.6 客户端同步：服务端走反射/手动移除路径，原版不会自动发包。
            //     - 非玩家目标：广播 ClientboundRemoveEntitiesPacket 给附近所有玩家
            //     - 玩家目标本人：发 ClientboundPlayerCombatKillPacket 触发死亡屏幕（不能发移除包，会卡死客户端）
            //     - 玩家目标的其他玩家：发 ClientboundRemoveEntitiesPacket 让他们看到消失
            try {
                net.minecraft.server.level.ServerLevel serverLevel =
                        (net.minecraft.server.level.ServerLevel) target.level();
                ClientboundRemoveEntitiesPacket removePacket = new ClientboundRemoveEntitiesPacket(target.getId());
                for (ServerPlayer p : serverLevel.players()) {
                    if (p.distanceToSqr(target) > 256.0 * 256.0) continue;
                    if (p == target) {
                        // 被击杀者本人：发死亡屏幕包
                        try {
                            Component msg = p.getCombatTracker().getDeathMessage();
                            p.connection.send(new ClientboundPlayerCombatKillPacket(p.getId(), msg));
                            System.out.println("[UltAtk] step4.6 sent ClientboundPlayerCombatKillPacket to self");
                        } catch (Throwable t) {
                            System.out.println("[UltAtk] step4.6 ClientboundPlayerCombatKillPacket FAILED: " + t);
                        }
                    } else {
                        p.connection.send(removePacket);
                    }
                }
                System.out.println("[UltAtk] step4.6 client sync sent, entityId=" + target.getId());
            } catch (Throwable t) {
                System.out.println("[UltAtk] step4.6 client sync FAILED: " + t);
            }
        }

        // 5. 横扫之刃 —— 原版 Player.attack 被 ci.cancel() 取消，横扫不会自动触发
        if (allowSweep && this.player.onGround() && !this.player.isSprinting()) {
            int sweepLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    Enchantments.SWEEPING_EDGE,
                    this.player.getMainHandItem()
            );
            if (sweepLevel > 0) {
                // 原版横扫范围：目标周围 1 格膨胀
                AABB sweepBox = target.getBoundingBox().inflate(1.0D, 0.25D, 1.0D);
                List<LivingEntity> nearby = this.player.level().getEntitiesOfClass(
                        LivingEntity.class, sweepBox
                );
                for (LivingEntity entity : nearby) {
                    if (entity == target || entity == this.player) continue;
                    if (entity.isDeadOrDying()) continue;
                    if (entity.isSpectator()) continue;
                    executeDoomedExecution(entity, false); // 横扫命中的实体不再递归横扫
                }
                // 横扫音效
                this.player.level().playSound(
                        null,
                        target.getX(), target.getY(), target.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP,
                        SoundSource.PLAYERS,
                        1.0F, 1.0F
                );
            }
        }
    }
}