package com.tyami.watelib.effect;

/** Neon sign color with occasional deterministic voltage-drop flickers. */
public record NeonFlickerEffect(int neonColor, float speed, float flickerChance) implements ColorEffect {
    @Override
    public int color(int index, int length, float time, int baseColor) {
        long tick = (long) Math.floor(time * Math.max(0.1f, speed) * 20.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + (index / 2L) * 0xBF58476D1CE4E5B9L;
        float roll = ((hash >>> 40) & 0xFFFF) / 65535.0f;
        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) alpha = 0xFF;
        if (roll < Math.max(0.0f, Math.min(1.0f, flickerChance))) {
            int r = Math.round(((neonColor >>> 16) & 0xFF) * 0.35f);
            int g = Math.round(((neonColor >>> 8) & 0xFF) * 0.35f);
            int b = Math.round((neonColor & 0xFF) * 0.35f);
            return (alpha << 24) | (r << 16) | (g << 8) | b;
        }
        return (alpha << 24) | (neonColor & 0x00FFFFFF);
    }
}
