package com.tyami.watelib.effect;

/** A selectable periodic wave. Values are normalized to approximately -1..1. */
public record ShapeWaveEffect(float amplitude, float speed, float phaseOffset, Waveform waveform) implements PositionEffect {
    @Override public float yOffset(int index, float time) {
        double phase = (time * speed + index * phaseOffset) / (Math.PI * 2.0);
        double cycle = phase - Math.floor(phase);
        double value = switch (waveform == null ? Waveform.SINE : waveform) {
            case SINE -> Math.sin(phase * Math.PI * 2.0);
            case TRIANGLE -> 1.0 - 4.0 * Math.abs(Math.round(cycle) - cycle);
            case SQUARE -> cycle < 0.5 ? 1.0 : -1.0;
            case SAW -> cycle * 2.0 - 1.0;
            case SMOOTHSTEP -> { double s = cycle * cycle * (3.0 - 2.0 * cycle); yield s * 2.0 - 1.0; }
        };
        return (float) value * amplitude;
    }
}
