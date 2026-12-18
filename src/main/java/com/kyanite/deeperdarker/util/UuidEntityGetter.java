package com.kyanite.deeperdarker.util;

import net.minecraft.world.entity.Entity;

import java.util.UUID;

public interface UuidEntityGetter {
    Entity getEntity(UUID uuid);
}
