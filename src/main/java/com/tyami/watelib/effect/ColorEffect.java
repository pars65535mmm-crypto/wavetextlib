package com.tyami.watelib.effect;

@FunctionalInterface
public interface ColorEffect {
    int color(int index, int length, float time, int baseColor);
}
