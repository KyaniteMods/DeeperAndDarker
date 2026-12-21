package com.kyanite.deeperdarker.content.entities.blocks;

import com.kyanite.deeperdarker.content.CapeRackType;
import com.kyanite.deeperdarker.content.DDBlockEntities;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CapeRackBlockEntity extends BlockEntity {
    private static final String TAG_PROFILE = "profile";
    private static final String TAG_TYPE = "type";
    @Nullable
    private GameProfile owner;
    @Nullable
    private ResourceKey<CapeRackType> type;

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
    }

    @Nullable
    public GameProfile getOwnerProfile() {
        return owner;
    }

    public @Nullable Holder<CapeRackType> getRackType(HolderLookup.RegistryLookup<CapeRackType> lookup) {
        return type == null ? null : lookup.getOrThrow(type);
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

    private void updateOwnerProfile() {
        SkullBlockEntity.updateGameprofile(owner, gameProfile -> {
            owner = gameProfile;
            setChanged();
        });
    }
}
