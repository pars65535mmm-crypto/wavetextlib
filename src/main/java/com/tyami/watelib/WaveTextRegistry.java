package com.tyami.watelib;

import com.tyami.watelib.item.IAnimatedTextItem;
import com.tyami.watelib.text.AnimatedText;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.BiFunction;

/**
 * Registry to associate custom AnimatedText with items without modifying their class.
 */
public final class WaveTextRegistry {
    private static final Map<Item, Function<ItemStack, AnimatedText>> ITEM_NAME_PROVIDERS = new ConcurrentHashMap<>();
    private static final Map<Item, BiFunction<ItemStack, Integer, AnimatedText>> ITEM_TOOLTIP_PROVIDERS = new ConcurrentHashMap<>();

    private WaveTextRegistry() {}

    public static void registerItemName(Item item, Function<ItemStack, AnimatedText> provider) {
        ITEM_NAME_PROVIDERS.put(item, provider);
    }

    public static AnimatedText getAnimatedName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.getItem() instanceof IAnimatedTextItem animatedItem) {
            return animatedItem.createAnimatedName(stack);
        }
        Function<ItemStack, AnimatedText> provider = ITEM_NAME_PROVIDERS.get(stack.getItem());
        if (provider != null) {
            return provider.apply(stack);
        }
        return null;
    }

    public static boolean hasAnimatedName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.getItem() instanceof IAnimatedTextItem) return true;
        return ITEM_NAME_PROVIDERS.containsKey(stack.getItem());
    }

    /** Registers animated tooltip lines. lineIndex 0 is the title, 1 is the first line below it. */
    public static void registerItemTooltip(Item item, BiFunction<ItemStack, Integer, AnimatedText> provider) {
        ITEM_TOOLTIP_PROVIDERS.put(item, provider);
    }

    public static AnimatedText getAnimatedTooltip(ItemStack stack, int lineIndex) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.getItem() instanceof IAnimatedTextItem animatedItem) {
            AnimatedText result = animatedItem.createAnimatedTooltip(stack, lineIndex);
            if (result != null) return result;
        }
        BiFunction<ItemStack, Integer, AnimatedText> provider = ITEM_TOOLTIP_PROVIDERS.get(stack.getItem());
        return provider == null ? null : provider.apply(stack, lineIndex);
    }
}
