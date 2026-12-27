package com.tyami.watelib.effect;

/** Specular metallic sheen: rich dark metal tones punctuated by a sharp mirror-like glint. */
public record MetallicShimmerEffect(int darkTone, int midTone, int glintColor, float speed) implements ColorEffect {
    @Override
    public int color(int index, int length, float time, int baseColor) {
        float cycle = (time * Math.max(0.1f, speed)) % 1.8f;
        if (cycle < 0.0f) cycle += 1.8f;
        float p = length <= 1 ? 0.5f : (float) index / (length - 1);
        float dist = Math.abs(p - cycle);

        // Ambient metallic gradient across characters
        float ambient = 0.5f + 0.5f * (float) Math.sin(p * Math.PI * 2.0 + time * 0.6);
        int body = GradientEffect.interpolate(darkTone, midTone, ambient);

        if (dist < 0.18f) {
            float glint = (float) Math.pow(1.0f - (dist / 0.18f), 2.5);
            return GradientEffect.interpolate(body, glintColor, glint);
        }
        return body;
    }
}
