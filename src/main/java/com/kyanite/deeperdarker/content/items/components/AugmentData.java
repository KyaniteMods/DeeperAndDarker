package com.kyanite.deeperdarker.content.items.components;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

public final class AugmentData {
    public static final AugmentData EMPTY = new AugmentData(ItemStack.EMPTY);
    public static final Codec<AugmentData> CODEC = ItemStack.OPTIONAL_CODEC.xmap(stack -> stack.isEmpty() ? EMPTY : new AugmentData(stack), AugmentData::stack);
    public static final StreamCodec<RegistryFriendlyByteBuf, AugmentData> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.map(stack -> stack.isEmpty() ? EMPTY : new AugmentData(stack), AugmentData::stack);
    private final ItemStack stack;

    private AugmentData(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AugmentData that = (AugmentData) o;
        return ItemStack.matches(stack, that.stack);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(stack);
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public ItemStack stack() {
        return stack;
    }

    @Override
    public String toString() {
        return "AugmentData[" +
                "stack=" + stack + ']';
    }

    public static AugmentData of(ItemStack stack) {
        if (stack.isEmpty()) {
            return EMPTY;
        }
        return new AugmentData(stack);
    }
}
