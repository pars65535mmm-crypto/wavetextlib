package com.tyami.watelib.effect;

/** Organic multi-frequency floating drift along both axes. */
public record FloatEffect(float amplitudeX, float amplitudeY, float speed, float phaseOffset) implements PositionEffect {
    @Override
    public float xOffset(int index, float time) {
        double p = time * speed;
        return (float) (Math.sin(p * 0.73 + index * phaseOffset) * 0.6
                + Math.cos(p * 0.41 + index * phaseOffset * 1.3) * 0.4) * amplitudeX;
    }

    @Override
    public float yOffset(int index, float time) {
        double p = time * speed;
        return (float) (Math.cos(p + index * phaseOffset) * 0.65
                + Math.sin(p * 0.618 + index * phaseOffset * 0.7) * 0.35) * amplitudeY;
    }
}
