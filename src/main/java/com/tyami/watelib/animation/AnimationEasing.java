package com.tyami.watelib.animation;
/** Interpolation curves for animation keyframes. */
public enum AnimationEasing {
    LINEAR { public float apply(float t) { return t; } },
    SMOOTH { public float apply(float t) { return t * t * (3.0f - 2.0f * t); } },
    EASE_IN { public float apply(float t) { return t * t; } },
    EASE_OUT { public float apply(float t) { return 1.0f - (1.0f - t) * (1.0f - t); } };
    public abstract float apply(float t);
}
