package com.tyami.watelib.effect;

/** Spectral floating motion with trailing translucent afterimages. */
public record GhostAfterimageEffect(float amplitudeX, float amplitudeY, float speed, float phaseOffset,
                                    int trailCount, float trailDelaySeconds)
        implements PositionEffect, ColorEffect {
    @Override
    public float xOffset(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * amplitudeX;
    }

    @Override
    public float yOffset(int index, float time) {
        return (float) Math.cos(time * speed * 0.8 + index * phaseOffset) * amplitudeY;
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) alpha = 0xFF;
        int ghostAlpha = Math.max(60, Math.round(alpha * 0.85f));
        return (ghostAlpha << 24) | 0xBBEEFF;
    }
}
