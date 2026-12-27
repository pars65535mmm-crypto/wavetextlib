package com.tyami.watelib.shader;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * One-stop entry point for custom shaders in waveTextLib.
 *
 * <p>Everything here is opt-in and additive; no existing rendering changes.
 * Typical use:</p>
 *
 * <pre>{@code
 * // Full-screen-ish panel with an animated shader
 * ShaderRenderer.renderQuad(graphics, x, y, w, h, ShaderStyles.lineglow());
 *
 * // Same shader on text
 * ShaderRenderer.renderText(graphics, "Hello", x, y, ShaderStyles.textLineglow());
 *
 * // Any other renderer can grab a RenderType
 * RenderType type = ShaderRenderer.renderType("cosmic_blade", myTexture);
 * }</pre>
 */
public final class ShaderRenderer {
    private ShaderRenderer() {}

    public static final int FULL_BRIGHT_LIGHT = 15728880;

    // ------------------------------------------------------------------
    // discovery
    // ------------------------------------------------------------------

    /** Names of all shaders waveTextLib ships (whether currently loaded or not). */
    public static Set<String> shaders() { return ShaderRegistry.KNOWN_SHADERS; }

    /** Shaders usable on quads. */
    public static List<String> quadShaders() { return ShaderRegistry.QUAD_SHADERS; }

    /** Shaders usable on text. */
    public static List<String> textShaders() { return ShaderRegistry.TEXT_SHADERS; }

    /** True when the named shader registered successfully on the client. */
    public static boolean isLoaded(String shaderName) { return ShaderRegistry.isLoaded(shaderName); }

    /** Shared mutable-safe list view helper (returns a copy). */
    public static List<String> shaderNames() {
        List<String> names = new ArrayList<>(ShaderRegistry.KNOWN_SHADERS);
        Collections.sort(names);
        return names;
    }

    // ------------------------------------------------------------------
    // raw render types
    // ------------------------------------------------------------------

    /** Custom render type for POSITION_COLOR_TEX quads; mesh vertices need position, color, uv. */
    public static RenderType renderType(String shaderName) {
        return renderType(shaderName, ShaderRenderTypes.WHITE_TEXTURE);
    }

    public static RenderType renderType(String shaderName, ResourceLocation texture) {
        return ShaderRenderTypes.shaderQuad(shaderName, texture);
    }

    public static RenderType renderType(ShaderStyle style) {
        ShaderStyle resolved = style == null ? ShaderStyle.of("lineglow") : style;
        return ShaderRenderTypes.shaderQuad(resolved.shader(), ShaderRenderTypes.WHITE_TEXTURE, resolved, elapsedSeconds());
    }

    public static RenderType renderType(ShaderStyle style, ResourceLocation texture, float time) {
        ShaderStyle resolved = style == null ? ShaderStyle.of("lineglow") : style;
        return ShaderRenderTypes.shaderQuad(resolved.shader(), texture, resolved, time);
    }

    /** Custom text render type matching vanilla POSITION_COLOR_TEX_LIGHTMAP glyphs. */
    public static RenderType textRenderType(String shaderName, ResourceLocation texture, Font.DisplayMode mode, boolean intensity) {
        return ShaderRenderTypes.shaderText(shaderName, texture, mode, intensity);
    }

    // ------------------------------------------------------------------
    // quads
    // ------------------------------------------------------------------

    public static void renderQuad(GuiGraphics graphics, int x, int y, int width, int height, String shaderName) {
        renderQuad(graphics, x, y, width, height, ShaderStyle.of(shaderName));
    }

    public static void renderQuad(GuiGraphics graphics, int x, int y, int width, int height, ShaderStyle style) {
        renderQuad(graphics, (float) x, (float) y, (float) width, (float) height, style, 0xFFFFFFFF, elapsedSeconds());
    }

    public static void renderQuad(GuiGraphics graphics, int x, int y, int width, int height, ShaderStyle style, int color) {
        renderQuad(graphics, (float) x, (float) y, (float) width, (float) height, style, color, elapsedSeconds());
    }

    public static void renderQuad(GuiGraphics graphics, int x, int y, int width, int height, ShaderStyle style, int color, float time) {
        renderQuad(graphics, (float) x, (float) y, (float) width, (float) height, style, color, time);
    }

    public static void renderQuad(GuiGraphics graphics, float x, float y, float width, float height, ShaderStyle style) {
        renderQuad(graphics, x, y, width, height, style, 0xFFFFFFFF, elapsedSeconds());
    }

    public static void renderQuad(GuiGraphics graphics, float x, float y, float width, float height, ShaderStyle style, int color, float time) {
        renderQuadTexture(graphics, x, y, width, height, ShaderRenderTypes.WHITE_TEXTURE, style, color, time);
    }

    /** Render a quad shader reading {@code texture} as Sampler0. */
    public static void renderTexture(GuiGraphics graphics, int x, int y, int width, int height,
                                     ResourceLocation texture, ShaderStyle style) {
        renderQuadTexture(graphics, x, y, width, height, texture, style, 0xFFFFFFFF, elapsedSeconds());
    }

