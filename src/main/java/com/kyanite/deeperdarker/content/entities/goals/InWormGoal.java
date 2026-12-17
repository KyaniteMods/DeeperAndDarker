package com.kyanite.deeperdarker.content.entities.goals;

import java.util.EnumSet;

import com.kyanite.deeperdarker.content.entities.Floater;
import net.minecraft.world.entity.ai.goal.Goal;

public class InWormGoal
        extends Goal {
    public final Floater floater;

    public InWormGoal(Floater floater) {
        this.floater = floater;
        setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return floater.isBody();
    }

    @Override
    public boolean canContinueToUse() {
        return floater.isBody();
    }

    @Override
    public void stop() {
        floater.getWorm().split(floater.getUUID());
    }

    @Override
    public void tick() {
    }
}


