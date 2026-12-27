package com.tyami.watelib.effect;

/** Characters revolve along an elliptical orbit. */
public record OrbitEffect(float radiusX, float radiusY, float speed, float phaseOffset) implements PositionEffect {
    @Override
    public float xOffset(int index, float time) {
        return (float) Math.cos(time * speed + index * phaseOffset) * radiusX;
    }

    @Override
    public float yOffset(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * radiusY;
    }
}
