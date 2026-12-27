package com.tyami.watelib.effect;

/** Characters bounce upward with an eased arc. */
public record BounceEffect(float height, float speed, float phaseOffset) implements PositionEffect {
    @Override
    public float yOffset(int index, float time) {
        double raw = Math.abs(Math.sin(time * speed + index * phaseOffset));
        return -(float) Math.pow(raw, 0.7) * height;
    }
}
