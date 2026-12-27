package com.tyami.watelib.effect;

/** High-voltage electric spark: cyan-blue base with sudden lightning-white arcs, discharge glow, and micro-jolts. */
public record ElectricSparkEffect(float speed, float arcChance) implements ColorEffect, PositionEffect, GlowEffect {
    private boolean isArcing(int index, float time) {
        long tick = (long) Math.floor(time * Math.max(1.0f, speed) * 18.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L;
        float roll = ((hash >>> 40) & 0xFFFF) / 65535.0f;
        return roll < Math.max(0.0f, Math.min(1.0f, arcChance));
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) alpha = 0xFF;
        int rgb = isArcing(index, time) ? 0xFFFFFF : 0x44CCFF;
        return (alpha << 24) | rgb;
    }

    @Override
    public float xOffset(int index, float time) {
        return isArcing(index, time) ? ((index % 2 == 0) ? 1.0f : -1.0f) : 0.0f;
    }

    @Override
    public float yOffset(int index, float time) {
        return isArcing(index, time) ? ((index % 3 == 0) ? -1.0f : 1.0f) : 0.0f;
    }

    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        return isArcing(index, time) ? 0xE0AAFFFF : 0x602288FF;
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        return isArcing(index, time) ? 2 : 1;
    }
}
