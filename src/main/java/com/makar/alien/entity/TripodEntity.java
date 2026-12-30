package com.makar.alien.entity;

import com.makar.alien.AlienMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeMod;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Giant mechanical tripod. It inherits IronGolem for combat-mod compatibility and uses planted-foot
 * impacts to strike entities caught beneath its advancing legs.
 */
public final class TripodEntity extends IronGolem {
    private static final double PLAYER_SEARCH_RANGE = 192.0D;
    private static final double STOP_DISTANCE = 14.5D;
    private static final double STOP_DISTANCE_SQR = STOP_DISTANCE * STOP_DISTANCE;
    private static final EntityDataAccessor<Float> DATA_GAIT_PHASE =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_WALKING =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_GAIT_RATE =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SWING_LEG =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SWING_ACTIVE =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> DATA_SWING_ORIGIN =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> DATA_SWING_START_X =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SWING_START_Y =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SWING_START_Z =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SWING_TARGET_X =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SWING_TARGET_Y =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SWING_TARGET_Z =
            SynchedEntityData.defineId(TripodEntity.class, EntityDataSerializers.FLOAT);
    private static final float DEFAULT_GAIT_RATE = 0.0251327F;
    private int hornCooldown = 20 * 18;
    private int stepCounter;
    private final TripodSurfaceWalker surfaceWalker = new TripodSurfaceWalker(this);

    public TripodEntity(EntityType<? extends IronGolem> type, Level level) {
        super(type, level);
        this.xpReward = 48;
        // A 48-block tower with a multi-jointed, long-reaching three-leg chassis.
        this.setMaxUpStep(1.5F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_GAIT_PHASE, 0.0F);
        this.entityData.define(DATA_WALKING, false);
        this.entityData.define(DATA_GAIT_RATE, DEFAULT_GAIT_RATE);
        this.entityData.define(DATA_SWING_LEG, -1);
        this.entityData.define(DATA_SWING_ACTIVE, false);
        this.entityData.define(DATA_SWING_ORIGIN, new BlockPos(0, 0, 0));
        this.entityData.define(DATA_SWING_START_X, 0.0F);
        this.entityData.define(DATA_SWING_START_Y, 0.0F);
        this.entityData.define(DATA_SWING_START_Z, 0.0F);
        this.entityData.define(DATA_SWING_TARGET_X, 0.0F);
        this.entityData.define(DATA_SWING_TARGET_Y, 0.0F);
        this.entityData.define(DATA_SWING_TARGET_Z, 0.0F);
    }

    public float getWalkerGaitPhase() {
        return this.entityData.get(DATA_GAIT_PHASE);
    }

    public boolean isWalkerMoving() {
        return this.entityData.get(DATA_WALKING);
    }

    public float getWalkerGaitRate() {
        return this.entityData.get(DATA_GAIT_RATE);
    }

    public Vec3 getWalkerSwingStart(int leg) {
        if (!this.entityData.get(DATA_SWING_ACTIVE) || this.entityData.get(DATA_SWING_LEG) != leg) return null;
        BlockPos origin = this.entityData.get(DATA_SWING_ORIGIN);
        return new Vec3(
                origin.getX() + this.entityData.get(DATA_SWING_START_X),
                origin.getY() + this.entityData.get(DATA_SWING_START_Y),
                origin.getZ() + this.entityData.get(DATA_SWING_START_Z));
    }

    public Vec3 getWalkerSwingTarget(int leg) {
        if (!this.entityData.get(DATA_SWING_ACTIVE) || this.entityData.get(DATA_SWING_LEG) != leg) return null;
        BlockPos origin = this.entityData.get(DATA_SWING_ORIGIN);
        return new Vec3(
                origin.getX() + this.entityData.get(DATA_SWING_TARGET_X),
                origin.getY() + this.entityData.get(DATA_SWING_TARGET_Y),
                origin.getZ() + this.entityData.get(DATA_SWING_TARGET_Z));
    }

    void setWalkerSwing(int leg, Vec3 start, Vec3 target) {
        // Absolute doubles preserve large world coordinates; float offsets stay small and precise.
        BlockPos origin = BlockPos.containing(this.position());
        this.entityData.set(DATA_SWING_ORIGIN, origin);
        this.entityData.set(DATA_SWING_START_X, (float) (start.x - origin.getX()));
        this.entityData.set(DATA_SWING_START_Y, (float) (start.y - origin.getY()));
        this.entityData.set(DATA_SWING_START_Z, (float) (start.z - origin.getZ()));
        this.entityData.set(DATA_SWING_TARGET_X, (float) (target.x - origin.getX()));
        this.entityData.set(DATA_SWING_TARGET_Y, (float) (target.y - origin.getY()));
        this.entityData.set(DATA_SWING_TARGET_Z, (float) (target.z - origin.getZ()));
        this.entityData.set(DATA_SWING_LEG, leg);
        this.entityData.set(DATA_SWING_ACTIVE, true);
    }

