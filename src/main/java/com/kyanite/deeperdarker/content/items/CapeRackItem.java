package com.kyanite.deeperdarker.content.items;

import com.kyanite.deeperdarker.content.items.components.DDDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class CapeRackItem extends BlockItem {
    public CapeRackItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        super.appendHoverText(itemStack, tooltipContext, list, tooltipFlag);
        if (itemStack.has(DDDataComponents.CAPE_RACK_TYPE)) {
            itemStack.get(DDDataComponents.CAPE_RACK_TYPE).value().description()
                    .ifPresent(component -> list.add(component.copy().withStyle(ChatFormatting.GRAY)));
        }
    }
}
