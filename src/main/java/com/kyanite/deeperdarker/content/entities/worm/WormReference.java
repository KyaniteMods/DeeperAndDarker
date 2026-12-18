package com.kyanite.deeperdarker.content.entities.worm;

import com.kyanite.deeperdarker.util.UuidEntityGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record WormReference(UuidEntityGetter level, UUID head) implements WormLike {
    public static final String HEAD_TAG = "head";

    @Override
    public void add(WormLike worm) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().add(worm);
        }
    }

    @Override
    public void add(UUID uuid) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().add(uuid);
        }
    }

    @Override
    public void add(Entity entity) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().add(entity);
        }
    }

    @Override
    public void remove(int index) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().remove(index);
        }
    }

    @Override
    public void remove(UUID uuid) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().remove(uuid);
        }
    }

    @Override
    public void remove(Entity entity) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().remove(entity);
        }
    }

    @Override
    public boolean isEmpty() {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().isEmpty();
        }
        return false;
    }

    @Override
    public UUID getHead() {
        return head;
    }

    @Override
    public float getHealth() {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().getHealth();
        }
        return 0.0f;
    }

    @Override
    public float calculateMaxHealth() {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().calculateMaxHealth();
        }
        return 0.0f;
    }

    @Override
    public List<UUID> getParts() {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().getParts();
        }
        return List.of();
    }

    @Override
    public Optional<WormLike> split(int index) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().split(index);
        }
        return Optional.empty();
    }

    @Override
    public Optional<WormLike> split(UUID uuid) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().split(uuid);
        }
        return Optional.empty();
    }

    @Override
    public Optional<WormLike> disconnect(int index) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().disconnect(index);
        }
        return Optional.empty();
    }

    @Override
    public Optional<WormLike> disconnect(UUID uuid) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().disconnect(uuid);
        }
        return Optional.empty();
    }

    @Override
    public Entity getEntity(int index) {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().getEntity(index);
        }
        return null;
    }

    @Override
    public WormGroup getGroup() {
        if (level.getEntity(head) instanceof WormEntity wormEntity) {
            return wormEntity.getWorm().getGroup();
        }
        return null;
    }

    @Override
    public void save(UUID uuid, CompoundTag tag) {
        tag.put(HEAD_TAG, NbtUtils.createUUID(head));
    }
}
