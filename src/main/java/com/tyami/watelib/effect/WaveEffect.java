package com.tyami.watelib.effect;

/** A travelling sine-wave vertical offset. Time and speed are expressed in radians. */
public record WaveEffect(float amplitude, float speed, float phaseOffset) implements PositionEffect {
    @Override
    public float yOffset(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * amplitude;
    }
}