    public static void renderTexture(GuiGraphics graphics, int x, int y, int width, int height,
                                     ResourceLocation texture, ShaderStyle style, int color, float time) {
        renderQuadTexture(graphics, (float) x, (float) y, (float) width, (float) height, texture, style, color, time);
    }

    public static void renderQuadTexture(GuiGraphics graphics, float x, float y, float width, float height,
                                         ResourceLocation texture, ShaderStyle style, int color, float time) {
        if (graphics == null || width == 0.0f || height == 0.0f) return;
        ShaderStyle resolved = style == null ? ShaderStyle.of("lineglow") : style;
        if (!ShaderRegistry.isLoaded(resolved.shader())) return;

        RenderType renderType = ShaderRenderTypes.shaderQuad(resolved.shader(), texture, resolved, time);
        Matrix4f matrix = graphics.pose().last().pose();
        MultiBufferSource.BufferSource buffer = graphics.bufferSource();

        int argb = ShaderStyle.withOpaqueAlpha(color);
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        VertexConsumer consumer = buffer.getBuffer(renderType);
        consumer.vertex(matrix, x, y, 0.0f).color(r, g, b, a).uv(0.0f, 0.0f).endVertex();
        consumer.vertex(matrix, x + width, y, 0.0f).color(r, g, b, a).uv(1.0f, 0.0f).endVertex();
        consumer.vertex(matrix, x + width, y + height, 0.0f).color(r, g, b, a).uv(1.0f, 1.0f).endVertex();
        consumer.vertex(matrix, x, y + height, 0.0f).color(r, g, b, a).uv(0.0f, 1.0f).endVertex();

        buffer.endBatch(renderType);
    }

    // ------------------------------------------------------------------
    // text
    // ------------------------------------------------------------------

    public static int renderText(GuiGraphics graphics, String text, int x, int y, ShaderStyle style) {
        return renderText(graphics, text, x, y, style, 0xFFFFFFFF, elapsedSeconds());
    }

    public static int renderText(GuiGraphics graphics, String text, int x, int y, ShaderStyle style, int baseColor) {
        return renderText(graphics, text, x, y, style, baseColor, elapsedSeconds());
    }

    public static int renderText(GuiGraphics graphics, String text, int x, int y, ShaderStyle style, int baseColor, float time) {
        return renderText(graphics, text, x, y, style, baseColor, false, time);
    }

    public static int renderText(GuiGraphics graphics, String text, int x, int y, ShaderStyle style,
                                 int baseColor, boolean shadow, float time) {
        if (graphics == null || text == null || text.isEmpty()) return x;
        ShaderStyle resolved = style == null ? ShaderStyle.of("text_lineglow") : style;
        Font font = Minecraft.getInstance().font;

        if (!ShaderRegistry.isLoaded(resolved.shader())) {
            return graphics.drawString(font, text, x, y, baseColor, shadow);
        }

        Matrix4f matrix = graphics.pose().last().pose();
        MultiBufferSource.BufferSource buffer = graphics.bufferSource();

        ShaderRenderContext.Scope previous = ShaderRenderContext.push(resolved, time);
        try {
            int result = font.drawInBatch(
                    text, (float) x, (float) y, baseColor, shadow,
                    matrix, buffer, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT_LIGHT, font.isBidirectional());
            ShaderRenderContext.Scope scope = ShaderRenderContext.current();
            ShaderRenderTypes.flushUsed(scope, buffer);
            return result;
        } finally {
            ShaderRenderContext.pop(previous);
        }
    }

    public static int renderText(GuiGraphics graphics, FormattedCharSequence text, int x, int y, ShaderStyle style) {
        return renderText(graphics, text, x, y, style, 0xFFFFFFFF, elapsedSeconds());
    }

    public static int renderText(GuiGraphics graphics, FormattedCharSequence text, int x, int y, ShaderStyle style, int baseColor, float time) {
        if (graphics == null || text == null) return x;
        ShaderStyle resolved = style == null ? ShaderStyle.of("text_lineglow") : style;
        Font font = Minecraft.getInstance().font;

        if (!ShaderRegistry.isLoaded(resolved.shader())) {
            return graphics.drawString(font, text, x, y, baseColor, false);
        }

        Matrix4f matrix = graphics.pose().last().pose();
        MultiBufferSource.BufferSource buffer = graphics.bufferSource();

        ShaderRenderContext.Scope previous = ShaderRenderContext.push(resolved, time);
        try {
            int result = font.drawInBatch(
                    text, (float) x, (float) y, baseColor, false,
                    matrix, buffer, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT_LIGHT);
            ShaderRenderContext.Scope scope = ShaderRenderContext.current();
            ShaderRenderTypes.flushUsed(scope, buffer);
            return result;
        } finally {
            ShaderRenderContext.pop(previous);
        }
    }

    public static int renderText(GuiGraphics graphics, Component text, int x, int y, ShaderStyle style) {
        return renderText(graphics, text == null ? "" : text.getString(), x, y, style);
    }

    // ------------------------------------------------------------------
    // time
    // ------------------------------------------------------------------

    /** Shared client-clock seconds used by default overloads. */
    public static float elapsedSeconds() {
        return Util.getMillis() / 1000.0f;
    }
}
