package com.tyami.watelib.shader;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShaderStyleTest {
    @Test
    void defaultsAreSafeAndOptIn() {
        ShaderStyle style = ShaderStyle.of("lineglow");
        assertEquals("lineglow", style.shader());
        assertEquals(1.0f, style.speed());
        assertEquals(1.0f, style.intensity());
        assertEquals(1.0f, style.scale());
        assertEquals(0.0f, style.phase());
        assertEquals(1.0f, style.alpha());
        assertEquals(0xFFFFFFFF, style.color());
    }

    @Test
    void shaderNameTrimmedAndNamespaceStripped() {
        assertEquals("lineglow", ShaderStyle.of(" lineglow ").shader());
        assertEquals("text_cosmic", ShaderStyle.of("watelib:text_cosmic").shader());
    }

    @Test
    void nullOrBlankShaderFallsBack() {
        assertEquals("lineglow", ShaderStyle.of(null).shader());
        assertEquals("lineglow", ShaderStyle.of("  ").shader());
    }

    @Test
    void withXReturnsModifiedCopiesWithoutMutatingOriginal() {
        ShaderStyle base = ShaderStyle.of("aurora");
        ShaderStyle modified = base
                .withShader("fire")
                .withSpeed(2.0f)
                .withIntensity(3.0f)
                .withScale(4.0f)
                .withPhase(0.5f)
                .withColor(0xFF0000)
                .withColor2(0x00FF00)
                .withColor3(0x0000FF)
                .withAlpha(0.5f);

        assertEquals("aurora", base.shader());
        assertEquals(1.0f, base.speed());
        assertEquals("fire", modified.shader());
        assertEquals(2.0f, modified.speed());
        assertEquals(3.0f, modified.intensity());
        assertEquals(4.0f, modified.scale());
        assertEquals(0.5f, modified.phase());
        assertEquals(0xFFFF0000, modified.color());
        assertEquals(0xFF00FF00, modified.color2());
        assertEquals(0xFF0000FF, modified.color3());
        assertEquals(0.5f, modified.alpha());
    }

    @Test
    void opaqueAlphaAddedOnlyWhenNoAlphaByte() {
        assertEquals(0xFFFF0000, ShaderStyle.withOpaqueAlpha(0xFF0000));
        assertEquals(0x80FF0000, ShaderStyle.withOpaqueAlpha(0x80FF0000));
        assertEquals(0xFF000000, ShaderStyle.withOpaqueAlpha(0x00000000));
    }

    @Test
    void rgbaConversionNormalizes() {
        float[] rgba = ShaderStyle.toRgba(0xFF0000);
        assertArrayEquals(new float[]{1.0f, 0.0f, 0.0f, 1.0f}, rgba, 0.0001f);

        float[] half = ShaderStyle.toRgba(0x8000FF00);
        assertArrayEquals(new float[]{0.0f, 1.0f, 0.0f, 128.0f / 255.0f}, half, 0.0001f);
    }

    @Test
    void presetsReferenceKnownShadersAndDoNotMutate() {
        ShaderStyle lineglow = ShaderStyles.lineglow();
        ShaderStyle tuned = lineglow.withColor(0xFF0000).withSpeed(3.0f);
        assertEquals(1.0f, lineglow.speed());
        assertEquals(3.0f, tuned.speed());

        for (String name : new String[]{
                "lineglow", "lineglow_dual", "lineglow_edge", "scanline", "hologram", "glitch",
                "cosmic_blade", "aurora", "cherenkov", "infinity_cosmos", "void_field", "gmb_glitch",
                "plasma", "rainbow", "neon_pulse", "starfield", "shimmer", "fire", "electric",
                "matrix_rain", "portal", "blackhole", "warp", "grid_glow", "radial_glow", "speed_lines",
                "prismatic", "laser", "pulse_glow", "sweep", "noise", "vignette_glow", "pixelate",
                "chromatic", "dissolve", "smoke", "galaxy",
                "text_lineglow", "text_cosmic", "text_aurora", "text_rainbow", "text_glitch",
                "text_neon", "text_shimmer", "text_hologram", "text_fire", "text_scanline",
                "text_cherenkov", "text_prismatic", "text_dissolve"
        }) {
            assertTrue(ShaderRegistry.KNOWN_SHADERS.contains(name), name);
        }
    }

    @Test
    void animatedTextShaderIsOptInAndRemovable() {
        com.tyami.watelib.text.AnimatedText text = com.tyami.watelib.text.AnimatedText.of("hi");
        assertNull(text.shaderStyle());
        text.shaderLineglow();
        assertNotNull(text.shaderStyle());
        assertEquals("text_lineglow", text.shaderStyle().shader());
        text.clearShader();
        assertNull(text.shaderStyle());
    }
}

