package com.tyami.watelib.effect;

/** Per-character dynamic outline color and radius effect. */
@FunctionalInterface
public interface OutlineEffect {
    int outlineColor(int index, int length, float time, int baseOutlineColor);

    default int outlineRadius(int index, float time, int baseRadius) {
        return Math.max(1, baseRadius);
    }
}
