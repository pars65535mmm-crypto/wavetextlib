package com.tyami.watelib.effect;

/** A travelling sine wave on the horizontal axis. */
public record HorizontalWaveEffect(float amplitude, float speed, float phaseOffset) implements PositionEffect {
    @Override public float yOffset(int index, float time) { return 0.0f; }
    @Override public float xOffset(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * amplitude;
    }
}
