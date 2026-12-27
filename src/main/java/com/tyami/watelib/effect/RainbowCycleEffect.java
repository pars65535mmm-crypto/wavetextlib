package com.tyami.watelib.effect;

/** Continuously cycles hue; unlike dynamicGradient it does not interpolate a fixed palette. */
public record RainbowCycleEffect(float speed, float phaseOffset, float saturation, float lightness) implements ColorEffect {
    @Override public int color(int index, int length, float time, int baseColor) {
        float hue = (time * speed / (float) (Math.PI * 2.0) + index * phaseOffset) % 1.0f;
        if (hue < 0) hue += 1.0f;
        return hsl(hue, saturation, lightness, (baseColor >>> 24) & 0xFF);
    }
    private static int hsl(float h, float s, float l, int alpha) {
        float q = l < 0.5f ? l * (1 + s) : l + s - l * s, p = 2 * l - q;
        float[] t = {h + 1f / 3f, h, h - 1f / 3f};
        return alpha << 24 | channel(p, q, t[0]) << 16 | channel(p, q, t[1]) << 8 | channel(p, q, t[2]);
    }
    private static int channel(float p, float q, float t) {
        if (t < 0) t += 1; if (t > 1) t -= 1;
        float c = t < 1f/6f ? p + (q-p)*6*t : t < 1f/2f ? q : t < 2f/3f ? p + (q-p)*(2f/3f-t)*6 : p;
        return Math.round(c * 255);
    }
}
