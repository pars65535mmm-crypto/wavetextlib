package com.tyami.watelib.effect;

/** Deterministic per-character glitch colour/visibility effect. */
public record GlitchEffect(float speed, float chance, int glitchColor) implements ColorEffect {
    @Override public int color(int index, int length, float time, int baseColor) {
        long tick = (long) Math.floor(time * Math.max(0.01f, speed) * 20.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L;
        float value = ((hash >>> 40) & 0xFFFF) / 65535.0f;
        return value < Math.max(0.0f, Math.min(1.0f, chance)) ? glitchColor : baseColor;
    }
}
