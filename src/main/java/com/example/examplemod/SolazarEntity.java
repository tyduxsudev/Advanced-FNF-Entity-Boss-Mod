package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class SolazarEntity extends BaseEntityMob {
    private int attackCooldown = 0;
    private int flameStrikeTimer = 300; // Кулдаун супер-удара 15 секунд (300 тиков)

    public SolazarEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("§1§lSolazar"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28F)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.ARROW) || source.is(DamageTypes.THROWN)) {
            Level level = this.getCommandSenderWorld();
            if (level.isClientSide()) {
                level.addParticle(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getEyeY(), this.getZ(), 0, 0, 0);
            } else {
                this.level().playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 1.2F);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (attackCooldown > 0) { attackCooldown--; }
        if (flameStrikeTimer > 0) { flameStrikeTimer--; }

        Level currentLevel = this.getCommandSenderWorld();

        if (currentLevel.isClientSide()) {
            for (int i = 0; i < 2; ++i) {
                currentLevel.addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
            }
        }

        LivingEntity target = this.getTarget();
        if (target != null && !currentLevel.isClientSide()) {
            // МЕХАНИКА: Эпический супер-удар Огнём Душ раз в 15 секунд под ноги игроку!
            if (flameStrikeTimer == 0 && this.distanceToSqr(target) < 100.0D) {
                BlockPos targetPos = target.blockPosition();
                currentLevel.playSound(null, targetPos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.5F, 1.0F);

                if (currentLevel.getBlockState(targetPos).isAir()) {
                    currentLevel.setBlockAndUpdate(targetPos, Blocks.SOUL_FIRE.defaultBlockState());
                }
                flameStrikeTimer = 300; // Сброс таймера на 15 сек
            }

            if (attackCooldown == 0 && this.distanceToSqr(target) < 144.0D) {
                launchGlassShard(target);
                attackCooldown = 60;
            }
        }
    }

    private void launchGlassShard(LivingEntity target) {
        Level level = this.level();
        Snowball shard = new Snowball(level, this);
        shard.setItem(new ItemStack(Items.BLUE_STAINED_GLASS_PANE));

        double d1 = target.getX() - this.getX();
        double d2 = target.getEyeY() - 1.1D - shard.getY();
        double d3 = target.getZ() - this.getZ();
        double d4 = Math.sqrt(d1 * d1 + d3 * d3) * 0.2D;

        shard.shoot(d1, d2 + d4, d3, 2.0F, 4.0F);
        level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.0F);
        level.addFreshEntity(shard);

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        target.hurt(this.damageSources().mobAttack(this), 6.0F);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
        super.dropCustomDeathLoot(source, looting, hitByPlayer);
        this.spawnAtLocation(new ItemStack(Items.AMETHYST_SHARD, 3));
    }
}
