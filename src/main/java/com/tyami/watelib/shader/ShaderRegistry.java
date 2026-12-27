package com.tyami.watelib.shader;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers waveTextLib custom shaders on the client. Registration is additive;
 * nothing about vanilla or existing waveTextLib rendering changes.
 */
@Mod.EventBusSubscriber(
        modid = "watelib",
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public final class ShaderRegistry {
    private ShaderRegistry() {}

    public static final String NAMESPACE = "watelib";

    /** Every shader waveTextLib ships; loads are tracked separately in {@link #SHADERS}. */
    public static final Set<String> KNOWN_SHADERS = Set.of(
            // lineglow family
            "lineglow", "lineglow_dual", "lineglow_edge", "scanline", "hologram", "glitch",
            // ported from Forlaism
            "cosmic_blade", "aurora", "cherenkov", "infinity_cosmos", "void_field", "gmb_glitch",
            // extra shaders
            "plasma", "rainbow", "neon_pulse", "starfield", "shimmer", "fire", "electric",
            "matrix_rain", "portal", "blackhole", "warp", "grid_glow", "radial_glow", "speed_lines",
            "prismatic", "laser", "pulse_glow", "sweep", "noise", "vignette_glow", "pixelate",
            "chromatic", "dissolve", "smoke", "galaxy",
            // text shaders
            "text_lineglow", "text_cosmic", "text_aurora", "text_rainbow", "text_glitch",
            "text_neon", "text_shimmer", "text_hologram", "text_fire", "text_scanline",
            "text_cherenkov", "text_prismatic", "text_dissolve"
    );

    /** Shaders rendered onto simple quads (POSITION_COLOR_TEX). */
    public static final List<String> QUAD_SHADERS = List.of(
            "lineglow", "lineglow_dual", "lineglow_edge", "scanline", "hologram", "glitch",
            "cosmic_blade", "aurora", "cherenkov", "infinity_cosmos", "void_field", "gmb_glitch",
            "plasma", "rainbow", "neon_pulse", "starfield", "shimmer", "fire", "electric",
            "matrix_rain", "portal", "blackhole", "warp", "grid_glow", "radial_glow", "speed_lines",
            "prismatic", "laser", "pulse_glow", "sweep", "noise", "vignette_glow", "pixelate",
            "chromatic", "dissolve", "smoke", "galaxy"
    );

    /** Shaders applied to rendered glyphs (POSITION_COLOR_TEX_LIGHTMAP). */
    public static final List<String> TEXT_SHADERS = List.of(
            "text_lineglow", "text_cosmic", "text_aurora", "text_rainbow", "text_glitch",
            "text_neon", "text_shimmer", "text_hologram", "text_fire", "text_scanline",
            "text_cherenkov", "text_prismatic", "text_dissolve"
    );

    private static final Map<String, ShaderInstance> SHADERS = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        for (String name : KNOWN_SHADERS) {
            boolean text = name.startsWith("text_");
            register(event, name, text
                    ? DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP
                    : DefaultVertexFormat.POSITION_COLOR_TEX);
        }
    }

    private static void register(RegisterShadersEvent event, String name, com.mojang.blaze3d.vertex.VertexFormat format) {
        try {
            event.registerShader(
                    new ShaderInstance(
                            event.getResourceProvider(),
                            new ResourceLocation(NAMESPACE, name),
                            format
                    ),
                    shader -> SHADERS.put(name, shader)
            );
        } catch (IOException e) {
            System.err.println("[waveTextLib] Failed to load shader " + name + ": " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("[waveTextLib] Failed to register shader " + name + ": " + e.getMessage());
        }
    }

    /** Returns the loaded shader instance, or null when it failed to load / isn't registered yet. */
    public static ShaderInstance shader(String name) {
        if (name == null) return null;
        String trimmed = name.trim();
        if (trimmed.startsWith(NAMESPACE + ":")) trimmed = trimmed.substring(NAMESPACE.length() + 1);
        return SHADERS.get(trimmed);
    }

    public static boolean isLoaded(String name) { return shader(name) != null; }
}
