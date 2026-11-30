package com.kyanite.deeperdarker.content.entities.overcastvessel.phase;

import com.kyanite.deeperdarker.content.entities.overcastvessel.OvercastVessel;
import com.kyanite.deeperdarker.util.DDUtil;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class OvercastVesselSliderPhase extends OvercastVesselPhase {
    public static final MapCodec<OvercastVesselSliderPhase> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("max_phase_time").forGetter(phase -> phase.maxPhaseTime),
            Codec.INT.fieldOf("phase_time").forGetter(phase -> phase.phaseTime),
            Target.CODEC.optionalFieldOf("target").forGetter(phase -> phase.target),
            Codec.INT.fieldOf("move_time").forGetter(phase -> phase.moveTime)
    ).apply(instance, OvercastVesselSliderPhase::new));
    private final int maxPhaseTime;
    private int phaseTime;
    private Optional<Target> target;
    private int moveTime;

    private OvercastVesselSliderPhase(int maxPhaseTime, int phaseTime, Optional<Target> target, int moveTime) {
        this.maxPhaseTime = maxPhaseTime;
        this.phaseTime = phaseTime;
        this.target = target;
        this.moveTime = moveTime;
    }

    public OvercastVesselSliderPhase(int maxPhaseTime) {
        this(maxPhaseTime, 0, Optional.empty(), 0);
    }

    @Override
    public boolean shouldContinue(OvercastVessel vessel) {
        return phaseTime < maxPhaseTime && target.isPresent();
    }

    public void initialize(OvercastVessel vessel) {
        vessel.setSnapToBlocks(false);
        recalculateTargetAndDirection(vessel);
    }

    @Override
    public void end(OvercastVessel vessel) {
        vessel.setSnapToBlocks(true);
    }

    @Override
    public void tick(OvercastVessel vessel) {
        if (vessel.level().isClientSide()) return;
        phaseTime++;

        if (target.isEmpty() && !recalculateTargetAndDirection(vessel)) return;

        if (moveTime > 0) {
            moveTime--;
            return;
        }

        Pair<Boolean, Vec3> slideResult = slideTowardTarget(vessel);
        if (slideResult.getFirst()) {
            if ((vessel.verticalCollision || vessel.horizontalCollision) && slideResult.getSecond().lengthSqr() > 0.002 && !vessel.isCracked(target.get().direction())) {
                vessel.crack(target.get().direction());
                moveTime = 20;
            } else {
                moveTime = 2;
            }
            if (!recalculateTargetAndDirection(vessel)) return;
            else vessel.playSound(vessel.getSlideSoundEvent());
        }

        vessel.hurtPlayersInside();
    }

    public Optional<Vec3> recalculateTarget(OvercastVessel vessel) {
        if (vessel.getTarget() != null) {
            return Optional.of(vessel.getTarget().position());
        }
        return vessel.getHomePos() == null ? Optional.empty() : Optional.of(Vec3.atBottomCenterOf(vessel.getHomePos().pos()));
    }

    public Direction updateDirection(OvercastVessel vessel, Vec3 target) {
        if (target.subtract(vessel.position()).y() > 0.5) {
            return Direction.UP;
        }
        return DDUtil.relativeDirection(target, vessel.getBoundingBox());
    }

    protected boolean recalculateTargetAndDirection(OvercastVessel vessel) {
        Optional<Vec3> position = recalculateTarget(vessel);
        if (position.isEmpty()) {
            target = Optional.empty();
            return false;
        }
        Direction direction = updateDirection(vessel, position.get());

        if (direction.getAxis().isHorizontal() && !isPathFree(vessel, direction)) {
            position = position.map(vec3 -> vec3.add(0.0, 1.0, 0.0));
            updateDirection(vessel, position.get());
        }

        target = Optional.of(new Target(position.get(), direction));
        return true;
    }

    /**
     * @return whether it stopped sliding and delta movement
     */
    protected Pair<Boolean, Vec3> slideTowardTarget(OvercastVessel vessel) {
        if (target.isEmpty()) return Pair.of(true, Vec3.ZERO);
        Target target = this.target.get();

        Vec3 deltaMovement = vessel.getDeltaMovement();
        Vec3 oldPosition = vessel.position();
        Vec3 vectorToTarget = target.position().subtract(vessel.position()).multiply(
                Mth.abs(target.direction().getStepX()),
                Mth.abs(target.direction().getStepY()),
                Mth.abs(target.direction().getStepZ())
        );
        Vec3 newDeltaMovement = new Vec3(
                deltaMovement.x() + target.direction().getStepX() * 0.06,
                deltaMovement.y() + target.direction().getStepY() * 0.06,
                deltaMovement.z() + target.direction().getStepZ() * 0.06
        );
        double distanceToTarget = vectorToTarget.x() * target.direction().getStepX() + vectorToTarget.y() * target.direction().getStepY() + vectorToTarget.z() * target.direction().getStepZ();
        double distanceToMovement = newDeltaMovement.x() * target.direction().getStepX() + newDeltaMovement.y() * target.direction().getStepY() + newDeltaMovement.z() * target.direction().getStepZ();
        if (distanceToTarget < distanceToMovement) {
            newDeltaMovement = vectorToTarget;
        } else if (target.direction().getAxis().isHorizontal()) {
            Optional<Vec3> newTargetOptional = recalculateTarget(vessel);
            if (newTargetOptional.isPresent()) {
                Vec3 newTarget = newTargetOptional.get();
                this.target = this.target.map(original -> new Target(original.position().add(
                        Mth.abs(original.direction().getStepX()) * (newTarget.x() - original.position().x()),
                        Mth.abs(original.direction().getStepY()) * (newTarget.y() - original.position().y()),
                        Mth.abs(original.direction().getStepZ()) * (newTarget.z() - original.position().z())
                ), original.direction()));
                target = this.target.get();
            }
        }

        vessel.setDeltaMovement(newDeltaMovement);
        vessel.move(MoverType.SELF, vessel.getDeltaMovement());
        if ((vessel.getX() - target.position().x()) * target.direction().getStepX() == 0
                && (vessel.getY() - target.position().y()) * target.direction().getStepY() == 0
                && (vessel.getZ() - target.position().z()) * target.direction().getStepZ() == 0) {
            vessel.setDeltaMovement(Vec3.ZERO);
            return Pair.of(true, newDeltaMovement);
        }
        return Pair.of(vessel.position().equals(oldPosition), newDeltaMovement);
    }

    protected boolean isPathFree(OvercastVessel vessel, Direction direction) {
        if (direction.getAxis().isVertical()) return true;
        AABB aabb = vessel.getBoundingBox().deflate(0.01).expandTowards(Vec3.atLowerCornerOf(direction.getNormal()));
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int z = Mth.floor(aabb.minZ); z < aabb.maxZ; z++) {
            for (int x = Mth.floor(aabb.minX); x < aabb.maxX; x++) {
                if (!vessel.level().getBlockState(mutablePos.set(x, Mth.floor(vessel.getY()), z)).isAir()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public MapCodec<? extends OvercastVesselPhase> codec() {
        return CODEC;
    }

    @Override
    public OvercastVesselPhaseType getType() {
        return OvercastVesselPhaseType.SLIDER;
    }

    public record Target(Vec3 position, Direction direction) {
        public static final Codec<Target> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("position").forGetter(Target::position),
                Direction.CODEC.fieldOf("direction").forGetter(Target::direction)
        ).apply(instance, Target::new));
    }
}
