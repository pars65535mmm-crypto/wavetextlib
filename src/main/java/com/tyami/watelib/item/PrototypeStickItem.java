package com.tyami.watelib.item;

import com.tyami.watelib.text.AnimatedText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Test item "試作棒" for verifying waveTextLib features:
 * - Wavy text (wave effect)
 * - 3-color gradient (Red -> Black -> Blue)
 * - Tooltip ("試作だよ^^")
 * - Tooltip placement (no cursor overlap)
 * - Rapid ItemStack slot switching
 */
public class PrototypeStickItem extends Item implements IAnimatedTextItem {
    public PrototypeStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public AnimatedText createAnimatedName(ItemStack stack) {
        // Localized item name with wave effect and 3-color continuous dynamic gradient:
        // Red -> Black -> Blue.
        return AnimatedText.translatable("item.watelib.prototype_stick")
                .wave(2.5f, 0.15f, 0.5f)
                .gradient(0xFFFF0000, 0xFF000000, 0xFF0000FF)
                .gradientSpeed(0.08f)
                .gradientPhase(0.5f);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable("item.watelib.prototype_stick.tooltip"));
    }

    @Override
    public AnimatedText createAnimatedTooltip(ItemStack stack, int lineIndex) {
        if (lineIndex != 1) return null;
        return AnimatedText.translatable("item.watelib.prototype_stick.tooltip")
                .wave(1.0f, 0.12f, 0.35f)
                .gradient(0xFFFF5555, 0xFFFFFFFF, 0xFF5555FF)
                .gradientSpeed(0.08f)
                .gradientPhase(0.5f);
    }
}
