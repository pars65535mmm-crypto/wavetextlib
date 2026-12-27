package com.tyami.watelib.shader;

/**
 * Immutable description of a custom shader effect.
 *
 * <p>Every field is optional to callers: {@link #of(String)} picks safe defaults
 * and {@code withX} returns a modified copy. Existing waveTextLib rendering is
 * untouched; shader rendering is strictly opt-in.</p>
 *
 * @param shader    registered shader name (see {@link ShaderRenderer#shaders()}),
 *                  e.g. {@code "lineglow"} or {@code "text_lineglow"}
 * @param speed     animation speed multiplier (1.0 = shader default)
 * @param intensity effect strength multiplier (1.0 = shader default)
 * @param scale     pattern scale multiplier (1.0 = shader default)
 * @param phase     phase offset added to the animation time
 * @param color     primary color, RGB ({@code 0xRRGGBB}) or ARGB ({@code 0xAARRGGBB}); opaque if alpha byte omitted
 * @param color2    secondary color, same format as {@code color}
 * @param color3    accent color, same format as {@code color}
 * @param alpha     output alpha multiplier, clamped by shaders to 0..1
 */
public record ShaderStyle(
        String shader,
        float speed,
        float intensity,
        float scale,
        float phase,
        int color,
        int color2,
        int color3,
        float alpha
) {
    public ShaderStyle {
        if (shader == null || shader.isBlank()) {
            shader = "lineglow";
        } else {
            shader = shader.trim();
            // Accept an optional namespace; watelib shaders live in the watelib namespace.
            if (shader.startsWith("watelib:")) shader = shader.substring("watelib:".length());
        }
        // Match waveTextLib color conventions: RGB receives opaque alpha; ARGB is kept.
        color = withOpaqueAlpha(color);
        color2 = withOpaqueAlpha(color2);
        color3 = withOpaqueAlpha(color3);
    }

    /** Creates a style for the named shader with safe defaults. */
    public static ShaderStyle of(String shaderName) {
        return new ShaderStyle(shaderName, 1.0f, 1.0f, 1.0f, 0.0f,
                0xFFFFFFFF, 0xFF80DFFF, 0xFFFFFFFF, 1.0f);
    }

    /** Same shader, different registered shader name. */
    public ShaderStyle withShader(String shaderName) { return new ShaderStyle(shaderName, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withSpeed(float speed) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withIntensity(float intensity) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withScale(float scale) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withPhase(float phase) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withColor(int color) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withColor2(int color2) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withColor3(int color3) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }
    public ShaderStyle withAlpha(float alpha) { return new ShaderStyle(shader, speed, intensity, scale, phase, color, color2, color3, alpha); }

    /** Convenience: primary + secondary color. */
    public ShaderStyle withColors(int color, int color2) { return withColor(color).withColor2(color2); }
    /** Convenience: primary + secondary + accent color. */
    public ShaderStyle withColors(int color, int color2, int color3) { return withColor(color).withColor2(color2).withColor3(color3); }

    /** Normalizes an RGB/ARGB color; adds opaque alpha when no alpha byte is supplied. */
    public static int withOpaqueAlpha(int color) {
        return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
    }

    /** Converts RGB/ARGB to a premultiplied-nothing float vector: r,g,b,a each 0..1. */
    public static float[] toRgba(int argb) {
        int normalized = withOpaqueAlpha(argb);
        return new float[]{
                ((normalized >>> 16) & 0xFF) / 255.0f,
                ((normalized >>> 8) & 0xFF) / 255.0f,
                (normalized & 0xFF) / 255.0f,
                ((normalized >>> 24) & 0xFF) / 255.0f
        };
    }
}
