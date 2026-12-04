package com.tr4nce.rabbittools.torch;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

final class ProtectionTorchItem extends BlockItem {
    private static final String TOOLTIP = "tooltip.rabbittools.torch.";

    ProtectionTorchItem(ProtectionTorchBlock block) {
        super(block, new Properties());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        var block = (ProtectionTorchBlock) getBlock();
        var defaults = block.defaultRange();
        int defaultWidth = defaults.radius() * 2 + 1;
        int maxWidth = block.maxRadius() * 2 + 1;
        tooltip.add(Component.translatable(TOOLTIP + "effect").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(TOOLTIP + "usage").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(TOOLTIP + "permission").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(TOOLTIP + "default_range", defaultWidth, defaultWidth,
                defaults.up(), defaults.down()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(TOOLTIP + "max_range", maxWidth, maxWidth,
                TorchRange.MAX_VERTICAL).withStyle(ChatFormatting.DARK_GRAY));
    }
}
