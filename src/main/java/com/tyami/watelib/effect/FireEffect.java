package com.tyami.watelib.effect;

import java.util.List;

/**
 * Flame effect combining flickering crimson-to-white-hot colors, occasional ember sparks,
 * and subtle rising heat-shimmer motion.
 */
public record FireEffect(float speed, float phaseOffset) implements ColorEffect, PositionEffect {
    private static final List<Integer> PALETTE = List.of(
            0xFF770800, 0xFFCC2200, 0xFFFF5500, 0xFFFFAA00, 0xFFFFFF77
    );

    @Override
    public int color(int index, int length, float time, int baseColor) {
        double p = time * speed + index * phaseOffset;
        float heat = (float) ((Math.sin(p) * 0.55 + Math.cos(p * 1.9 + index * 0.7) * 0.45 + 1.0) * 0.5);

        // Occasional deterministic white-hot ember spark
        long tick = (long) Math.floor(time * Math.max(0.5f, speed) * 6.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L;
        float sparkRoll = ((hash >>> 40) & 0xFFFF) / 65535.0f;
        if (sparkRoll < 0.06f) {
            heat = Math.min(1.0f, heat + 0.55f);
        }

        int c = MultiGradientEffect.interpolate(PALETTE, Math.max(0.0f, Math.min(1.0f, heat)));
        int alpha = (baseColor >>> 24) & 0xFF;
        return alpha == 0 ? c : (alpha << 24) | (c & 0x00FFFFFF);
    }

    @Override
    public float yOffset(int index, float time) {
        // Rising heat-shimmer flicker (biases slightly upward)
        double p = time * speed * 1.4 + index * phaseOffset * 1.7;
        return (float) (Math.sin(p) * 0.55 + Math.sin(p * 2.3 + index) * 0.35 - 0.35);
    }

    @Override
    public float xOffset(int index, float time) {
        double p = time * speed * 1.1 + index * phaseOffset * 1.3;
        return (float) Math.cos(p * 1.6) * 0.35f;
    }
}