    void clearWalkerSwing() {
        this.entityData.set(DATA_SWING_ACTIVE, false);
        this.entityData.set(DATA_SWING_LEG, -1);
    }

    void setWalkerMotion(float phase, boolean moving) {
        setWalkerMotion(phase, moving, DEFAULT_GAIT_RATE);
    }

    void setWalkerMotion(float phase, boolean moving, float gaitRate) {
        this.entityData.set(DATA_GAIT_PHASE, phase);
        this.entityData.set(DATA_WALKING, moving);
        this.entityData.set(DATA_GAIT_RATE, gaitRate);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 520.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.ATTACK_DAMAGE, 40.0D)
                .add(Attributes.ARMOR, 28.0D)
                // Combat integrations query this value while resolving melee and projectile damage.
                .add(Attributes.ARMOR_TOUGHNESS, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 192.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                // Forge 1.20.1 reads this attribute in LivingEntity.travel; custom mobs must declare it.
                .add(ForgeMod.ENTITY_GRAVITY.get(), 0.08D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FollowPlayerGoal(this));
        this.goalSelector.addGoal(5, new LongPatrolGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 64.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        // The entity's collision chassis is compact, but its visible sensor sits high on the tower.
        return 40.0F;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // The reaching legs extend well beyond the central body hitbox.
        return super.getBoundingBoxForCulling().inflate(16.0D, 2.0D, 16.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            this.surfaceWalker.tick();
            if (this.hornCooldown > 0) {
                this.hornCooldown--;
            }
            if (this.hornCooldown <= 0) {
                Player nearby = this.level().getNearestPlayer(this, 96.0D);
                if (nearby != null && nearby.isAlive() && !nearby.isSpectator()
                        && horizontalDistanceToSqr(nearby) > 256.0D) {
                    this.playSound(AlienMod.TRIPOD_HORN.get(), 5.0F,
                            0.64F + this.random.nextFloat() * 0.06F);
                    this.hornCooldown = 20 * (48 + this.random.nextInt(32));
                } else {
                    this.hornCooldown = 20 * 12;
                }
            }
        }
    }

    private double horizontalDistanceToSqr(Player player) {
        double dx = this.getX() - player.getX();
        double dz = this.getZ() - player.getZ();
        return dx * dx + dz * dz;
    }

    void setWalkerDestination(Vec3 destination) {
        this.surfaceWalker.setDestination(destination);
    }

    void clearWalkerDestination() {
        this.surfaceWalker.clearDestination();
    }

    void onFootPlant(Vec3 footContact) {
        if (!this.level().isClientSide) {
            BlockPos pos = BlockPos.containing(footContact.x, footContact.y - 0.02D, footContact.z);
            BlockState support = this.level().getBlockState(pos);
            if (!support.isAir()) {
                // The impact is visible, but the actual support block is preserved.
                this.level().levelEvent(2001, pos, Block.getId(support));
            }

            // A heavy foot clears only small growth around its contact patch. Structural
            // blocks, logs, leaves and the block currently supporting the foot are untouched.
            crushFragileGrowth(pos);
            sendFootfallShockwave(footContact);
            this.playStepSound(pos, support);
        }
    }

    private void crushFragileGrowth(BlockPos supportPos) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 6) {
                    continue;
                }
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos candidate = supportPos.offset(dx, dy, dz);
                    if (!this.level().hasChunkAt(candidate)) {
                        continue;
                    }

                    BlockState state = this.level().getBlockState(candidate);
                    if (state.hasBlockEntity()) {
                        continue;
                    }

