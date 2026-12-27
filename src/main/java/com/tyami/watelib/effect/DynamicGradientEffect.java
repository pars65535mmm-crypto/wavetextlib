package com.tyami.watelib.effect;

/** A gradient whose interpolation position oscillates per character over time. */
public record DynamicGradientEffect(int colorA, int colorB, float speed, float phaseOffset) implements ColorEffect {
    @Override
    public int color(int index, int length, float time, int baseColor) {
        float t = (float) ((Math.sin(time * speed + index * phaseOffset) + 1.0) * 0.5);
        return GradientEffect.interpolate(colorA, colorB, t);
    }
}
