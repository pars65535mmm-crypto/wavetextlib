package com.tyami.watelib.effect;

/** Characters pulse smoothly between minScale and maxScale. */
public record PulseScaleEffect(float minScale, float maxScale, float speed, float phaseOffset) implements ScaleEffect {
    @Override
    public float scale(int index, float time) {
        float t = (float) ((Math.sin(time * speed + index * phaseOffset) + 1.0) * 0.5);
        return minScale + (maxScale - minScale) * t;
    }
}
