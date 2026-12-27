package com.tyami.watelib.item;

import com.tyami.watelib.client.AnimatedItemRenderer;
import net.minecraft.world.item.ItemStack;

/** Optional item-side visual contract. It is additive and does not affect vanilla items. */
public interface IAnimatedItemVisual {
    default AnimatedItemRenderer.Visual createVisual(ItemStack stack) { return AnimatedItemRenderer.Visual.NONE; }
}
