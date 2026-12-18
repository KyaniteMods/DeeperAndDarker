package com.kyanite.deeperdarker.content.entities.worm;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.util.UuidEntityGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.UUID;

public class WormGroup {
    public static final String WORMS_TAG = "worms";
    public static final String MAX_HEALTH_TAG = "max_health";
    private UuidEntityGetter entityGetter;
    private ArrayList<UUID> worms;
    private float maxHealth;

    public WormGroup(UuidEntityGetter entityGetter) {
        this.entityGetter = entityGetter;
        worms = new ArrayList<>();
    }

    public WormGroup(UuidEntityGetter entityGetter, ArrayList<UUID> worms, float maxHealth) {
        this.entityGetter = entityGetter;
        this.worms = worms;
        this.maxHealth = maxHealth;
    }

    public static WormGroup of(Worm worm) {
        WormGroup group = new WormGroup(worm.entityGetter);
        group.add(worm);
        return group;
    }

    private void addRaw(UUID uuid) {
        if (!worms.contains(uuid)) worms.add(uuid);
    }

    public void add(WormGroup group) {
        for (UUID head : group.worms) {
            addRaw(head);
            if (entityGetter.getEntity(head) instanceof WormEntity wormEntity) {
                ((Worm) wormEntity.getWorm()).group = this;
            }
        }
    }

    public void add(Worm worm) {
        if (worm.isEmpty()) {
            DeeperDarker.LOGGER.error("Tried to add empty worm to worm group");
            return;
        }
        if (worm.group != this && worm.group != null) {
            add(worm.group);
        } else {
            addRaw(worm.getHead());
        }
        worm.group = this;
    }

    public void remove(UUID uuid) {
        worms.removeIf(uuid1 -> uuid1.equals(uuid));
    }

    public ArrayList<UUID> getWorms() {
        return worms;
    }

    public void finish() {
        maxHealth = 0.0f;
        for (UUID head : worms) {
            if (entityGetter.getEntity(head) instanceof WormEntity wormEntity) {
                maxHealth += wormEntity.getWorm().calculateMaxHealth();
            }
        }
    }

    public UUID get(int index) {
        return worms.get(index);
    }

    public UUID getFirst() {
        if (worms.isEmpty()) {
            return null;
        }
        return get(0);
    }

    public float getHealth() {
        float health = 0.0f;
        for (UUID head : worms) {
            if (entityGetter.getEntity(head) instanceof WormEntity wormEntity) {
                health += wormEntity.getWorm().getHealth();
            }
        }
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public void save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (UUID head : worms) {
            list.add(NbtUtils.createUUID(head));
        }
        tag.put(WORMS_TAG, list);
        tag.putFloat(MAX_HEALTH_TAG, maxHealth);
    }

    public static WormGroup load(UuidEntityGetter entityGetter, CompoundTag tag) {
        ListTag wormsTag = tag.getList(WORMS_TAG, ListTag.TAG_INT_ARRAY);
        ArrayList<UUID> worms = new ArrayList<>();
        for (Tag value : wormsTag) {
            UUID uuid = NbtUtils.loadUUID(value);
            worms.add(uuid);
        }
        float maxHealth = tag.getFloat(MAX_HEALTH_TAG);
        return new WormGroup(entityGetter, worms, maxHealth);
    }
}