                    boolean fragileGrowth = state.is(BlockTags.FLOWERS)
                            || state.is(BlockTags.SAPLINGS)
                            || state.is(Blocks.TALL_GRASS)
                            || state.is(Blocks.LARGE_FERN)
                            || state.is(Blocks.FERN)
                            || state.is(Blocks.DEAD_BUSH)
                            || state.is(Blocks.VINE);
                    if (fragileGrowth) {
                        this.level().destroyBlock(candidate, false, this);
                    }
                }
            }
        }
    }

    private void sendFootfallShockwave(Vec3 footContact) {
        Vec3 impactCenter = footContact.add(0.0D, 0.20D, 0.0D);
        // Broadcast a broad ground-hugging dust burst as the giant foot transfers its load.
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, impactCenter.x, impactCenter.y + 0.10D,
                    impactCenter.z, 42, 2.6D, 0.12D, 2.6D, 0.035D);
            serverLevel.sendParticles(ParticleTypes.POOF, impactCenter.x, impactCenter.y + 0.12D,
                    impactCenter.z, 18, 1.15D, 0.18D, 1.15D, 0.018D);
        }
        final double impactRadius = 8.0D;
        final double impactHeight = 3.8D;
        AABB affectedArea = new AABB(
                impactCenter.x - impactRadius, impactCenter.y - impactHeight, impactCenter.z - impactRadius,
                impactCenter.x + impactRadius, impactCenter.y + impactHeight, impactCenter.z + impactRadius);

        for (LivingEntity nearby : this.level().getEntitiesOfClass(
                LivingEntity.class, affectedArea,
                candidate -> candidate != this && candidate.isAlive() && !candidate.isSpectator())) {
            double dx = nearby.getX() - impactCenter.x;
            double dz = nearby.getZ() - impactCenter.z;
            double distanceSqr = dx * dx + dz * dz;
            if (distanceSqr > impactRadius * impactRadius
                    || Math.abs(nearby.getY() - impactCenter.y) > impactHeight) {
                continue;
            }

            if (distanceSqr < 0.0001D) {
                dx = 1.0D;
                dz = 0.0D;
                distanceSqr = 1.0D;
            }

            double distance = Math.sqrt(distanceSqr);
            // A planted leg is a true physical attack, not just a cosmetic push.
            // The damage falls off toward the edge of the contact shockwave.
            float stompDamage = (float) (34.0D - 16.0D * (distance / impactRadius));
            nearby.hurt(this.damageSources().mobAttack(this), stompDamage);

            double strength = (1.0D - distance / impactRadius) * 1.12D;
            if (nearby.isPushable()) {
                nearby.push(dx / distance * strength, 0.24D * strength, dz / distance * strength);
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
        this.playSound(AlienMod.TRIPOD_STEP.get(), 6.5F,
                0.74F + this.random.nextFloat() * 0.045F);
        if ((this.stepCounter++ & 1) == 0) {
            this.playSound(AlienMod.TRIPOD_SERVO.get(), 1.20F,
                    0.72F + this.random.nextFloat() * 0.06F);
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
            Player candidate = this.walker.level().getNearestPlayer(this.walker, PLAYER_SEARCH_RANGE);
            if (candidate == null || !candidate.isAlive() || candidate.isSpectator()
                    || this.walker.horizontalDistanceToSqr(candidate) <= STOP_DISTANCE_SQR) {
                return false;
            }
            this.target = candidate;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && this.target.isAlive() && !this.target.isSpectator()
                    && this.walker.horizontalDistanceToSqr(this.target) > STOP_DISTANCE_SQR
                    && this.walker.horizontalDistanceToSqr(this.target)
                    < PLAYER_SEARCH_RANGE * PLAYER_SEARCH_RANGE;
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

            // Let the upper sensor track the subject independently from the chassis.
            this.walker.getLookControl().setLookAt(this.target, 26.0F, 38.0F);
            if (this.repathDelay-- > 0) {
                return;
            }
            this.repathDelay = 6;

            // Approach the player's actual position, not the point behind the direction
            // they happen to be looking. Keep the 14.5-block body stand-off; the reaching
            // leg, rather than the central chassis, enters striking range.
            Vec3 toPlayer = this.target.position().subtract(this.walker.position());
            Vec3 horizontalToPlayer = new Vec3(toPlayer.x, 0.0D, toPlayer.z);
            double distanceSqr = horizontalToPlayer.lengthSqr();
            if (distanceSqr <= STOP_DISTANCE_SQR) {
                this.walker.clearWalkerDestination();
                return;
            }
            if (distanceSqr > 0.0001D) {
                Vec3 approachDirection = horizontalToPlayer.normalize();
                Vec3 destination = this.target.position().subtract(
                        approachDirection.scale(STOP_DISTANCE));
                this.walker.setWalkerDestination(destination);
            }
        }

        @Override
        public void stop() {
            this.target = null;
            this.walker.clearWalkerDestination();
        }
    }

    private static final class LongPatrolGoal extends Goal {
        private final TripodEntity walker;
        private Vec3 destination;
        private int repathDelay;
        private int patrolTicks;

        private LongPatrolGoal(TripodEntity walker) {
            this.walker = walker;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.walker.level().getNearestPlayer(this.walker, PLAYER_SEARCH_RANGE) != null) {
                return false;
            }
            // Do not jitter around every tick; wait before choosing the next long patrol route.
            if (this.walker.getRandom().nextInt(100) != 0) {
                return false;
            }
            this.destination = DefaultRandomPos.getPos(this.walker, 48, 16);
            return this.destination != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.destination != null && this.patrolTicks < 900
                    && this.walker.distanceToSqr(this.destination) > 16.0D
                    && this.walker.level().getNearestPlayer(this.walker, PLAYER_SEARCH_RANGE) == null;
        }

        @Override
        public void start() {
            this.repathDelay = 30;
            this.patrolTicks = 0;
            if (this.destination != null) {
                this.walker.setWalkerDestination(this.destination);
            }
        }

        @Override
        public void tick() {
            this.patrolTicks++;
            if (this.repathDelay-- <= 0 && this.destination != null
                    && this.walker.distanceToSqr(this.destination) > 16.0D) {
                this.repathDelay = 45;
                this.walker.setWalkerDestination(this.destination);
            }
        }

        @Override
        public void stop() {
            this.destination = null;
            this.walker.clearWalkerDestination();
        }
    }
}