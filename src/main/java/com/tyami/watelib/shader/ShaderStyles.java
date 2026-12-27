package com.tyami.watelib.shader;

/**
 * Ready-made {@link ShaderStyle} presets. All presets are plain values; call
 * {@code withX} on any preset to customize it. Nothing here changes existing
 * waveTextLib rendering.
 */
public final class ShaderStyles {
    private ShaderStyles() {}

    // ------------------------------------------------------------------
    // lineglow family (also available as text_* for glyph rendering)
    // ------------------------------------------------------------------

    /** Animated scan lines with a moving sweep; classic "lineglow". */
    public static ShaderStyle lineglow() { return ShaderStyle.of("lineglow").withColors(0xFF66E0FF, 0xFF1A7BFF, 0xFFFFFFFF); }
    public static ShaderStyle lineglow(int color) { return lineglow().withColor(color); }
    public static ShaderStyle lineglow(int color, int color2) { return lineglow().withColors(color, color2); }
    public static ShaderStyle lineglow(int color, int color2, float speed, float intensity, float scale, float phase) {
        return lineglow(color, color2).withSpeed(speed).withIntensity(intensity).withScale(scale).withPhase(phase);
    }

    /** Glowing scan lines plus a bright scan bar; two tones. */
    public static ShaderStyle lineglowDual() { return ShaderStyle.of("lineglow_dual").withColors(0xFF66E0FF, 0xFFFF66CC, 0xFFFFFFFF); }
    /** Glowing border + inner scanline. */
    public static ShaderStyle lineglowEdge() { return ShaderStyle.of("lineglow_edge").withColors(0xFF66E0FF, 0xFF1A7BFF, 0xFFFFFFFF); }
    /** Glowing lineglow tinted gold. */
    public static ShaderStyle lineglowGold() { return lineglow(0xFFF5C542, 0xFFFFF2B0); }
    /** Glowing lineglow tinted magenta. */
    public static ShaderStyle lineglowMagenta() { return lineglow(0xFFFF66CC, 0xFFB066FF); }
    /** Glowing lineglow tinted cyan. */
    public static ShaderStyle lineglowCyan() { return lineglow(0xFF66E0FF, 0xFFA6FFEA); }
    /** Glowing lineglow tinted rainbow-ish accent. */
    public static ShaderStyle lineglowRainbow() { return ShaderStyle.of("lineglow_dual").withColors(0xFFFF5577, 0xFF66E0FF, 0xFFFFEE55).withSpeed(1.3f); }

    // ------------------------------------------------------------------
    // scan / CRT / hologram
    // ------------------------------------------------------------------

    public static ShaderStyle scanline() { return ShaderStyle.of("scanline").withColors(0xFF66FFCC, 0xFF0A2A22, 0xFFFFFFFF); }
    public static ShaderStyle hologram() { return ShaderStyle.of("hologram").withColors(0xFF66E0FF, 0xFF1A7BFF, 0xFFFFFFFF); }
    public static ShaderStyle hologram(int color) { return hologram().withColor(color); }
    public static ShaderStyle glitch() { return ShaderStyle.of("glitch").withColors(0xFFFF66CC, 0xFF66E0FF, 0xFFFFFFFF); }
    public static ShaderStyle scanline(int color) { return scanline().withColor(color); }

    // ------------------------------------------------------------------
    // ported from Forlaism 遊戯者の剣 + friends
    // ------------------------------------------------------------------

    /** The 遊戯者の剣 cosmic blade space shader, reusable anywhere. */
    public static ShaderStyle cosmicBlade() { return ShaderStyle.of("cosmic_blade"); }
    public static ShaderStyle cosmicBlade(float speed, float intensity) { return cosmicBlade().withSpeed(speed).withIntensity(intensity); }

    public static ShaderStyle aurora() { return ShaderStyle.of("aurora").withColors(0xFF4CFF80, 0xFF33E6CC, 0xFF994CFF); }
    public static ShaderStyle aurora(float speed, float intensity) { return aurora().withSpeed(speed).withIntensity(intensity); }

    public static ShaderStyle cherenkov() { return ShaderStyle.of("cherenkov").withColor(0xFF99D9FF); }
    public static ShaderStyle cherenkov(int color, float speed, float intensity) { return cherenkov().withColor(color).withSpeed(speed).withIntensity(intensity); }

    public static ShaderStyle infinityCosmos() { return ShaderStyle.of("infinity_cosmos").withColor(0xFF99D9FF); }
    public static ShaderStyle voidField() { return ShaderStyle.of("void_field").withColor(0xFF99D9FF); }
    public static ShaderStyle gmbGlitch() { return ShaderStyle.of("gmb_glitch"); }

    // ------------------------------------------------------------------
    // extra shaders
    // ------------------------------------------------------------------

