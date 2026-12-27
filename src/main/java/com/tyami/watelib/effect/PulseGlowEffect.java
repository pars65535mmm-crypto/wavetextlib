package com.tyami.watelib.effect;

/** Breathing glow whose alpha and radius pulse smoothly over time. */
public record PulseGlowEffect(int glowColor, int maxRadius, float speed, float phaseOffset) implements GlowEffect {
    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        float t = (float) ((Math.sin(time * speed + index * phaseOffset) + 1.0) * 0.5);
        int baseAlpha = (glowColor >>> 24) & 0xFF;
        if (baseAlpha == 0) baseAlpha = 0xB0;
        int alpha = Math.max(0, Math.min(255, Math.round(baseAlpha * (0.25f + 0.75f * t))));
        return (glowColor & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        float t = (float) ((Math.sin(time * speed + index * phaseOffset) + 1.0) * 0.5);
        int r = Math.max(1, maxRadius);
        return Math.max(1, Math.round(1 + (r - 1) * t));
    }
}
