package com.tyami.watelib.effect;

/** A left-to-right linear gradient. */
public record GradientEffect(int colorA, int colorB) implements ColorEffect {
    @Override
    public int color(int index, int length, float time, int baseColor) {
        float t = length <= 1 ? 0.0f : (float) index / (length - 1);
        return interpolate(colorA, colorB, t);
    }

    public static int interpolate(int colorA, int colorB, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int a = (colorA >>> 24) & 0xFF;
        int r = (colorA >>> 16) & 0xFF;
        int g = (colorA >>> 8) & 0xFF;
        int b = colorA & 0xFF;
        int a2 = (colorB >>> 24) & 0xFF;
        int r2 = (colorB >>> 16) & 0xFF;
        int g2 = (colorB >>> 8) & 0xFF;
        int b2 = colorB & 0xFF;
        return ((lerp(a, a2, t) & 0xFF) << 24) | ((lerp(r, r2, t) & 0xFF) << 16)
                | ((lerp(g, g2, t) & 0xFF) << 8) | (lerp(b, b2, t) & 0xFF);
    }

    private static int lerp(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }
}
