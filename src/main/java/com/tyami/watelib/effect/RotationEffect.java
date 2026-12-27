package com.tyami.watelib.effect;

/** Per-character dynamic rotation effect in degrees. */
@FunctionalInterface
public interface RotationEffect {
    float rotationDegrees(int index, float time);
}
