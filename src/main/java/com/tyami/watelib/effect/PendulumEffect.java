package com.tyami.watelib.effect;

/** Characters tilt back and forth like a pendulum. */
public record PendulumEffect(float maxAngleDegrees, float speed, float phaseOffset) implements RotationEffect {
    @Override
    public float rotationDegrees(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * maxAngleDegrees;
    }
}
