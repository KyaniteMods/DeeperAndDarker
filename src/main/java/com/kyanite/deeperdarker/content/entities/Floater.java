package com.kyanite.deeperdarker.content.entities;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.content.DDCriteriaTriggers;
import com.kyanite.deeperdarker.content.DDEntities;
import com.kyanite.deeperdarker.content.entities.goals.InWormGoal;
import com.kyanite.deeperdarker.content.entities.worm.Worm;
import com.kyanite.deeperdarker.content.entities.worm.WormEntity;
import com.kyanite.deeperdarker.content.entities.worm.WormLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class Floater extends Vex implements WormEntity {
    public static final String WORM_TAG = "worm";
    public static final String SPECIAL_TAG = "special";

    public static final int MAX_AGE = 3600;

    public static final EntityDataAccessor<Boolean> DATA_ID_SPECIAL = SynchedEntityData.defineId(Floater.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_ID_IS_BODY = SynchedEntityData.defineId(Floater.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private WormLike wormLike;
    private int age;

    public Floater(EntityType<? extends Vex> entityType, Level level) {
        super(entityType, level);
        if (level instanceof ServerLevel serverLevel) {
            setWorm(new Worm(serverLevel, getUUID()));
            getWorm().getGroup().finish();
        }
        moveControl = new FloaterMoveControl(this);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new InWormGoal(this));
        removeAllGoals(goal -> goal instanceof LookAtPlayerGoal);
        removeAllGoals(goal -> goal instanceof VexChargeAttackGoal);
        goalSelector.addGoal(4, new FloaterChargeAttackGoal());
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_ID_SPECIAL, false);
        entityData.define(DATA_ID_IS_BODY, false);
    }

    public static AttributeSupplier createFloaterAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28.0).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.FOLLOW_RANGE, 64.0).build();
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return true;
    }

    @Override
    public WormLike getWorm() {
        return wormLike;
    }

    @Override
    public void setWorm(@Nullable WormLike worm) {
        this.wormLike = worm;
    }

    @Override
    public void tickWormEntity(int index) {
        if (index == 0) return;

        Entity entity = getWorm().getEntity(index - 1);
        if (entity == null) return;

        double d = distanceTo(entity);
        float f = entity.getBbWidth();
        Vec3 vec3 = new Vec3(entity.getX() - getX(), entity.getY() - getY(), entity.getZ() - getZ()).normalize().scale(Math.max(d - f, 0.0));
        moveTo(getX() + vec3.x, getY() + vec3.y, getZ() + vec3.z);
        getLookControl().setLookAt(entity, 90, 90);
    }

    @Override
    public void updateIndex(int index) {
        if (level().isClientSide()) return;
        entityData.set(DATA_ID_IS_BODY, index > 0);
    }

    @Override
    protected void customServerAiStep() {
        if (getWorm() instanceof Worm worm) {
            worm.tickWorm();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (getMaxAge().isPresent() && age++ >= getMaxAge().getAsInt() && getWorm().getGroup().getFirst().equals(getUUID())) {
                new ArrayList<>(getWorm().getParts()).stream().map(uuid -> ((ServerLevel) level()).getEntity(uuid)).filter(Objects::nonNull).forEach(Entity::discard);
            }
        }
    }

    public OptionalInt getMaxAge() {
        return OptionalInt.of(MAX_AGE);
    }

    class FloaterChargeAttackGoal extends VexChargeAttackGoal {
        public FloaterChargeAttackGoal() {
            super();
        }

        @Override
        public boolean canUse() {
            LivingEntity livingEntity = Floater.this.getTarget();
            if (livingEntity != null && livingEntity.isAlive() && !Floater.this.getMoveControl().hasWanted() && Floater.this.random.nextInt(reducedTickDelay(Floater.this.chargeDelay())) == 0) {
                return Floater.this.distanceToSqr(livingEntity) > (Floater.this.chargeMinimumDistance() * Floater.this.chargeMinimumDistance());
            }
            return false;
        }

        @Override
        public void start() {
            LivingEntity livingEntity = Floater.this.getTarget();
            if (livingEntity != null) {
                Vec3 vec3 = livingEntity.getEyePosition();
                Floater.this.moveControl.setWantedPosition(vec3.x, vec3.y, vec3.z, 1.0F);
            }

            Floater.this.setIsCharging(true);
            if (Floater.this.getChargeSound() != null) {
                Floater.this.playSound(Floater.this.getChargeSound(), 1.0F, 1.0F);
            }
        }
    }

    class FloaterMoveControl
            extends MoveControl {
        public FloaterMoveControl(Vex vex2) {
            super(vex2);
        }

        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO) {
                return;
            }
            Vec3 vec3 = new Vec3(this.wantedX - Floater.this.getX(), this.wantedY - Floater.this.getY(), this.wantedZ - Floater.this.getZ());
            double d = vec3.length();
            if (d < Floater.this.getBoundingBox().getSize()) {
                this.operation = Operation.WAIT;
                Floater.this.setDeltaMovement(Floater.this.getDeltaMovement().scale(0.5));
            } else {
                Floater.this.setDeltaMovement(Floater.this.getDeltaMovement().add(vec3.scale(this.speedModifier * 0.05 / d)));
            }

            Floater.this.getLookControl().setLookAt(wantedX, wantedY, wantedZ);
            Floater.this.yBodyRot = Floater.this.getYRot();
        }
    }

    public boolean isLastRemaining() {
        if (level().isClientSide()) {
            return false;
        }
        final ServerLevel serverLevel = (ServerLevel) level();
        for (UUID worm : getWorm().getGroup().getWorms()) {
            if (serverLevel.getEntity(worm) instanceof WormEntity wormEntity) {
                if (wormEntity.getWorm().getParts().stream().map(serverLevel::getEntity)
                        .anyMatch(entity -> entity instanceof LivingEntity livingEntity && !livingEntity.isDeadOrDying())) {
                    return false;
                }
            }
        }
        return true;
    }

    public static Floater generateWorm(int size, double x, double y, double z, ServerLevel level) {
        return generateWorm(DDEntities.FLOATER, size, x, y, z, level);
    }

    public static <T extends Floater> T generateWorm(EntityType<T> entityType, int size, double x, double y, double z, ServerLevel level) {
        if (size == 0) throw new IllegalArgumentException("Floater worm size should be more than 0");
        T parent = entityType.create(level);
        if (parent != null) {
            parent.setSpecial(true);
            parent.moveTo(x, y, z);
            level.addFreshEntity(parent);
        }
        if (size == 1 || parent == null) return parent;
        T head = parent;
        for (int i = 0; i < size - 1; i++) {
            T tail = entityType.create(level);
            if (tail != null) {
                tail.moveTo(x, y, z);
                parent.getWorm().add(tail);
                parent = tail;
                level.addFreshEntity(tail);
            }
        }
        head.getWorm().getGroup().finish();
        return parent;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public int getMaxHeadXRot() {
        return 180;
    }

    @Override
    public int getMaxHeadYRot() {
        return 180;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        if (!level().isClientSide()) {
            CompoundTag wormTag = new CompoundTag();
            getWorm().save(getUUID(), wormTag);
            compoundTag.put(WORM_TAG, wormTag);
        }
        compoundTag.putBoolean(SPECIAL_TAG, isSpecial());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        if (level() instanceof ServerLevel serverLevel && compoundTag.contains(WORM_TAG, Tag.TAG_COMPOUND)) {
            setWorm(WormLike.load(serverLevel, compoundTag.getCompound(WORM_TAG)));
        }
        setSpecial(compoundTag.getBoolean(SPECIAL_TAG));
    }

    public void setSpecial(boolean value) {
        entityData.set(DATA_ID_SPECIAL, value);
    }

    public boolean isSpecial() {
        return entityData.get(DATA_ID_SPECIAL);
    }

    public boolean isBody() {
        return entityData.get(DATA_ID_IS_BODY);
    }

    public void onWormRemoved(RemovalReason removalReason) {
        if (removalReason != RemovalReason.KILLED) return;
        if (!(getKillCredit() instanceof ServerPlayer serverPlayer)) return;
        if (isLastRemaining()) {
            DamageSource damageSource = getLastDamageSource();
            if (damageSource == null) {
                damageSource = damageSources().generic();
            }
            DDCriteriaTriggers.PLAYER_KILLED_WORM.trigger(serverPlayer, this, damageSource);
        }
    }

    public void remove(RemovalReason removalReason, Floater oldHead, @Nullable Floater newHead) {
        if (oldHead == this && newHead != null && oldHead != newHead) {
            newHead.setWorm(getWorm());
        }

        if (newHead != null) {
            newHead.getWorm().disconnect(getUUID());
        } else {
            onWormRemoved(removalReason);
        }
    }

    @Override
    public void remove(RemovalReason removalReason) {
        super.remove(removalReason);

        if (level().isClientSide()) return;

        if (getWorm().isEmpty()) {
            DeeperDarker.LOGGER.error("Worm is empty when removing entity");
        } else {
            Floater oldHead = (Floater) getWorm().getEntity(0);
            getWorm().disconnect(getUUID());
            Floater newHead = getWorm().isEmpty() ? null : (Floater) getWorm().getEntity(0);

            remove(removalReason, oldHead, newHead);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Nullable
    public SoundEvent getChargeSound() {
        return null;
    }

    public int chargeDelay() {
        return 7;
    }

    public double chargeMinimumDistance() {
        return 2.0;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions entityDimensions) {
        return entityDimensions.height / 2.0f;
    }

    @Override
    public MobType getMobType() {
        return DDMobType.SCULK;
    }
}
