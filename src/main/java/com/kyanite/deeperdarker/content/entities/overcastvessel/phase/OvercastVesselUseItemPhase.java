package com.kyanite.deeperdarker.content.entities.overcastvessel.phase;

import com.kyanite.deeperdarker.content.entities.overcastvessel.OvercastVessel;
import com.kyanite.deeperdarker.content.entities.overcastvessel.OvercastVesselItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class OvercastVesselUseItemPhase extends OvercastVesselPhase {
    public static final MapCodec<OvercastVesselUseItemPhase> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.CODEC.listOf().<Deque<ItemStack>>xmap(ArrayDeque::new, ArrayList::new).fieldOf("stacks").forGetter(phase -> phase.stacks),
            Codec.INT.fieldOf("ticks_between_uses").forGetter(phase -> phase.ticksBetweenUses),
            Codec.INT.fieldOf("cooldown").forGetter(phase -> phase.cooldown)
    ).apply(instance, OvercastVesselUseItemPhase::new));
    private final Deque<ItemStack> stacks;
    private final int ticksBetweenUses;
    private int cooldown;

    public OvercastVesselUseItemPhase(Deque<ItemStack> stacks, int ticksBetweenUses, int cooldown) {
        this.stacks = stacks;
        this.ticksBetweenUses = ticksBetweenUses;
        this.cooldown = cooldown;
    }

    public OvercastVesselUseItemPhase(List<ItemStack> stacks, int ticksBetweenUses, int cooldown) {
        this(new ArrayDeque<>(stacks), ticksBetweenUses, cooldown);
    }

    public OvercastVesselUseItemPhase(List<ItemStack> stacks, int ticksBetweenUses) {
        this(stacks, ticksBetweenUses, 0);
    }

    public OvercastVesselUseItemPhase(ItemStack stack) {
        this(List.of(stack), 0, 0);
    }

    @Override
    public boolean shouldContinue(OvercastVessel vessel) {
        return !stacks.isEmpty();
    }

    @Override
    public void start(OvercastVessel vessel) {
        vessel.move(MoverType.SELF, new Vec3(0.0, -0.5, 0.0));
    }

    @Override
    public void tick(OvercastVessel vessel) {
        if (cooldown == 0) {
            ItemStack stack = stacks.removeFirst();
            vessel.level().addFreshEntity(new OvercastVesselItem(vessel.level(), stack, vessel));
            cooldown = ticksBetweenUses;
        } else {
            cooldown--;
        }
    }

    @Override
    public MapCodec<? extends OvercastVesselPhase> codec() {
        return CODEC;
    }

    @Override
    public OvercastVesselPhaseType getType() {
        return OvercastVesselPhaseType.USE_ITEM;
    }
}
