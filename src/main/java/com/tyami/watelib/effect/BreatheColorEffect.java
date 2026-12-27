package com.tyami.watelib.effect;

/**
 * Asymmetric living-breath cycle (inhale -> brief hold -> slow exhale) that pulses
 * color, glow intensity, and subtle expansion together rather than scrolling like a gradient.
 */
public record BreatheColorEffect(int colorA, int colorB, float speed, float phaseOffset)
        implements ColorEffect, GlowEffect, ScaleEffect {

    private float breathCurve(int index, float time) {
        double raw = ((time * Math.max(0.05f, speed) * 0.35 + index * phaseOffset * 0.15) % 1.0);
        if (raw < 0.0) raw += 1.0;
        // Inhale (0..0.38), Hold (0.38..0.50), Slow Exhale (0.50..1.0)
        if (raw < 0.38) {
            double t = raw / 0.38;
            return (float) (0.5 - 0.5 * Math.cos(t * Math.PI));
        } else if (raw < 0.50) {
            return 1.0f;
        } else {
            double t = (raw - 0.50) / 0.50;
            return (float) (0.5 + 0.5 * Math.cos(t * Math.PI));
        }
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        return GradientEffect.interpolate(colorA, colorB, breathCurve(index, time));
    }

    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        float b = breathCurve(index, time);
        int alpha = Math.round(b * 140.0f);
        return (colorB & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        return breathCurve(index, time) > 0.35f ? 2 : 1;
    }

    @Override
    public float scale(int index, float time) {
        return 0.94f + 0.14f * breathCurve(index, time);
    }
}
