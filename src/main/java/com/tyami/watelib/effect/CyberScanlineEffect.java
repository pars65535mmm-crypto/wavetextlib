package com.tyami.watelib.effect;

/** Cyberpunk scanline sweep: deep digital cyan with a sharp high-contrast laser scan beam. */
public record CyberScanlineEffect(int baseNeonColor, int scanColor, float speed) implements ColorEffect, GlowEffect {
    private float scanBeam(int index, int length, float time) {
        float cycle = (time * Math.max(0.1f, speed)) % 1.4f;
        if (cycle < 0.0f) cycle += 1.4f;
        float p = length <= 1 ? 0.5f : (float) index / (length - 1);
        float dist = Math.abs(p - cycle);
        if (dist > 0.14f) return 0.0f;
        return 1.0f - (dist / 0.14f);
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        float beam = scanBeam(index, length, time);
        return GradientEffect.interpolate(baseNeonColor, scanColor, beam);
    }

    @Override
    public int glowColor(int index, int length, float time, int baseGlowColor) {
        float beam = scanBeam(index, length, time);
        int alpha = Math.round(70 + beam * 150);
        int col = beam > 0.25f ? scanColor : baseNeonColor;
        return (col & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public int glowRadius(int index, float time, int baseRadius) {
        return 1;
    }
}
