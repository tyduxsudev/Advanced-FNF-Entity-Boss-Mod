package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class AldryxEntity extends BaseEntityMob implements RangedAttackMob {

    public AldryxEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("§4§lAldryx"));
        this.setCustomNameVisible(true);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.25D, 40, 10.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35F)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    // МЕХАНИКА: Принудительно заставляем игру рисовать ник над монстром на любом расстоянии
    @Override
    public boolean shouldShowName() { return true; }

    @Override
    public boolean isOnFire() { return false; }
    @Override
    public boolean fireImmune() { return true; }

    @Override
    public void die(DamageSource source) {
        Level currentLevel = this.getCommandSenderWorld();
        if (!currentLevel.isClientSide()) {
            BlockPos pos = this.blockPosition();
            currentLevel.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 1.0F);
            if (currentLevel.getBlockState(pos).isAir()) {
                currentLevel.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
            }
        }
        super.die(source);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getCommandSenderWorld().isClientSide()) {
            for (int i = 0; i < 2; ++i) {
                this.getCommandSenderWorld().addParticle(ParticleTypes.LANDING_LAVA, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        Level currentLevel = this.getCommandSenderWorld();
        if (!currentLevel.isClientSide()) {
            Snowball fluidProject = new Snowball(currentLevel, this);
            fluidProject.setItem(new ItemStack(Items.RED_DYE));

            double d0 = target.getEyeY() - (double)1.1F;
            double d1 = target.getX() - this.getX();
            double d2 = d0 - fluidProject.getY();
            double d3 = target.getZ() - this.getZ();
            double d4 = Math.sqrt(d1 * d1 + d3 * d3) * (double)0.2F;

            fluidProject.shoot(d1, d2 + d4, d3, 1.6F, 12.0F);
            currentLevel.playSound(null, this.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.0F, 1.0F);
            currentLevel.addFreshEntity(fluidProject);

            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
            target.hurt(this.damageSources().mobAttack(this), 6.0F);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        this.spawnAtLocation(new ItemStack(Items.RED_DYE, 2));
    }
}
