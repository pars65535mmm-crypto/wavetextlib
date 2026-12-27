package com.tyami.watelib.effect;

/** Small deterministic horizontal/vertical jumps used by glitch text. */
public record GlitchPositionEffect(float speed, float amplitude) implements PositionEffect {
    @Override public float yOffset(int index, float time) { return offset(index, time, 17L); }
    @Override public float xOffset(int index, float time) { return offset(index, time, 31L); }

    private float offset(int index, float time, long salt) {
        long tick = (long) Math.floor(time * Math.max(0.01f, speed) * 20.0f);
        long hash = tick * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L + salt;
        return (((hash >>> 40) & 0xFF) / 127.5f - 1.0f) * amplitude;
    }
}
