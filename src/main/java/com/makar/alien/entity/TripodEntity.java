package com.makar.alien.entity;

import com.makar.alien.AlienMod;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

/**
 * Mechanical walker deliberately inherits from IronGolem so mob-material systems
 * can identify it as a golem. Its own AI follows nearby players without attacking them.
 */
public final class TripodEntity extends IronGolem {
    private static final double FOLLOW_RANGE_BLOCKS = 72.0D;
    private static final double STOP_FOLLOWING_SQR = 64.0D; // keep a respectful 8-block gap
    private int hornCooldown = 20 * 18;
    private int stepCounter;

    public TripodEntity(EntityType<? extends IronGolem> type, Level level) {
        super(type, level);
        this.xpReward = 28;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AttributeSupplier.builder()
                .add(Attributes.MAX_HEALTH, 260.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.18D)
                .add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.ARMOR, 22.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowPlayerGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 48.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        // No melee or target goals: it stalks the player instead of attacking them.
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            if (this.hornCooldown > 0) {
                this.hornCooldown--;
            }
            if (this.hornCooldown <= 0) {
                Player nearby = this.level().getNearestPlayer(this, 76.0D);
                if (nearby != null && nearby.isAlive() && !nearby.isSpectator()
                        && this.distanceToSqr(nearby) > 144.0D) {
                    // Long-range horn call; rare enough to feel like an environmental warning.
                    this.playSound(AlienMod.TRIPOD_HORN.get(), 5.0F,
                            0.64F + this.random.nextFloat() * 0.06F);
                    this.hornCooldown = 20 * (48 + this.random.nextInt(32));
                } else {
                    this.hornCooldown = 20 * 9;
                }
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AlienMod.TRIPOD_HIT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AlienMod.TRIPOD_SHUTDOWN.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(AlienMod.TRIPOD_STEP.get(), 2.3F,
                0.72F + this.random.nextFloat() * 0.08F);
        if ((this.stepCounter++ & 1) == 0) {
            this.playSound(AlienMod.TRIPOD_SERVO.get(), 0.65F,
                    0.82F + this.random.nextFloat() * 0.10F);
        }
    }

    private static final class FollowPlayerGoal extends Goal {
        private final TripodEntity walker;
        private Player target;
        private int repathDelay;

        private FollowPlayerGoal(TripodEntity walker) {
            this.walker = walker;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player candidate = this.walker.level().getNearestPlayer(this.walker, FOLLOW_RANGE_BLOCKS);
            if (candidate == null || !candidate.isAlive() || candidate.isSpectator()
                    || this.walker.distanceToSqr(candidate) <= STOP_FOLLOWING_SQR) {
                return false;
            }
            this.target = candidate;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && this.target.isAlive() && !this.target.isSpectator()
                    && this.walker.distanceToSqr(this.target) > STOP_FOLLOWING_SQR
                    && this.walker.distanceToSqr(this.target) < FOLLOW_RANGE_BLOCKS * FOLLOW_RANGE_BLOCKS;
        }

        @Override
        public void start() {
            this.repathDelay = 0;
        }

        @Override
        public void tick() {
            if (this.target == null) {
                return;
            }
            this.walker.getLookControl().setLookAt(this.target, 25.0F, 25.0F);
            double distanceSqr = this.walker.distanceToSqr(this.target);
            if (distanceSqr <= 100.0D) {
                this.walker.getNavigation().stop();
            } else if (this.repathDelay-- <= 0) {
                this.repathDelay = 8;
                this.walker.getNavigation().moveTo(this.target, 0.92D);
            }
        }

        @Override
        public void stop() {
            this.target = null;
            this.walker.getNavigation().stop();
        }
    }
}