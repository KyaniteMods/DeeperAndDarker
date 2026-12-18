package com.kyanite.deeperdarker.content.entities.worm;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.util.UuidEntityGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Worm implements WormLike {
    public static final String GROUP_TAG = "group";
    public static final String PARTS_TAG = "parts";

    protected final UuidEntityGetter entityGetter;
    public WormGroup group;
    public final ArrayList<UUID> parts;

    public Worm(UuidEntityGetter entityGetter, UUID uuid) {
        this.entityGetter = entityGetter;
        parts = new ArrayList<>();
        parts.add(uuid);
        group = new WormGroup(entityGetter);
        group.add(this);
    }

    public Worm(UuidEntityGetter entityGetter, ArrayList<UUID> parts) {
        this.entityGetter = entityGetter;
        this.parts = parts;
        group = WormGroup.of(this);
    }

    public Worm(UuidEntityGetter entityGetter, ArrayList<UUID> parts, WormGroup group) {
        this.entityGetter = entityGetter;
        this.parts = parts;
        this.group = group;
    }

    @Override
    public void add(WormLike wormLike) {
        if (this == wormLike) {
            throw new IllegalArgumentException("Tried to add worm to itself");
        }
        for (UUID uuid : wormLike.getParts()) {
            add(uuid);
        }
    }

    @Override
    public void add(UUID uuid) {
        int index = parts.size();
        parts.add(uuid);
        if (entityGetter.getEntity(uuid) instanceof WormEntity wormEntity) {
            wormEntity.getWorm().remove(uuid);
            wormEntity.setWorm(new WormReference(entityGetter, getHead()));
            wormEntity.updateIndex(index);
        }
    }

    @Override
    public void add(Entity entity) {
        int index = parts.size();
        parts.add(entity.getUUID());
        if (entity instanceof WormEntity wormEntity) {
            wormEntity.getWorm().remove(entity.getUUID());
            wormEntity.setWorm(new WormReference(entityGetter, getHead()));
            wormEntity.updateIndex(index);
        }
    }

    @Override
    public void remove(int index) {
        if (index >= parts.size()) return;
        UUID uuid = parts.get(index);
        parts.remove(index);
        if (entityGetter.getEntity(uuid) instanceof WormEntity wormEntity) {
            wormEntity.setWorm(new Worm(entityGetter, uuid));
            wormEntity.updateIndex(0);
        }
        if (index == 0) updateHead(uuid);
    }

    @Override
    public void remove(UUID uuid) {
        if (!parts.contains(uuid)) return;
        int index = parts.indexOf(uuid);
        parts.remove(uuid);
        if (entityGetter.getEntity(uuid) instanceof WormEntity wormEntity) {
            wormEntity.setWorm(new Worm(entityGetter, uuid));
            wormEntity.updateIndex(0);
        }
        if (index == 0) updateHead(uuid);
    }

    @Override
    public void remove(Entity entity) {
        if (!parts.contains(entity.getUUID())) return;
        int index = parts.indexOf(entity.getUUID());
        parts.remove(entity.getUUID());
        if (entity instanceof WormEntity wormEntity) {
            wormEntity.setWorm(new Worm(entityGetter, entity.getUUID()));
            wormEntity.updateIndex(0);
        }
        if (index == 0) updateHead(entity.getUUID());
    }

    private void updateHead(@Nullable UUID oldHead) {
        if (!parts.isEmpty()) {
            for (int i = 0; i < parts.size(); i++) {
                UUID uuid = parts.get(i);
                if (entityGetter.getEntity(uuid) instanceof WormEntity wormEntity) {
                    if (i == 0) {
                        wormEntity.setWorm(this);
                    } else {
                        wormEntity.setWorm(new WormReference(entityGetter, parts.get(0)));
                    }
                    wormEntity.updateIndex(i);
                }
            }
        }
        if (oldHead != null) {
            getGroup().remove(oldHead);
        }
        if (!parts.isEmpty()) {
            getGroup().add(this);
        }
    }

    @Override
    public boolean isEmpty() {
        return parts.isEmpty();
    }

    @Override
    public UUID getHead() {
        if (parts.isEmpty()) {
            return null;
        }
        return parts.get(0);
    }

    @Override
    public float getHealth() {
        float health = 0.0f;
        for (UUID uuid : getParts()) {
            if (entityGetter.getEntity(uuid) instanceof LivingEntity livingEntity) {
                health += livingEntity.getHealth();
            }
        }
        return health;
    }

    @Override
    public float calculateMaxHealth() {
        float maxHealth = 0.0f;
        for (UUID uuid : getParts()) {
            if (entityGetter.getEntity(uuid) instanceof LivingEntity livingEntity) {
                maxHealth += livingEntity.getMaxHealth();
            }
        }
        return maxHealth;
    }

    @Override
    public ArrayList<UUID> getParts() {
        return parts;
    }

    @Override
    public Optional<WormLike> split(int index) {
        if (index == 0) return Optional.of(this);
        if (index >= getParts().size()) return Optional.empty();
        UUID uuid = getParts().get(index);
        List<UUID> subList = getParts().subList(index, getParts().size());
        Worm newWorm = null;
        if (entityGetter.getEntity(uuid) instanceof WormEntity wormEntity) {
            ArrayList<UUID> newList = new ArrayList<>(subList);
            newWorm = new Worm(entityGetter, newList, group);
            group.add(newWorm);
            wormEntity.setWorm(newWorm);
            newWorm.updateHead(null);
        }
        subList.clear();
        return Optional.ofNullable(newWorm);
    }

    @Override
    public Optional<WormLike> split(UUID uuid) {
        if (getParts().contains(uuid)) {
            return split(getParts().indexOf(uuid));
        }
        return Optional.empty();
    }

    @Override
    public Optional<WormLike> disconnect(int index) {
        Optional<WormLike> worm = split(index + 1);
        remove(index);
        return worm;
    }

    @Override
    public Optional<WormLike> disconnect(UUID uuid) {
        if (!getParts().contains(uuid)) return Optional.empty();
        Optional<WormLike> worm = split(getParts().indexOf(uuid) + 1);
        remove(uuid);
        return worm;
    }

    @Override
    public Entity getEntity(int index) {
        UUID uuid = getParts().get(index);
        return entityGetter.getEntity(uuid);
    }

    @Override
    public WormGroup getGroup() {
        return group;
    }

    public void tickWorm() {
        for (int i = 0; i < getParts().size(); i++) {
            if (entityGetter.getEntity(getParts().get(i)) instanceof WormEntity wormEntity) {
                wormEntity.tickWormEntity(i);
            }
        }
    }

    public void save(UUID uuid, CompoundTag tag) {
        if (!parts.contains(uuid)) {
            DeeperDarker.LOGGER.error("Worm does not contain part {}", uuid.toString());
            return;
        }

        ListTag list = new ListTag();
        for (UUID part : parts) {
            list.add(NbtUtils.createUUID(part));
        }
        tag.put(PARTS_TAG, list);

        if (group.getFirst() == getHead()) {
            CompoundTag groupTag = new CompoundTag();
            group.save(groupTag);
            tag.put(GROUP_TAG, groupTag);
        }
    }
}
