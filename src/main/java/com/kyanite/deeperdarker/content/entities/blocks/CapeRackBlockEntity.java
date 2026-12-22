package com.kyanite.deeperdarker.content.entities.blocks;

import com.kyanite.deeperdarker.content.CapeRackType;
import com.kyanite.deeperdarker.content.DDBlockEntities;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CapeRackBlockEntity extends BlockEntity {
    public static final String TAG_PROFILE = "profile";
    public static final String TAG_TYPE = "type";
    public static final String TAG_IS_WAXED = "is_waxed";
    public static final String TAG_CUSTOM_NAME = "custom_name";
    @Nullable
    private GameProfile owner;
    @Nullable
    private ResourceKey<CapeRackType> type;
    @Nullable
    private Component customName;
    private boolean isWaxed;

    public CapeRackBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(DDBlockEntities.CAPE_RACK, blockPos, blockState);
    }

    @Override
    public void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        if (owner != null) {
            CompoundTag profileTag = new CompoundTag();
            NbtUtils.writeGameProfile(profileTag, owner);
            compoundTag.put(TAG_PROFILE, profileTag);
        }
        if (type != null) {
            compoundTag.putString(TAG_TYPE, type.location().toString());
        }
        if (customName != null) {
            compoundTag.putString(TAG_CUSTOM_NAME, Component.Serializer.toJson(customName));
        }
        compoundTag.putBoolean(TAG_IS_WAXED, isWaxed);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains(TAG_PROFILE)) {
            this.setOwner(NbtUtils.readGameProfile(compoundTag.getCompound(TAG_PROFILE)));
        }
        if (compoundTag.contains(TAG_TYPE, CompoundTag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(compoundTag.getString(TAG_TYPE));
            if (id != null) {
                type = ResourceKey.create(CapeRackType.RESOURCE_KEY, id);
            }
        }
        if (compoundTag.contains(TAG_CUSTOM_NAME, CompoundTag.TAG_STRING)) {
            customName = Component.Serializer.fromJson(compoundTag.getString(TAG_CUSTOM_NAME));
        }
        isWaxed = compoundTag.getBoolean(TAG_IS_WAXED);
    }

    @Nullable
    public GameProfile getOwnerProfile() {
        return owner;
    }

    public @Nullable Holder<CapeRackType> getRackType(HolderLookup.RegistryLookup<CapeRackType> lookup) {
        return type == null ? null : lookup.getOrThrow(type);
    }

    public @Nullable Component getCustomName() {
        return customName;
    }

    public boolean isWaxed() {
        return isWaxed;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    public void setOwner(@Nullable GameProfile resolvableProfile) {
        synchronized (this) {
            owner = resolvableProfile;
        }
        updateOwnerProfile();
    }

    public void setType(@Nullable ResourceKey<CapeRackType> type) {
        this.type = type;
    }

    public void setCustomName(@Nullable Component customName) {
        this.customName = customName;
    }

    public boolean setWaxed(boolean isWaxed) {
        if (this.isWaxed != isWaxed) {
            this.isWaxed = isWaxed;
            setChanged();
            if (hasLevel()) {
                getLevel().sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
            }
            return true;
        }
        return false;
    }

    private void updateOwnerProfile() {
        SkullBlockEntity.updateGameprofile(owner, gameProfile -> {
            owner = gameProfile;
            setChanged();
        });
    }
}
