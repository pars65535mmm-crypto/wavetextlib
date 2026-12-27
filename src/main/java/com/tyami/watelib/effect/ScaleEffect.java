package com.tyami.watelib.effect;

/** Per-character dynamic scale multiplier effect (supports uniform or per-axis scaling). */
@FunctionalInterface
public interface ScaleEffect {
    float scale(int index, float time);

    default float scaleX(int index, float time) {
        return scale(index, time);
    }

    default float scaleY(int index, float time) {
        return scale(index, time);
    }
}
