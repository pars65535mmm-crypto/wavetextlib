package com.tyami.watelib.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Test stick using vanilla {@link Component} with {@code §§} inline tags (no {@link IAnimatedTextItem})
 * to verify global rendering across tooltips, item names, JEI/EMI, books, etc.
 */
public final class InlineTagStickItem extends Item {
    public InlineTagStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable("item.watelib.inline_tag_stick.tooltip1"));
        tooltipComponents.add(Component.translatable("item.watelib.inline_tag_stick.tooltip2"));
    }
}
