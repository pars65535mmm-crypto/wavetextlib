package com.tyami.watelib.effect;

import java.util.List;

/**
 * Northern-lights curtain effect: dark-sky base modulated by sweeping luminous ribbons
 * of emerald, cyan, and violet with synchronized soft glow.
 */
public record AuroraEffect(float speed, float phaseOffset) implements ColorEffect, GlowEffect {
    private static final List<Integer> CURTAIN_PALETTE = List.of(
            0xFF1A2266, 0xFF00CC88, 0xFF22FFEE, 0xFF8844FF, 0xFF1A2266
    );

    @Override
    public int color(int index, int length, float time, int baseColor) {
        // Two overlapping curtain waves create distinct luminous bands rather than a flat gradient
        double waveA = Math.sin(time * speed * 0.7 + index * phaseOffset);
        double waveB = Math.sin(time * speed * 0.35 - index * phaseOffset * 0.5 + 1.2);
        float ribbon = (float) ((waveA * 0.65 + waveB * 0.35 + 1.0) * 0.5);
        int c = MultiGradientEffect.interpolate(CURTAIN_PALETTE, ribbon);

        // Modulate brightness so the aurora shimmers like light curtains in a dark sky
        float shimmer = 0.65f + 0.35f * (float) Math.pow(Math.max(0.0, (waveA + 1.0) * 0.5), 1.5);
        int r = Math.min(255, Math.round(((c >>> 16) & 0xFF) * shimmer));
        int g = Math.min(255, Math.round(((c >>> 8) & 0xFF) * shimmer));
        int b = Math.min(255, Math.round((c & 0xFF) * shimmer));
        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) alpha = 0xFF;
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        int c = color(index, length, time, 0xFF000000);
        return (c & 0x00FFFFFF) | 0x60000000;
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        double wave = (Math.sin(time * speed * 0.7 + index * phaseOffset) + 1.0) * 0.5;
        return wave > 0.55 ? 2 : 1;
    }
}
