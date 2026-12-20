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
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CapeRackBlockEntity extends BlockEntity {
    private static final String TAG_PROFILE = "profile";
    private static final String TAG_TYPE = "type";
    @Nullable
    private ResolvableProfile owner;
    @Nullable
    private Holder<CapeRackType> type;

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
    }

    @Nullable
    public ResolvableProfile getOwnerProfile() {
        return owner;
    }

    public @Nullable Holder<CapeRackType> getRackType() {
        return type;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public void setOwner(@Nullable ResolvableProfile resolvableProfile) {
        synchronized (this) {
            this.owner = resolvableProfile;
        }
        this.updateOwnerProfile();
    }

    public void setType(Holder<CapeRackType> type) {
        this.type = type;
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
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.PROFILE, owner);
        builder.set(DDDataComponents.CAPE_RACK_TYPE, type);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag compoundTag) {
        super.removeComponentsFromTag(compoundTag);
        compoundTag.remove(TAG_PROFILE);
        compoundTag.remove(TAG_TYPE);
    }
}
