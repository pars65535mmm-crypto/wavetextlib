package com.tyami.watelib.effect;

/** Keeps glyph faces crisp while cycling a rainbow outline and soft prismatic halo. */
public record PrismaticOutlineEffect(float speed, float phaseOffset, int radius) implements OutlineEffect, GlowEffect {
    private static final RainbowCycleEffect RAINBOW = new RainbowCycleEffect(1.0f, 0.0f, 1.0f, 0.55f);

    private int cycleColor(int index, int length, float time) {
        return RAINBOW.color(index, length, time * speed + index * phaseOffset, 0xFFFFFFFF);
    }

    @Override
    public int outlineColor(int index, int length, float time, int baseOutlineColor) {
        return cycleColor(index, length, time);
    }

    @Override
    public int outlineRadius(int index, float time, int baseRadius) {
        return Math.max(1, radius);
    }

    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        return (cycleColor(index, length, time) & 0x00FFFFFF) | 0x66000000;
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        return Math.max(1, radius) + 1;
    }
}
