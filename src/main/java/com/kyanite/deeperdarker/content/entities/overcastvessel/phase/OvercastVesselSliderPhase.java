package com.kyanite.deeperdarker.content.entities.overcastvessel.phase;

import com.kyanite.deeperdarker.content.entities.overcastvessel.OvercastVessel;
import com.kyanite.deeperdarker.util.DDUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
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

    public static final float UP_ANGER_PROBABILITY = 0.0f;
    public static final float DOWN_ANGER_PROBABILITY = 0.02f;
    public static final float HORIZONTAL_ANGER_PROBABILITY = 0.1f;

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
        updateTarget(vessel);
    }

    @Override
    public void end(OvercastVessel vessel) {
        vessel.setSnapToBlocks(true);
    }

    @Override
    public void tick(OvercastVessel vessel) {
        if (vessel.level().isClientSide()) return;
        phaseTime++;

        if (target.isEmpty() && !updateTarget(vessel)) return;

        if (moveTime > 0) {
            moveTime--;
            return;
        }

        boolean slideResult = slideTowardTarget(vessel);
        if (slideResult) {
            if ((vessel.verticalCollision || vessel.horizontalCollision) && target.isPresent() && target.get().position().isEmpty() && !vessel.isCracked(target.get().direction())) {
                vessel.crack(target.get().direction());
                vessel.crack(target.get().direction().getOpposite());
                moveTime = 60;
            } else {
                moveTime = 2;
            }
            Direction oldDirection = target.get().direction();
            if (!updateTarget(vessel)) return;
            else if (oldDirection != target.get().direction()) vessel.playSound(vessel.getSlideSoundEvent());
        }

        vessel.hurtPlayersInside();
    }

    public Optional<Vec3> getNextTargetPosition(OvercastVessel vessel) {
        if (vessel.getTarget() != null) {
            return Optional.of(vessel.getTarget().position());
        }
        return vessel.getHomePos() == null ? Optional.empty() : Optional.of(Vec3.atBottomCenterOf(vessel.getHomePos().pos()));
    }

    public Direction getNextTargetDirection(OvercastVessel vessel, Vec3 target) {
        if (target.subtract(vessel.position()).y() > 0.5) {
            return Direction.UP;
        }
        return DDUtil.relativeDirection(target, vessel.getBoundingBox());
    }

    protected boolean updateTarget(OvercastVessel vessel) {
        Optional<Vec3> position = getNextTargetPosition(vessel);
        if (position.isEmpty()) {
            target = Optional.empty();
            return false;
        }
        Direction direction = getNextTargetDirection(vessel, position.get());

        if (direction.getAxis().isHorizontal() && !isPathFree(vessel, direction)) {
            position = position.map(vec3 -> vec3.add(0.0, 1.0, 0.0));
            getNextTargetDirection(vessel, position.get());
        }

        float probability;
        if (direction == Direction.UP) {
            probability = UP_ANGER_PROBABILITY;
        } else if (direction == Direction.DOWN) {
            probability = DOWN_ANGER_PROBABILITY;
        } else {
            probability = HORIZONTAL_ANGER_PROBABILITY;
        }

        if (vessel.getRandom().nextFloat() < probability) {
            target = Optional.of(new Target(Optional.empty(), direction));
        } else {
            target = Optional.of(new Target(position, direction));
        }
        return true;
    }

    protected boolean slideTowardTarget(OvercastVessel vessel) {
        if (target.isEmpty()) return true;
        Target target = this.target.get();
        Direction.Axis axis = target.direction().getAxis();
        Direction.AxisDirection axisDirection = target.direction().getAxisDirection();

        Vec3 deltaMovement = vessel.getDeltaMovement();
        Vec3 oldPosition = vessel.position();
        Vec3 newDeltaMovement = Vec3.ZERO.with(axis, deltaMovement.get(axis) + axisDirection.getStep() * 0.06);

        boolean overshot = false;
        if (target.position().isPresent()) {
            double oldPoint = oldPosition.get(axis);
            double newPoint = oldPoint + newDeltaMovement.get(axis);
            double targetPoint = target.position().get().get(axis);

            if (hasOvershot(oldPoint, newPoint, targetPoint)) {
                newDeltaMovement = newDeltaMovement.with(axis, targetPoint - oldPoint);
                overshot = true;
            }
        }

        vessel.setDeltaMovement(newDeltaMovement);
        vessel.move(MoverType.SELF, vessel.getDeltaMovement());

        if (overshot) {
            newDeltaMovement = Vec3.ZERO;
            vessel.setDeltaMovement(newDeltaMovement);
        }

        boolean changedDirection = false;
        if (target.position().isPresent()) {
            changedDirection = target.direction() != getNextTargetDirection(vessel, target.position().get());
        }

        return overshot || changedDirection || vessel.position().equals(oldPosition);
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

    private static boolean hasOvershot(double oldPoint, double newPoint, double targetPoint) {
        return (oldPoint <= targetPoint && newPoint >= targetPoint) || (oldPoint >= targetPoint && newPoint <= targetPoint);
    }

    public record Target(Optional<Vec3> position, Direction direction) {
        public static final Codec<Target> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.optionalFieldOf("position").forGetter(Target::position),
                Direction.CODEC.fieldOf("direction").forGetter(Target::direction)
        ).apply(instance, Target::new));
    }
}
