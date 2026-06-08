package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import java.util.UUID;

public class AgotiEntity extends BaseEntityMob {
    private int stompCooldown = 0;
    private BlockPos baseStompPos = null;
    private int stompTimer = 0;
    private boolean isEnraged = false;

    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("67241284-4d24-11ed-b878-0242ac120002");
    private static final UUID DAMAGE_MODIFIER_UUID = UUID.fromString("672414f0-4d24-11ed-b878-0242ac120002");

    public AgotiEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("§c§lAGOTI"));
        this.setCustomNameVisible(true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35F)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    // МЕХАНИКА: Принудительно заставляем игру рисовать ник над монстром на любом расстоянии
    @Override
    public boolean shouldShowName() { return true; }

    @Override
    public void tick() {
        super.tick();

        Level currentLevel = this.getCommandSenderWorld();

        if (currentLevel.isClientSide()) {
            for (int i = 0; i < 2; ++i) {
                currentLevel.addParticle(ParticleTypes.SMOKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            }
            if (this.isEnraged) {
                currentLevel.addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.01D, 0.0D);
            }
        }

        if (stompCooldown > 0) { stompCooldown--; }

        if (!currentLevel.isClientSide() && !this.isEnraged && this.getHealth() <= 20.0D) {
            this.isEnraged = true;

            currentLevel.playSound(null, this.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.0F, 1.0F);
            currentLevel.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F);

            currentLevel.players().forEach(player -> player.sendSystemMessage(
                    Component.literal("<AGOTI> §c§lYOU CAME JUST FOR INSULT ME?!")
            ));

            AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.setBaseValue(300.0D);
                this.setHealth(300.0F);
            }

            AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.addPermanentModifier(new AttributeModifier(SPEED_MODIFIER_UUID, "Enraged Speed", 0.15D, AttributeModifier.Operation.ADDITION));

            AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (damage != null) damage.addPermanentModifier(new AttributeModifier(DAMAGE_MODIFIER_UUID, "Enraged Damage", 6.0D, AttributeModifier.Operation.ADDITION));
        }

        if (baseStompPos != null && !currentLevel.isClientSide()) {
            stompTimer--;
            if (stompTimer <= 0) {
                for (int i = 0; i < 3; i++) {
                    BlockPos p = baseStompPos.above(i);
                    if (currentLevel.getBlockState(p).is(Blocks.DEEPSLATE)) {
                        currentLevel.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
                baseStompPos = null;
            }
        }

        LivingEntity target = this.getTarget();
        if (target != null && !currentLevel.isClientSide() && stompCooldown == 0 && baseStompPos == null) {
            if (this.distanceToSqr(target) < 25.0D) {
                executeStompAttack(target);
                stompCooldown = this.isEnraged ? 15 : 50;
            }
        }
    }

    private void executeStompAttack(LivingEntity target) {
        BlockPos targetPos = target.blockPosition();
        Level currentLevel = this.getCommandSenderWorld();
        currentLevel.playSound(null, targetPos, SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.5F, 0.8F);

        this.baseStompPos = targetPos;
        this.stompTimer = 30;

        for (int i = 0; i < 3; i++) {
            BlockPos currentPos = targetPos.above(i);
            if (currentLevel.getBlockState(currentPos).isAir() || currentLevel.getBlockState(currentPos).getDestroySpeed(currentLevel, currentPos) < 1.0F) {
                currentLevel.setBlockAndUpdate(currentPos, Blocks.DEEPSLATE.defaultBlockState());
            }
        }

        target.knockback(0.5D, 0.0D, 0.0D);
        target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.6D, 0.0D));
        target.hurt(this.damageSources().mobAttack(this), this.isEnraged ? 18.0F : 10.0F);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        if (hitByPlayer) {
            this.spawnAtLocation(Items.MUSIC_DISC_OTHERSIDE);
        }
    }
}
