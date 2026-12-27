package com.tyami.watelib.effect;

/** Smooth, deterministic per-character colour drift (never frame-random). */
public record SmoothColorNoiseEffect(float amount, float speed, float phaseOffset) implements ColorEffect {
    @Override public int color(int index, int length, float time, int baseColor) {
        float n = (float) Math.sin(time * speed + index * phaseOffset);
        int r = vary(baseColor >>> 16, n, amount), g = vary(baseColor >>> 8, n * .83f, amount), b = vary(baseColor, n * .67f, amount);
        return (baseColor & 0xFF000000) | r << 16 | g << 8 | b;
    }
    private static int vary(int c, float n, float amount) { return Math.max(0, Math.min(255, Math.round((c & 255) + n * amount))); }
}
