package com.tyami.watelib.effect;

/** Double-pulse cardiac heartbeat ("lub-dub ... lub-dub") with scale thump and crimson flash. */
public record HeartbeatEffect(float intensity, float bpmSpeed) implements ScaleEffect, ColorEffect {
    private float pulseStrength(float time) {
        double cycle = (time * Math.max(0.2f, bpmSpeed) * 0.85) % 1.0;
        if (cycle < 0.0) cycle += 1.0;
        // First beat around 0.10, second beat around 0.28
        double b1 = Math.exp(-Math.pow((cycle - 0.10) / 0.045, 2.0));
        double b2 = 0.72 * Math.exp(-Math.pow((cycle - 0.26) / 0.045, 2.0));
        return (float) Math.min(1.0, b1 + b2);
    }

    @Override
    public float scale(int index, float time) {
        return 1.0f + pulseStrength(time) * 0.28f * intensity;
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        float p = pulseStrength(time);
        return GradientEffect.interpolate(baseColor, 0xFFFF2244, Math.min(1.0f, p * 0.85f));
    }
}
