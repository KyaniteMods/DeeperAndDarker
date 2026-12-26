package com.kyanite.deeperdarker.content.items;

import com.kyanite.deeperdarker.content.CapeRackType;
import com.kyanite.deeperdarker.content.DDItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CapeRackItem extends BlockItem {
    public static final String TAG_CAPE_RACK_TYPE = "deeperdarker:cape_rack_type";
    public static final String TAG_PROFILE = "deeperdarker:profile";

    public CapeRackItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag) {
        super.appendHoverText(itemStack, level, list, tooltipFlag);
        if (level == null) return;

        Optional<ResourceKey<CapeRackType>> optionalType = getType(itemStack);
        if (optionalType.isPresent()) {
            HolderLookup.RegistryLookup<CapeRackType> lookup = level.registryAccess().lookupOrThrow(CapeRackType.RESOURCE_KEY);
            lookup.get(optionalType.get())
                    .flatMap(reference -> reference.value().description())
                    .map(component -> component.copy().withStyle(ChatFormatting.GRAY))
                    .ifPresent(list::add);
        }
    }

    public static Optional<ResourceKey<CapeRackType>> getType(ItemStack stack) {
        if (!stack.hasTag()) return Optional.empty();
        CompoundTag tag = stack.getTag();
        if (!tag.contains(TAG_CAPE_RACK_TYPE, Tag.TAG_STRING)) return Optional.empty();
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(TAG_CAPE_RACK_TYPE));
        return id == null ? Optional.empty() : Optional.of(ResourceKey.create(CapeRackType.RESOURCE_KEY, id));
    }

    public static Optional<GameProfile> getProfile(ItemStack stack) {
        if (!stack.hasTag()) return Optional.empty();
        CompoundTag tag = stack.getTag();
        GameProfile gameProfile = null;
        if (tag.contains(TAG_PROFILE, Tag.TAG_COMPOUND)) {
            gameProfile = NbtUtils.readGameProfile(tag.getCompound(TAG_PROFILE));
        } else if (tag.contains(TAG_PROFILE, Tag.TAG_STRING) && !Util.isBlank(tag.getString(TAG_PROFILE))) {
            gameProfile = new GameProfile(null, tag.getString(TAG_PROFILE));
        }
        return Optional.ofNullable(gameProfile);
    }

    public static ItemStack setProfile(ItemStack stack, @Nullable GameProfile profile) {
        if (profile == null) {
            if (!stack.hasTag()) return stack;
            stack.getTag().remove(TAG_PROFILE);
        } else {
            stack.getOrCreateTag().put(TAG_PROFILE, NbtUtils.writeGameProfile(new CompoundTag(), profile));
        }
        return stack;
    }

    public static ItemStack setType(ItemStack stack, @Nullable ResourceKey<CapeRackType> type) {
        if (type == null) {
            if (!stack.hasTag()) return stack;
            stack.getTag().remove(TAG_CAPE_RACK_TYPE);
        } else {
            stack.getOrCreateTag().putString(TAG_CAPE_RACK_TYPE, type.location().toString());
        }
        return stack;
    }

    @Override
    public void verifyTagAfterLoad(CompoundTag compoundTag) {
        super.verifyTagAfterLoad(compoundTag);
        if (compoundTag.contains(TAG_PROFILE, Tag.TAG_STRING) && !Util.isBlank(compoundTag.getString(TAG_PROFILE))) {
            GameProfile profile = new GameProfile(null, compoundTag.getString(TAG_PROFILE));
            SkullBlockEntity.updateGameprofile(profile, result -> compoundTag.put(TAG_PROFILE, NbtUtils.writeGameProfile(new CompoundTag(), result)));
        }
    }

    public static ItemStack of(ResourceKey<CapeRackType> type) {
        ItemStack stack = new ItemStack(DDItems.CAPE_RACK);
        setType(stack, type);
        return stack;
    }
}
