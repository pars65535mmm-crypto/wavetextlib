package com.tyami.watelib.effect;

/** Horizontal Y-axis flip simulation by cosine-modulating glyph X scale. */
public record TwistFlipEffect(float speed, float phaseOffset) implements ScaleEffect {
    @Override
    public float scale(int index, float time) {
        return 1.0f;
    }

    @Override
    public float scaleX(int index, float time) {
        // Keep a tiny positive floor so glyphs remain cleanly visible at edge-on angles
        float c = (float) Math.abs(Math.cos(time * speed + index * phaseOffset));
        return Math.max(0.12f, c);
    }

    @Override
    public float scaleY(int index, float time) {
        return 1.0f;
    }
}
