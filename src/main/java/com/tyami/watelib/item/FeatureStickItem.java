package com.tyami.watelib.item;

import com.tyami.watelib.client.AnimatedItemRenderer;
import com.tyami.watelib.effect.Waveform;
import com.tyami.watelib.text.AnimatedText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Ten deliberately small showcase items used as a visual API smoke test. */
public final class FeatureStickItem extends Item implements IAnimatedTextItem, IAnimatedItemVisual {
    public enum Demo {
        SHAKE, WOBBLE, RIPPLE, OUTLINE, SPARKLE, DROP, RAINBOW, CIRCLE, SCRAMBLE, COMBO,
        BOUNCE, ORBIT, PENDULUM, PULSE, TREMBLE, FLOAT, PULSE_GLOW, SHIMMER, NEON, FIRE, AURORA, BREATHE,
        SPRING, HELIX, HEARTBEAT, SLAM, TWIST, ELECTRIC, PRISM_OUTLINE, CYBER, METALLIC, GHOST
    }
    private final Demo demo;
    public FeatureStickItem(Properties properties, Demo demo) { super(properties); this.demo = demo; }

    private String translationKey() {
        return "item.watelib." + demo.name().toLowerCase(java.util.Locale.ROOT) + "_stick";
    }

    @Override public AnimatedText createAnimatedName(ItemStack stack) {
        // Use the registered item name as the translation key so the animated HUD/tooltip
        // follows the client's ja_jp/en_us language just like the vanilla item name.
        AnimatedText t = AnimatedText.translatable(translationKey());
        return switch (demo) {
            case SHAKE -> t.wave(Waveform.SQUARE, 1.5f, 3.0f, 1.2f);
            case WOBBLE -> t.waveXY(1.5f, 2.0f, .8f, .5f);
            case RIPPLE -> t.wave(Waveform.SAW, 2.0f, 1.3f, .6f);
            case OUTLINE -> t.outline(0xFF00FFFF, 1).glow(0x8000FFFF, 2);
            case SPARKLE -> t.withColor(0xFF88AAFF).sparkle(0xFFFFFFFF, 4f, .8f);
            case DROP -> t.dropIn(12, 8, 2);
            case RAINBOW -> t.rainbowCycle(2.2f, .35f);
            case CIRCLE -> t.circle(12, -1.57f).rainbowCycle(1.4f, .25f);
            case SCRAMBLE -> t.scrambleResolve(28).colorNoise(18, 2f, .7f);
            case COMBO -> t.wave(Waveform.SMOOTHSTEP, 2, .8f, .5f).rainbowCycle(1.3f, .3f).outline(0xFFFFAA00, 1).sparkle(0xFFFFFFFF, 3, .5f);
            case BOUNCE -> t.bounce(3.5f, 3.5f, 0.5f).withColor(0xFFFFDD66);
            case ORBIT -> t.orbit(2.0f, 2.0f, 3.5f, 0.5f).withColor(0xFF88EEFF);
            case PENDULUM -> t.pendulum(18.0f, 3.5f, 0.5f).withColor(0xFFFFAAEE);
            case PULSE -> t.pulse(0.75f, 1.3f, 3.5f, 0.5f).withColor(0xFF99FF99);
            case TREMBLE -> t.tremble(1.1f, 1.5f).withColor(0xFFFF6666);
            case FLOAT -> t.floatDrift(1.5f, 2.2f, 2.2f, 0.6f).withColor(0xFFCCBBFF);
            case PULSE_GLOW -> t.withColor(0xFFFFFFFF).pulseGlow(0xCC00FFFF, 3, 3.0f, 0.4f);
            case SHIMMER -> t.withColor(0xFF6699CC).shimmer(0xFFFFFFFF, 0.9f, 0.25f, 0.8f);
            case NEON -> t.neon(0xFF00FFAA, 2.5f, 0.12f);
            case FIRE -> t.fire(3.5f, 0.5f).glow(0x80FF4400, 1);
            case AURORA -> t.aurora(2.2f, 0.4f).glow(0x7000FFAA, 1);
            case BREATHE -> t.breathe(0xFF4488FF, 0xFFFFFFFF, 2.5f, 0.35f);
            case SPRING -> t.spring(3.5f, 3.5f, 0.5f).withColor(0xFFAAFF66);
            case HELIX -> t.helix(3.2f, 3.0f, 0.55f).withColor(0xFF66EEFF);
            case HEARTBEAT -> t.heartbeat(1.1f, 1.2f).withColor(0xFFFF99AA);
            case SLAM -> t.impactSlam(2.8f, 7.0f, 2.0f).withColor(0xFFFFCC44);
            case TWIST -> t.twistFlip(3.0f, 0.4f).withColor(0xFFEEAAFF);
            case ELECTRIC -> t.electric(1.5f, 0.14f);
            case PRISM_OUTLINE -> t.withColor(0xFFFFFFFF).prismaticOutline(2.0f, 0.1f, 1);
            case CYBER -> t.cyberScan(0xFF0099CC, 0xFFAAFFFF, 1.2f);
            case METALLIC -> t.metallic(0xFF886611, 0xFFFFCC33, 0xFFFFFFFF, 1.0f);
            case GHOST -> t.ghost(2.2f, 1.6f, 2.5f, 0.5f);
        };
    }

