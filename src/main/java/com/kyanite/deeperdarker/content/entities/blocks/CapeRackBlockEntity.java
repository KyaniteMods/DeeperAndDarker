package com.kyanite.deeperdarker.content.entities.blocks;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.content.CapeRackType;
import com.kyanite.deeperdarker.content.DDBlockEntities;
import com.kyanite.deeperdarker.content.items.components.DDDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CapeRackBlockEntity extends BlockEntity {
    private static final String TAG_PROFILE = "profile";
    private static final String TAG_TYPE = "type";
    private static final String TAG_IS_WAXED = "is_waxed";
    private static final String TAG_CUSTOM_NAME = "custom_name";
    @Nullable
    private ResolvableProfile owner;
    @Nullable
    private Holder<CapeRackType> type;
    @Nullable
    private Component customName;
    private boolean isWaxed;

    public CapeRackBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(DDBlockEntities.CAPE_RACK, blockPos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        if (owner != null) {
            compoundTag.put(TAG_PROFILE, ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, owner).getOrThrow());
        }
        if (type != null) {
            compoundTag.put(TAG_TYPE, CapeRackType.CODEC.encodeStart(NbtOps.INSTANCE, type).getOrThrow());
        }
        if (customName != null) {
            compoundTag.putString(TAG_CUSTOM_NAME, Component.Serializer.toJson(customName, provider));
        }
        compoundTag.putBoolean(TAG_IS_WAXED, isWaxed);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        if (compoundTag.contains(TAG_PROFILE)) {
            ResolvableProfile.CODEC.parse(NbtOps.INSTANCE, compoundTag.get(TAG_PROFILE))
                    .resultOrPartial(string -> DeeperDarker.LOGGER.error("Failed to load profile from cape rack: {}", string))
                    .ifPresent(this::setOwner);
        }
        if (compoundTag.contains(TAG_TYPE)) {
            CapeRackType.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), compoundTag.get(TAG_TYPE))
                    .resultOrPartial(string -> DeeperDarker.LOGGER.error("Failed to load type from cape rack: {}", string))
                    .ifPresent(this::setType);
        }
        if (compoundTag.contains(TAG_CUSTOM_NAME, CompoundTag.TAG_STRING)) {
            customName = parseCustomNameSafe(compoundTag.getString(TAG_CUSTOM_NAME), provider);
        }
        isWaxed = compoundTag.getBoolean(TAG_IS_WAXED);
    }

    @Nullable
    public ResolvableProfile getOwnerProfile() {
        return owner;
    }

    public @Nullable Holder<CapeRackType> getRackType() {
        return type;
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
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return saveCustomOnly(provider);
    }

    public void setOwner(@Nullable ResolvableProfile resolvableProfile) {
        synchronized (this) {
            owner = resolvableProfile;
        }
        updateOwnerProfile();
    }

    public void setType(@Nullable Holder<CapeRackType> type) {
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
        if (owner == null || owner.isResolved()) {
            setChanged();
            return;
        }
        owner.resolve().thenAcceptAsync(resolvableProfile -> {
            owner = resolvableProfile;
            setChanged();
        }, SkullBlockEntity.CHECKED_MAIN_THREAD_EXECUTOR);
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput dataComponentInput) {
        super.applyImplicitComponents(dataComponentInput);
        this.setOwner(dataComponentInput.get(DataComponents.PROFILE));
        this.setType(dataComponentInput.get(DDDataComponents.CAPE_RACK_TYPE));
        this.setCustomName(dataComponentInput.get(DataComponents.CUSTOM_NAME));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.PROFILE, owner);
        builder.set(DDDataComponents.CAPE_RACK_TYPE, type);
        builder.set(DataComponents.CUSTOM_NAME, customName);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag compoundTag) {
        super.removeComponentsFromTag(compoundTag);
        compoundTag.remove(TAG_PROFILE);
        compoundTag.remove(TAG_TYPE);
        compoundTag.remove(TAG_CUSTOM_NAME);
    }
}