    public static ShaderStyle plasma() { return ShaderStyle.of("plasma").withColors(0xFFFF55FF, 0xFF55FFFF, 0xFF5555FF); }
    public static ShaderStyle rainbow() { return ShaderStyle.of("rainbow"); }
    public static ShaderStyle neonPulse() { return ShaderStyle.of("neon_pulse").withColor(0xFF66E0FF); }
    public static ShaderStyle neonPulse(int color) { return neonPulse().withColor(color); }
    public static ShaderStyle starfield() { return ShaderStyle.of("starfield").withColors(0xFFFFFFFF, 0xFF99BBFF, 0xFF050510); }
    public static ShaderStyle shimmer() { return ShaderStyle.of("shimmer").withColors(0xFFFFFFFF, 0xFFFFF4C2, 0xFFFFFFFF); }
    public static ShaderStyle fire() { return ShaderStyle.of("fire").withColors(0xFFFF5500, 0xFFFFCC00, 0xFFFFFF66); }
    public static ShaderStyle electric() { return ShaderStyle.of("electric").withColors(0xFF66CCFF, 0xFFFFFFFF, 0xFF1A5BFF); }
    public static ShaderStyle matrixRain() { return ShaderStyle.of("matrix_rain").withColors(0xFF00FF66, 0xFFAAFFCC, 0xFF003311); }
    public static ShaderStyle portal() { return ShaderStyle.of("portal").withColors(0xFFAA55FF, 0xFF55FFFF, 0xFF110022); }
    public static ShaderStyle blackhole() { return ShaderStyle.of("blackhole").withColors(0xFF99D9FF, 0xFFFFFFFF, 0xFF000000); }
    public static ShaderStyle warp() { return ShaderStyle.of("warp").withColors(0xFF66E0FF, 0xFFFFFFFF, 0xFF1A7BFF); }
    public static ShaderStyle gridGlow() { return ShaderStyle.of("grid_glow").withColors(0xFF66E0FF, 0xFF1A3B6B, 0xFFFFFFFF); }
    public static ShaderStyle radialGlow() { return ShaderStyle.of("radial_glow").withColor(0xFF66E0FF); }
    public static ShaderStyle speedLines() { return ShaderStyle.of("speed_lines").withColors(0xFFFFFFFF, 0xFF66E0FF, 0xFF000000); }
    public static ShaderStyle prismatic() { return ShaderStyle.of("prismatic").withColors(0xFFFF5577, 0xFFFFEE55, 0xFF55FFCC); }
    public static ShaderStyle laser() { return ShaderStyle.of("laser").withColors(0xFFFF3355, 0xFFFFFFFF, 0xFF550011); }
    public static ShaderStyle dissolve() { return ShaderStyle.of("dissolve").withColors(0xFFFFAA33, 0xFFFF5511, 0xFF222222); }
    public static ShaderStyle pixelate() { return ShaderStyle.of("pixelate").withScale(16.0f); }
    public static ShaderStyle chromatic() { return ShaderStyle.of("chromatic").withScale(4.0f); }
    public static ShaderStyle pulseGlow() { return ShaderStyle.of("pulse_glow").withColor(0xFF66E0FF); }
    public static ShaderStyle noise() { return ShaderStyle.of("noise").withColors(0xFFFFFFFF, 0xFF000000, 0xFFFFFFFF); }
    public static ShaderStyle vignetteGlow() { return ShaderStyle.of("vignette_glow").withColor(0xFF66E0FF); }
    public static ShaderStyle sweep() { return ShaderStyle.of("sweep").withColors(0xFFFFFFFF, 0xFF66E0FF, 0xFF000000); }
    public static ShaderStyle smoke() { return ShaderStyle.of("smoke").withColors(0xFFAAAAAA, 0xFF555555, 0xFF111111); }
    public static ShaderStyle galaxy() { return ShaderStyle.of("galaxy").withColors(0xFFFF66CC, 0xFF66E0FF, 0xFF1A0B3B); }

    // ------------------------------------------------------------------
    // text shaders
    // ------------------------------------------------------------------

    public static ShaderStyle textLineglow() { return ShaderStyle.of("text_lineglow").withColors(0xFF66E0FF, 0xFF1A7BFF, 0xFFFFFFFF); }
    public static ShaderStyle textLineglow(int color, int color2) { return textLineglow().withColors(color, color2); }
    public static ShaderStyle textCosmic() { return ShaderStyle.of("text_cosmic").withColors(0xFFCC66FF, 0xFF66CCFF, 0xFFFFFFFF); }
    public static ShaderStyle textAurora() { return ShaderStyle.of("text_aurora").withColors(0xFF4CFF80, 0xFF33E6CC, 0xFF994CFF); }
    public static ShaderStyle textRainbow() { return ShaderStyle.of("text_rainbow"); }
    public static ShaderStyle textGlitch() { return ShaderStyle.of("text_glitch").withColors(0xFFFF66CC, 0xFF66E0FF, 0xFFFFFFFF); }
    public static ShaderStyle textNeon() { return ShaderStyle.of("text_neon").withColor(0xFF66E0FF); }
    public static ShaderStyle textNeon(int color) { return textNeon().withColor(color); }
    public static ShaderStyle textShimmer() { return ShaderStyle.of("text_shimmer").withColors(0xFFFFFFFF, 0xFFFFF4C2, 0xFFFFFFFF); }
    public static ShaderStyle textHologram() { return ShaderStyle.of("text_hologram").withColors(0xFF66E0FF, 0xFF1A7BFF, 0xFFFFFFFF); }
    public static ShaderStyle textFire() { return ShaderStyle.of("text_fire").withColors(0xFFFF5500, 0xFFFFCC00, 0xFFFFFF66); }
    public static ShaderStyle textScanline() { return ShaderStyle.of("text_scanline").withColors(0xFF66FFCC, 0xFF0A2A22, 0xFFFFFFFF); }
    public static ShaderStyle textCherenkov() { return ShaderStyle.of("text_cherenkov").withColor(0xFF99D9FF); }
    public static ShaderStyle textGold() { return textShimmer().withColors(0xFFFFF4C2, 0xFFF5C542, 0xFFFFFFFF); }
    public static ShaderStyle textPrismatic() { return ShaderStyle.of("text_prismatic").withColors(0xFFFF5577, 0xFFFFEE55, 0xFF55FFCC); }
    public static ShaderStyle textDissolve() { return ShaderStyle.of("text_dissolve").withColors(0xFFFFAA33, 0xFFFF5511, 0xFF222222); }
}
