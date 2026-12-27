package com.tyami.watelib.effect;

/** Periodic sweeping highlight band that glides across the text. */
public record ShimmerEffect(int highlightColor, float speed, float width, float intervalSeconds) implements ColorEffect {
    @Override
    public int color(int index, int length, float time, int baseColor) {
        float cycleLength = 1.0f + Math.max(0.0f, intervalSeconds);
        float raw = (time * Math.max(0.01f, speed)) % cycleLength;
        if (raw < 0.0f) raw += cycleLength;
        float w = Math.max(0.05f, width);
        float sweepPos = raw - w * 0.5f;
        float p = length <= 1 ? 0.5f : (float) index / (length - 1);
        float dist = Math.abs(p - sweepPos);
        if (dist >= w) return baseColor;

        float intensity = (float) Math.cos((dist / w) * (Math.PI * 0.5));
        int hlAlpha = (highlightColor >>> 24) & 0xFF;
        if (hlAlpha == 0) hlAlpha = 255;
        float mix = intensity * (hlAlpha / 255.0f);

        int r = Math.min(255, Math.round(((baseColor >>> 16) & 0xFF) * (1.0f - mix) + ((highlightColor >>> 16) & 0xFF) * mix));
        int g = Math.min(255, Math.round(((baseColor >>> 8) & 0xFF) * (1.0f - mix) + ((highlightColor >>> 8) & 0xFF) * mix));
        int b = Math.min(255, Math.round((baseColor & 0xFF) * (1.0f - mix) + (highlightColor & 0xFF) * mix));
        return (baseColor & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
