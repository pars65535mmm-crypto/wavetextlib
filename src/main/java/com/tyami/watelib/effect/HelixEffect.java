package com.tyami.watelib.effect;

/** Pseudo-3D helix orbit: pairs vertical sine motion with depth-based scaling and shading. */
public record HelixEffect(float amplitude, float speed, float phaseOffset)
        implements PositionEffect, ScaleEffect, ColorEffect {
    @Override
    public float yOffset(int index, float time) {
        return (float) Math.sin(time * speed + index * phaseOffset) * amplitude;
    }

    @Override
    public float scale(int index, float time) {
        // Cosine is 90 degrees out of phase with sine, simulating front/back Z-depth
        double depth = Math.cos(time * speed + index * phaseOffset);
        return 1.0f + (float) depth * 0.28f;
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        double depth = (Math.cos(time * speed + index * phaseOffset) + 1.0) * 0.5;
        float shade = 0.55f + 0.45f * (float) depth;
        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) alpha = 0xFF;
        int r = Math.min(255, Math.round(((baseColor >>> 16) & 0xFF) * shade));
        int g = Math.min(255, Math.round(((baseColor >>> 8) & 0xFF) * shade));
        int b = Math.min(255, Math.round((baseColor & 0xFF) * shade));
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }
}
