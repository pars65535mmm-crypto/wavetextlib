package com.tyami.watelib.effect;

/** Characters fall into place once, then remain stable. */
public record DropInEffect(float distance, float durationTicks, float staggerTicks) implements PositionEffect {
    @Override public float yOffset(int index, float time) {
        float progress = (time * 20.0f - index * staggerTicks) / Math.max(1.0f, durationTicks);
        progress = Math.max(0.0f, Math.min(1.0f, progress));
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        return (1.0f - eased) * -distance;
    }
}
