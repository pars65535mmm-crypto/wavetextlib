package com.tyami.watelib.effect;

/** Shader-like animated highlight for vanilla font rendering (safe without custom GLSL assets). */
public record SparkleShaderEffect(float speed, float density, int sparkleColor) implements ColorEffect {
    @Override public int color(int index, int length, float time, int baseColor) {
        float wave = (float) ((Math.sin(time * speed + index * density) + 1.0) * .5);
        int a = Math.round(((sparkleColor >>> 24) & 255) * wave);
        int r = Math.min(255, ((baseColor >>> 16) & 255) + ((sparkleColor >>> 16) & 255) * a / 255);
        int g = Math.min(255, ((baseColor >>> 8) & 255) + ((sparkleColor >>> 8) & 255) * a / 255);
        int b = Math.min(255, (baseColor & 255) + (sparkleColor & 255) * a / 255);
        return (baseColor & 0xFF000000) | r << 16 | g << 8 | b;
    }
}
