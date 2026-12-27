package com.tyami.watelib.effect;

/** High-frequency deterministic micro-jitter for anxious or intense text. */
public record TrembleEffect(float amplitude, float speed) implements PositionEffect {
    @Override
    public float xOffset(int index, float time) {
        return sample(index, time, 0x9E3779B97F4A7C15L) * amplitude;
    }

    @Override
    public float yOffset(int index, float time) {
        return sample(index, time, 0xBF58476D1CE4E5B9L) * amplitude;
    }

    private float sample(int index, float time, long salt) {
        long tick = (long) Math.floor(time * Math.max(1.0f, speed) * 20.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + index * 0x94D049BB133111EBL ^ salt;
        hash = (hash ^ (hash >>> 30)) * 0xBF58476D1CE4E5B9L;
        hash = (hash ^ (hash >>> 27)) * 0x94D049BB133111EBL;
        float normalized = ((hash >>> 40) & 0xFFFF) / 65535.0f;
        return normalized * 2.0f - 1.0f;
    }
}
