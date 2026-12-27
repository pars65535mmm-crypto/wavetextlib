package com.tyami.watelib.item;

import com.tyami.watelib.text.AnimatedText;
import net.minecraft.world.item.ItemStack;

/**
 * Interface implemented by items that provide animated text for their display name or tooltip.
 */
public interface IAnimatedTextItem {
    /**
     * Returns the AnimatedText to be used for this item's display name, or null if none.
     */
    AnimatedText createAnimatedName(ItemStack stack);

    /**
     * Returns the AnimatedText to be used for a specific tooltip line (1-indexed for lines below title), or null if none.
     */
    default AnimatedText createAnimatedTooltip(ItemStack stack, int lineIndex) {
        return null;
    }
}
