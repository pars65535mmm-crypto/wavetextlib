package com.tyami.watelib.effect;

/** Elastic squash-and-stretch spring bounce combining vertical motion and Y-axis deformation. */
public record SpringBounceEffect(float height, float speed, float phaseOffset) implements PositionEffect, ScaleEffect {
    @Override
    public float yOffset(int index, float time) {
        double raw = Math.sin(time * speed + index * phaseOffset);
        return raw >= 0.0 ? -(float) raw * height : -(float) raw * (height * 0.15f);
    }

    @Override
    public float scale(int index, float time) {
        return 1.0f;
    }

    @Override
    public float scaleX(int index, float time) {
        double raw = Math.sin(time * speed + index * phaseOffset);
        return raw < 0.0 ? 1.0f + (float) (-raw) * 0.25f : 1.0f - (float) raw * 0.12f;
    }

    @Override
    public float scaleY(int index, float time) {
        double raw = Math.sin(time * speed + index * phaseOffset);
        return raw < 0.0 ? 1.0f - (float) (-raw) * 0.28f : 1.0f + (float) raw * 0.22f;
    }
}