    /** Adds a localized description while keeping vanilla tooltip composition intact. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable(translationKey() + ".tooltip"));
    }

    /** Uses the same localized tooltip line, but renders it through the animation pipeline. */
    @Override
    public AnimatedText createAnimatedTooltip(ItemStack stack, int lineIndex) {
        if (lineIndex != 1) return null; // 0 is the title; vanilla handles any other lines.
        AnimatedText tooltip = AnimatedText.translatable(translationKey() + ".tooltip")
                .gradient(0xFF66CCFF, 0xFFFFFFFF)
                .gradientSpeed(0.08f)
                .gradientPhase(0.35f);
        return switch (demo) {
            case SHAKE -> tooltip.wave(Waveform.SQUARE, 0.7f, 1.5f, 0.4f);
            case WOBBLE -> tooltip.waveXY(0.5f, 0.7f, 0.8f, 0.2f);
            case RIPPLE -> tooltip.wave(Waveform.SAW, 0.6f, 1.0f, 0.3f);
            case OUTLINE -> tooltip.outline(0xFF00CCFF, 1);
            case SPARKLE -> tooltip.sparkle(0xFFFFFFFF, 3.0f, 0.6f);
            case DROP -> tooltip.dropIn(5.0f, 8.0f, 1.0f);
            case RAINBOW -> tooltip.rainbowCycle(1.5f, 0.2f);
            case CIRCLE -> tooltip.wave(0.5f, 0.8f, 0.2f);
            case SCRAMBLE -> tooltip.scrambleResolve(16).colorNoise(10.0f, 1.5f, 0.4f);
            case COMBO -> tooltip.wave(0.6f, 0.8f, 0.3f).rainbowCycle(1.0f, 0.2f)
                    .outline(0xFF66CCFF, 1);
            case BOUNCE -> tooltip.bounce(1.5f, 2.5f, 0.3f);
            case ORBIT -> tooltip.orbit(1.0f, 1.0f, 2.5f, 0.3f);
            case PENDULUM -> tooltip.pendulum(10.0f, 2.5f, 0.3f);
            case PULSE -> tooltip.pulse(0.85f, 1.15f, 2.5f, 0.3f);
            case TREMBLE -> tooltip.tremble(0.6f, 1.5f);
            case FLOAT -> tooltip.floatDrift(0.8f, 1.0f, 1.8f, 0.4f);
            case PULSE_GLOW -> tooltip.pulseGlow(0xAA00FFFF, 2, 2.5f, 0.3f);
            case SHIMMER -> tooltip.shimmer(0xFFFFFFFF, 0.9f, 0.25f, 0.8f);
            case NEON -> tooltip.neon(0xFF00FFAA, 2.0f, 0.1f);
            case FIRE -> tooltip.fire(3.0f, 0.4f);
            case AURORA -> tooltip.aurora(2.0f, 0.35f);
            case BREATHE -> tooltip.breathe(0xFF4488FF, 0xFFFFFFFF, 2.0f, 0.3f);
            case SPRING -> tooltip.spring(2.0f, 3.0f, 0.35f);
            case HELIX -> tooltip.helix(1.8f, 2.5f, 0.4f);
            case HEARTBEAT -> tooltip.heartbeat(0.8f, 1.2f);
            case SLAM -> tooltip.impactSlam(2.0f, 6.0f, 1.5f);
            case TWIST -> tooltip.twistFlip(2.5f, 0.35f);
            case ELECTRIC -> tooltip.electric(1.4f, 0.12f);
            case PRISM_OUTLINE -> tooltip.prismaticOutline(1.8f, 0.08f, 1);
            case CYBER -> tooltip.cyberScan(0xFF0099CC, 0xFFAAFFFF, 1.1f);
            case METALLIC -> tooltip.metallic(0xFF886611, 0xFFFFCC33, 0xFFFFFFFF, 1.0f);
            case GHOST -> tooltip.ghost(1.2f, 1.0f, 2.2f, 0.4f);
        };
    }
    @Override public AnimatedItemRenderer.Visual createVisual(ItemStack stack) {
        return switch (demo) {
            case SHAKE -> new AnimatedItemRenderer.Visual(0, .012f, 0, 0, 0, 15);
            case WOBBLE -> new AnimatedItemRenderer.Visual(8, 0, 0, 0, 0, 2);
            case RIPPLE -> new AnimatedItemRenderer.Visual(0, 0, .012f, 0, 0, 4);
            case OUTLINE -> new AnimatedItemRenderer.Visual(0, 0, 0, 0xFF00FFFF, 1, 1);
            case COMBO -> new AnimatedItemRenderer.Visual(5, .006f, .008f, 0xFFFFAA00, 1, 3);
            default -> AnimatedItemRenderer.Visual.NONE;
        };
    }
}
