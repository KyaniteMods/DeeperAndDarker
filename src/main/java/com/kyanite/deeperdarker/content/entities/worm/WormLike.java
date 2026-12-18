package com.kyanite.deeperdarker.content.entities.worm;

import com.kyanite.deeperdarker.util.UuidEntityGetter;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WormLike {
    void add(WormLike worm);
    void add(UUID uuid);
    void add(Entity entity);
    void remove(int index);
    void remove(UUID uuid);
    void remove(Entity entity);
    boolean isEmpty();
    UUID getHead();
    float getHealth();
    float calculateMaxHealth();
    List<UUID> getParts();
    Optional<WormLike> split(int index);
    Optional<WormLike> split(UUID uuid);
    Optional<WormLike> disconnect(int index);
    Optional<WormLike> disconnect(UUID uuid);
    @Nullable Entity getEntity(int index);
    WormGroup getGroup();
    void save(UUID uuid, CompoundTag tag);
    static WormLike load(UuidEntityGetter level, CompoundTag tag) {
        if (tag.contains(WormReference.HEAD_TAG)) {
            return new WormReference(level, tag.getUUID(WormReference.HEAD_TAG));
        } else {
            ListTag partsTag = tag.getList(Worm.PARTS_TAG, ListTag.TAG_INT_ARRAY);
            ArrayList<UUID> parts = new ArrayList<>();
            for (Tag value : partsTag) {
                parts.add(NbtUtils.loadUUID(value));
            }
            if (tag.contains(Worm.GROUP_TAG, Tag.TAG_COMPOUND)) {
                WormGroup group = WormGroup.load(level, tag.getCompound(Worm.GROUP_TAG));
                return new Worm(level, parts, group);
            } else {
                return new Worm(level, parts);
            }
        }
    }
}
