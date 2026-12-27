package com.tyami.watelib.item;

import com.tyami.watelib.shader.ShaderStyle;
import com.tyami.watelib.shader.ShaderStyles;
import com.tyami.watelib.text.AnimatedText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Visual smoke-test stick for waveTextLib custom text shaders.
 * Purely additive showcase; no existing items or rendering behavior change.
 */
public final class ShaderStickItem extends Item implements IAnimatedTextItem {
    private static final String NAME_KEY = "item.watelib.shader_stick";

    /** One hover line per built-in {@code text_*} shader. */
    private static final List<ShaderStyle> TEXT_SHADERS = List.of(
            ShaderStyles.textLineglow(),
            ShaderStyles.textCosmic(),
            ShaderStyles.textAurora(),
            ShaderStyles.textRainbow(),
            ShaderStyles.textGlitch(),
            ShaderStyles.textNeon(),
            ShaderStyles.textShimmer(),
            ShaderStyles.textHologram(),
            ShaderStyles.textFire(),
            ShaderStyles.textScanline(),
            ShaderStyles.textCherenkov(),
            ShaderStyles.textPrismatic(),
            ShaderStyles.textDissolve()
    );

    public ShaderStickItem(Properties properties) { super(properties); }

    private static String keyFor(ShaderStyle style) {
        return NAME_KEY + ".shader." + style.shader();
    }

    @Override
    public AnimatedText createAnimatedName(ItemStack stack) {
        return AnimatedText.translatable(NAME_KEY)
                .withColor(0xFFFFFFFF)
                .wave(0.8f, 0.8f, 0.25f)
                .shader(ShaderStyles.textCosmic().withSpeed(1.1f).withIntensity(1.15f));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable(NAME_KEY + ".tooltip"));
        for (ShaderStyle style : TEXT_SHADERS) {
            tooltipComponents.add(Component.translatable(keyFor(style)));
        }
    }

    @Override
    public AnimatedText createAnimatedTooltip(ItemStack stack, int lineIndex) {
        // appendHoverText adds a summary at line 1; shader samples start at line 2.
        int styleIndex = lineIndex - 2;
        if (styleIndex < 0 || styleIndex >= TEXT_SHADERS.size()) return null;
        ShaderStyle style = TEXT_SHADERS.get(styleIndex);
        return AnimatedText.translatable(keyFor(style))
                .withColor(0xFFFFFFFF)
                .shader(style);
    }
}
