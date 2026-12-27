package com.tyami.watelib.effect;

/** Entrance slam: characters start oversized, crash into place, and settle with an impact micro-shake. */
public record ImpactSlamEffect(float startScale, float durationTicks, float staggerTicks)
        implements ScaleEffect, PositionEffect {

    private float progress(int index, float elapsed) {
        float p = (elapsed * 20.0f - index * staggerTicks) / Math.max(1.0f, durationTicks);
        return Math.max(0.0f, Math.min(1.0f, p));
    }

    @Override
    public float scale(int index, float time) {
        float p = progress(index, time);
        if (p <= 0.0f) return startScale;
        if (p >= 1.0f) return 1.0f;
        // Fast cubic slam down
        float eased = p * p * p;
        return startScale + (1.0f - startScale) * eased;
    }

    @Override
    public float yOffset(int index, float time) {
        float p = progress(index, time);
        if (p < 0.85f || p >= 1.0f) return 0.0f;
        float shakeWindow = (p - 0.85f) / 0.15f;
        return (float) Math.sin(shakeWindow * Math.PI * 4.0) * (1.0f - shakeWindow) * 2.5f;
    }
}
