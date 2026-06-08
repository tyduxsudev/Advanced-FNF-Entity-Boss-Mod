package com.example.examplemod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.network.chat.Component;

public class NikusaEntity extends PathfinderMob implements Enemy {
    private int healCooldown = 0;
    private int shieldCooldown = 0;
    private boolean isScaredForever = false;
    private boolean isTamed = false;
    private UUID ownerUUID = null;

    public NikusaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("§d§lNikusa"));
        this.setCustomNameVisible(true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));
        this.goalSelector.addGoal(2, new FollowPlayerGoal(this, 1.25D, 3.0F, 10.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25F);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!this.isTamed && itemstack.is(Items.APPLE) && !this.isScaredForever) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
                this.isTamed = true;
                this.ownerUUID = player.getUUID();

                // Исправленный вызов эвента через встроенное ядро
                this.level().broadcastEntityEvent(this, (byte)7);
                this.level().playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    // ИСПРАВЛЕНИЕ: Теперь метод handleEntityEvent прописан по точной структуре Mojang
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7 || id == 8) {
            for(int i = 0; i < 10; ++i) {
                this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, 0, 0);
            }
        } else if (id == 9) {
            for(int i = 0; i < 20; ++i) {
                this.level().addParticle(ParticleTypes.CHERRY_LEAVES, this.getX() + Math.sin(i) * 1.5D, this.getY() + 1.0D, this.getZ() + Math.cos(i) * 1.5D, 0, 0.1D, 0);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (healCooldown > 0) { healCooldown--; }
        if (shieldCooldown > 0) { shieldCooldown--; }

        Level currentLevel = this.getCommandSenderWorld();

        if (currentLevel.isClientSide) {
            for (int i = 0; i < 2; ++i) {
                currentLevel.addParticle(ParticleTypes.CHERRY_LEAVES, this.getRandomX(0.6D), this.getRandomY() + 0.5D, this.getRandomZ(0.6D), 0.0D, -0.02D, 0.0D);
            }
        }

        if (isScaredForever) { return; }

        Player targetPlayer = null;
        if (this.isTamed && this.ownerUUID != null) {
            targetPlayer = currentLevel.getPlayerByUUID(this.ownerUUID);
        } else {
            targetPlayer = currentLevel.getNearestPlayer(this, 8.0D);
        }

        if (targetPlayer != null && !currentLevel.isClientSide() && this.distanceToSqr(targetPlayer) < 64.0D) {
            if (this.isTamed && shieldCooldown == 0) {
                targetPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 1));
                this.level().broadcastEntityEvent(this, (byte)9);
                shieldCooldown = 1200;
            }

            if (targetPlayer.getHealth() < targetPlayer.getMaxHealth() && healCooldown == 0) {
                if (this.isTamed) {
                    targetPlayer.setHealth(targetPlayer.getMaxHealth());
                    targetPlayer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 6000, 9));
                    targetPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
                    this.level().broadcastEntityEvent(this, (byte)8);
                } else {
                    targetPlayer.setHealth(targetPlayer.getMaxHealth());
                    this.level().broadcastEntityEvent(this, (byte)8);
                }

                currentLevel.playSound(null, targetPlayer.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.NEUTRAL, 1.0F, 1.0F);
                healCooldown = 400;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && source.getEntity() instanceof Player playerEntity) {
            if (this.isTamed && this.ownerUUID != null && playerEntity.getUUID().equals(this.ownerUUID)) {
                playerEntity.removeEffect(MobEffects.ABSORPTION);
                playerEntity.removeEffect(MobEffects.REGENERATION);
                playerEntity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                this.level().playSound(null, this.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 1.0F, 0.8F);
            }
        }

        if (!this.level().isClientSide()) {
            this.isScaredForever = true;
            this.isTamed = false;
            this.ownerUUID = null;
            this.setTarget(null);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        this.spawnAtLocation(Items.GHAST_TEAR);
    }

    public boolean isTamed() { return this.isTamed; }
    public UUID getOwnerUUID() { return this.ownerUUID; }

    static class FollowPlayerGoal extends Goal {
        private final NikusaEntity mob;
        private Player player;
        private final double speedModifier;
        private final float startDistance;
        private final float stopDistance;
        private int timeToRecalcPath;

        public FollowPlayerGoal(NikusaEntity mob, double speed, float startDist, float stopDist) {
            this.mob = mob;
            this.speedModifier = speed;
            this.startDistance = startDist;
            this.stopDistance = stopDist;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.mob.isScaredForever) { return false; }
            Level currentLevel = this.mob.getCommandSenderWorld();

            if (this.mob.isTamed() && this.mob.getOwnerUUID() != null) {
                Player owner = currentLevel.getPlayerByUUID(this.mob.getOwnerUUID());
                if (owner != null && !owner.isSpectator() && this.mob.distanceToSqr(owner) > (double)(this.startDistance * this.startDistance)) {
                    this.player = owner;
                    return true;
                }
                return false;
            }

            Player closestPlayer = currentLevel.getNearestPlayer(this.mob, 16.0D);
            if (closestPlayer == null || closestPlayer.isSpectator()) {
                return false;
            } else if (this.mob.distanceToSqr(closestPlayer) < (double)(this.startDistance * this.startDistance)) {
                return false;
            } else {
                this.player = closestPlayer;
                return true;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return !this.mob.isScaredForever && !this.mob.getNavigation().isDone() && this.mob.distanceToSqr(this.player) > (double)(this.stopDistance * this.stopDistance);
        }

        @Override
        public void start() { this.timeToRecalcPath = 0; }
        @Override
        public void stop() { this.player = null; this.mob.getNavigation().stop(); }

        @Override
        public void tick() {
            this.mob.getLookControl().setLookAt(this.player, 30.0F, 30.0F);
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = 10;
                this.mob.getNavigation().moveTo(this.player, this.speedModifier);
            }
        }
    }
}
