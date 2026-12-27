package com.tyami.watelib.effect;

/** Per-character dynamic glow color and radius effect. */
@FunctionalInterface
public interface GlowEffect {
    int glowColor(int index, int length, float time, int baseGlowColor);

    default int glowRadius(int index, float time, int baseRadius) {
        return baseRadius;
    }
}
