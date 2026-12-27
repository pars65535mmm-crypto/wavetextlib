package com.tyami.watelib.effect;

@FunctionalInterface
public interface PositionEffect {
    float yOffset(int index, float time);

    /** Horizontal offset. The default keeps every pre-1.0.2 implementation compatible. */
    default float xOffset(int index, float time) { return 0.0f; }
}
