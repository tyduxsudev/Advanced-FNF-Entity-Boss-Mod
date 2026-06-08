package com.example.examplemod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public abstract class BaseEntityMob extends Monster implements NeutralMob {
    private int remainingPersistentAngerTime;
    @Nullable private UUID persistentAngerTarget;

    protected BaseEntityMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
    }

    @Override
    public int getRemainingPersistentAngerTime() { return this.remainingPersistentAngerTime; }
    @Override
    public void setRemainingPersistentAngerTime(int time) { this.remainingPersistentAngerTime = time; }
    @Override
    @Nullable public UUID getPersistentAngerTarget() { return this.persistentAngerTarget; }
    @Override
    public void setPersistentAngerTarget(@Nullable UUID uuid) { this.persistentAngerTarget = uuid; }
    @Override
    public void startPersistentAngerTimer() { this.setRemainingPersistentAngerTime(200); }
}
