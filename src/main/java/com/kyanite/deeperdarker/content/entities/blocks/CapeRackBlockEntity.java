package com.kyanite.deeperdarker.content.entities.blocks;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.content.DDBlockEntities;
import net.minecraft.core.BlockPos;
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
    @Nullable
    private ResolvableProfile owner;

    public CapeRackBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(DDBlockEntities.CAPE_RACK, blockPos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        if (owner != null) {
            compoundTag.put(TAG_PROFILE, ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, owner).getOrThrow());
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
    }

    @Nullable
    public ResolvableProfile getOwnerProfile() {
        return owner;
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
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.PROFILE, owner);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag compoundTag) {
        super.removeComponentsFromTag(compoundTag);
        compoundTag.remove(TAG_PROFILE);
    }
}
