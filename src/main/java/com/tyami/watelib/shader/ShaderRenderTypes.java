package com.tyami.watelib.shader;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Factory for custom shader {@link RenderType}s. All types are memoized; the
 * existing vanilla render types are untouched.
 */
public final class ShaderRenderTypes extends RenderType {
    private ShaderRenderTypes() {
        super("", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
    }

    /** Default texture used when none is supplied; custom shaders that sample Sampler0 read it but ignore it unless told otherwise. */
    public static final ResourceLocation WHITE_TEXTURE = new ResourceLocation("minecraft", "textures/block/white_concrete.png");

    /** Per render type parameters applied when the type is flushed. */
    public record Params(ShaderStyle style, float time) {}

    private static final Map<RenderType, Params> PARAMS = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> QUAD_TYPES = new ConcurrentHashMap<>();
    private static final Map<String, RenderType> TEXT_TYPES = new ConcurrentHashMap<>();

    /** Page info captured for vanilla glyph render types, used by the GlyphRenderTypes mixin. */
    public record GlyphPage(ResourceLocation location, boolean intensity) {}

    private static final Map<Object, GlyphPage> GLYPH_PAGES = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());

    // ------------------------------------------------------------------
    // quad render types
    // ------------------------------------------------------------------

    /** Custom shader render type for simple POSITION_COLOR_TEX quads. */
    public static RenderType shaderQuad(String shaderName, ResourceLocation texture) {
        String shader = normalize(shaderName);
        ResourceLocation location = texture == null ? WHITE_TEXTURE : texture;
        String key = shader + "|" + location;
        return QUAD_TYPES.computeIfAbsent(key, k -> {
            AtomicReference<RenderType> holder = new AtomicReference<>();
            RenderType renderType = create(
                    "watelib_shader_quad_" + shader + "_" + sanitize(location.toString()),
                    DefaultVertexFormat.POSITION_COLOR_TEX,
                    VertexFormat.Mode.QUADS,
                    256,
                    false,
                    true,
                    CompositeState.builder()
                            .setShaderState(shaderState(shader, holder))
                            .setTextureState(new RenderStateShard.TextureStateShard(location, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(NO_LIGHTMAP)
                            .setOverlayState(NO_OVERLAY)
                            .setWriteMaskState(COLOR_DEPTH_WRITE)
                            .createCompositeState(false)
            );
            holder.set(renderType);
            return renderType;
        });
    }

    /** Convenience: shader render type with caller-supplied parameters recorded for the next flush. */
    public static RenderType shaderQuad(String shaderName, ResourceLocation texture, ShaderStyle style, float time) {
        RenderType renderType = shaderQuad(shaderName, texture);
        PARAMS.put(renderType, new Params(style == null ? ShaderStyle.of(shaderName) : style, time));
        return renderType;
    }

    /** Raw accessor for advanced renderers; {@code params} is applied when this type is flushed. */
    public static RenderType shaderQuad(ShaderStyle style, ResourceLocation texture, float time) {
        ShaderStyle resolved = style == null ? ShaderStyle.of("lineglow") : style;
        return shaderQuad(resolved.shader(), texture, resolved, time);
    }

    // ------------------------------------------------------------------
    // text render types
    // ------------------------------------------------------------------

    /** Custom shader render type matching vanilla POSITION_COLOR_TEX_LIGHTMAP glyph rendering. */
    public static RenderType shaderText(String shaderName, ResourceLocation texture, Font.DisplayMode mode, boolean intensity) {
        String shader = normalize(shaderName);
        ResourceLocation location = texture == null ? TextureAtlas.LOCATION_BLOCKS : texture;
        Font.DisplayMode resolvedMode = mode == null ? Font.DisplayMode.NORMAL : mode;
        String key = shader + "|" + location + "|" + resolvedMode + "|" + intensity;
        return TEXT_TYPES.computeIfAbsent(key, k -> {
            AtomicReference<RenderType> holder = new AtomicReference<>();
            RenderType renderType = create(
                    "watelib_shader_text_" + shader + "_" + sanitize(location.toString()) + "_" + resolvedMode + "_" + intensity,
                    DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                    VertexFormat.Mode.QUADS,
                    256,
                    false,
                    true,
                    CompositeState.builder()
                            .setShaderState(shaderState(shader, holder))
                            .setTextureState(new RenderStateShard.TextureStateShard(location, false, false))
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(LIGHTMAP)
                            .setOverlayState(NO_OVERLAY)
                            .setWriteMaskState(COLOR_DEPTH_WRITE)
                            // match vanilla Font.DisplayMode handling
                            .setDepthTestState(resolvedMode == Font.DisplayMode.SEE_THROUGH ? NO_DEPTH_TEST : LEQUAL_DEPTH_TEST)
                            .setLayeringState(resolvedMode == Font.DisplayMode.POLYGON_OFFSET ? POLYGON_OFFSET_LAYERING : NO_LAYERING)
                            .createCompositeState(false)
            );
            holder.set(renderType);
            return renderType;
        });
    }

    /** Convenience overload. */
    public static RenderType shaderText(ShaderStyle style, ResourceLocation texture, Font.DisplayMode mode, boolean intensity, float time) {
        ShaderStyle resolved = style == null ? ShaderStyle.of("text_lineglow") : style;
        RenderType renderType = shaderText(resolved.shader(), texture, mode, intensity);
        PARAMS.put(renderType, new Params(resolved, time));
        return renderType;
    }

    // ------------------------------------------------------------------
    // mixin hooks
    // ------------------------------------------------------------------

    /** Called by the GlyphRenderTypes mixin when vanilla creates a per-page glyph render type holder. */
    public static void recordGlyphPage(Object glyphRenderTypes, ResourceLocation location, boolean intensity) {
        if (glyphRenderTypes == null || location == null) return;
        GLYPH_PAGES.put(glyphRenderTypes, new GlyphPage(location, intensity));
    }

    /** Called by the GlyphRenderTypes mixin on {@code select}. Returns null when no shader override is active. */
    public static RenderType replaceGlyphRenderType(Object glyphRenderTypes, Font.DisplayMode mode, RenderType original) {
        ShaderRenderContext.Scope scope = ShaderRenderContext.current();
        if (scope == null) return null;
        ShaderStyle style = scope.style();
        if (style == null) return null;
        if (ShaderRegistry.shader(style.shader()) == null) return null;

        GlyphPage page = GLYPH_PAGES.get(glyphRenderTypes);
        if (page == null) return null;

        RenderType renderType = shaderText(style.shader(), page.location(), mode, page.intensity());
        PARAMS.put(renderType, new Params(style, scope.time()));
        if (scope.usedRenderTypes() != null && !scope.usedRenderTypes().contains(renderType)) {
            scope.usedRenderTypes().add(renderType);
        }
        return renderType;
    }

    /** Set params for a render type (used by renderers that draw into a type manually). */
    public static void setParams(RenderType renderType, ShaderStyle style, float time) {
        if (renderType == null) return;
        PARAMS.put(renderType, new Params(style == null ? ShaderStyle.of("lineglow") : style, time));
    }

    public static Params params(RenderType renderType) { return renderType == null ? null : PARAMS.get(renderType); }

    /** Flushes any custom render types used inside {@code scope}; safe no-op when none. */
    public static void flushUsed(ShaderRenderContext.Scope scope, net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource) {
        if (scope == null || bufferSource == null || scope.usedRenderTypes() == null) return;
        for (RenderType renderType : scope.usedRenderTypes()) {
            bufferSource.endBatch(renderType);
        }
        scope.usedRenderTypes().clear();
    }

    // ------------------------------------------------------------------
    // internals
    // ------------------------------------------------------------------

    private static RenderStateShard.ShaderStateShard shaderState(String shaderName, AtomicReference<RenderType> holder) {
        String shaderId = normalize(shaderName);
        return new RenderStateShard.ShaderStateShard(() -> ShaderRegistry.shader(shaderId)) {
            @Override
            public void setupRenderState() {
                super.setupRenderState();
                ShaderInstance shader = ShaderRegistry.shader(shaderId);
                if (shader == null) return;
                RenderType renderType = holder.get();
                Params params = renderType == null ? null : PARAMS.get(renderType);
                applyUniforms(shader, params, shaderId);
            }
        };
    }

    private static void applyUniforms(ShaderInstance shader, Params params, String shaderId) {
        ShaderStyle style = params == null ? ShaderStyle.of(shaderId) : params.style();
        if (style == null) style = ShaderStyle.of(shaderId);
        float time = params == null ? 0.0f : params.time();

        setFloat(shader, "EffectTime", time);
        setFloat(shader, "EffectSpeed", style.speed());
        setFloat(shader, "EffectIntensity", style.intensity());
        setFloat(shader, "EffectScale", style.scale());
        setFloat(shader, "EffectPhase", style.phase());
        setFloat(shader, "EffectAlpha", style.alpha());
        setColor(shader, "EffectColor", style.color());
        setColor(shader, "EffectColor2", style.color2());
        setColor(shader, "EffectColor3", style.color3());
    }

    private static void setFloat(ShaderInstance shader, String name, float value) {
        com.mojang.blaze3d.shaders.Uniform uniform = shader.getUniform(name);
        if (uniform != null) uniform.set(Float.isFinite(value) ? value : 0.0f);
    }

    private static void setColor(ShaderInstance shader, String name, int argb) {
        com.mojang.blaze3d.shaders.Uniform uniform = shader.getUniform(name);
        if (uniform == null) return;
        float[] rgba = ShaderStyle.toRgba(argb);
        uniform.set(rgba[0], rgba[1], rgba[2], rgba[3]);
    }

    private static String normalize(String shaderName) {
        if (shaderName == null || shaderName.isBlank()) return "lineglow";
        String trimmed = shaderName.trim();
        if (trimmed.startsWith("watelib:")) trimmed = trimmed.substring("watelib:".length());
        return trimmed;
    }

    private static String sanitize(String value) {
        return value.replaceAll("[^a-zA-Z0-9_.-]", "_");
    }

    /** Registered shader names known to waveTextLib (whether or not currently loaded). */
    public static Set<String> knownShaders() { return ShaderRegistry.KNOWN_SHADERS; }
}
