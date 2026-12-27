package com.tyami.watelib.text;

import com.tyami.watelib.shader.ShaderRenderContext;
import com.tyami.watelib.shader.ShaderRenderTypes;
import com.tyami.watelib.shader.ShaderRegistry;
import com.tyami.watelib.shader.ShaderStyle;

import com.tyami.watelib.effect.ColorEffect;
import com.tyami.watelib.effect.DropInEffect;
import com.tyami.watelib.effect.GhostAfterimageEffect;
import com.tyami.watelib.effect.GlowEffect;
import com.tyami.watelib.effect.ImpactSlamEffect;
import com.tyami.watelib.effect.OutlineEffect;
import com.tyami.watelib.effect.PositionEffect;
import com.tyami.watelib.effect.RotationEffect;
import com.tyami.watelib.effect.ScaleEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import java.util.List;

/** Internal renderer; each Unicode code point is drawn independently. */
public final class AnimatedTextRenderer {
    private AnimatedTextRenderer() {}

    public static void render(GuiGraphics graphics, AnimatedText text, int x, int y, float time) {
        render(graphics, text, x, y, time, time);
    }

    static void render(GuiGraphics graphics, AnimatedText text, int x, int y,
                       float time, float elapsedSinceStart) {
        ShaderStyle shaderStyle = text.shaderStyle();
        if (shaderStyle == null || !ShaderRegistry.isLoaded(shaderStyle.shader())) {
            renderContent(graphics, text, x, y, time, elapsedSinceStart);
            return;
        }
        // Custom shader rendering (opt-in); existing rendering path is untouched when shaderStyle == null.
        ShaderRenderContext.Scope previous = ShaderRenderContext.push(shaderStyle, time);
        try {
            renderContent(graphics, text, x, y, time, elapsedSinceStart);
            ShaderRenderTypes.flushUsed(ShaderRenderContext.current(), graphics.bufferSource());
        } finally {
            ShaderRenderContext.pop(previous);
        }
    }

    private static void renderContent(GuiGraphics graphics, AnimatedText text, int x, int y,
                                      float time, float elapsedSinceStart) {
        Font font = Minecraft.getInstance().font;
        // Resolve once per frame so a language/component cannot change halfway through a draw.
        String sourceText = text.text();
        float cursorX = x;
        int length = sourceText.codePointCount(0, sourceText.length());
        int visible = visibleCodePointCount(length, text.revealDelayTicks(), text.revealStartTicks(), elapsedSinceStart);
        int index = 0;
        for (int offset = 0; offset < sourceText.length();) {
            int next = sourceText.offsetByCodePoints(offset, 1);
            String glyph = sourceText.substring(offset, next);
            if (text.scrambleTicks() >= 0) glyph = scrambleGlyph(text, glyph, index, length, elapsedSinceStart);
            if (index >= visible) break;
            float yOffset = 0.0f;
            float xOffset = 0.0f;
            for (PositionEffect effect : text.positionEffects()) {
                float effectTime = (effect instanceof DropInEffect || effect instanceof ImpactSlamEffect) ? elapsedSinceStart : time;
                yOffset += effect.yOffset(index, effectTime);
                xOffset += effect.xOffset(index, effectTime);
            }
            int color = text.baseColor();
            for (ColorEffect effect : text.colorEffects()) color = effect.color(index, length, time, color);
            for (AnimatedText.RangeStyle style : text.rangeStyles()) {
                if (!style.range().contains(index)) continue;
                for (PositionEffect effect : style.positions()) {
                    yOffset += effect.yOffset(index - style.range().start(), time);
                    xOffset += effect.xOffset(index - style.range().start(), time);
                }
                for (ColorEffect effect : style.colors()) {
                    int localLength = style.range().end() - style.range().start();
                    color = effect.color(index - style.range().start(), localLength, time, color);
                }
            }
            float drawX = cursorX;
            float drawY = y;
            if (text.circleRadius() != 0.0f) {
                double angle = text.circleStartAngle() + (Math.PI * 2.0 * index / Math.max(1, length));
                drawX = x + (float) Math.cos(angle) * text.circleRadius() - font.width(glyph) * .5f;
                drawY = y + (float) Math.sin(angle) * text.circleRadius() - font.lineHeight * .5f;
            }
            float centerX = drawX + font.width(glyph) * 0.5f;
            float centerY = drawY + font.lineHeight * 0.5f;
            float totalRotation = text.rotationDegrees();
            for (RotationEffect effect : text.rotationEffects()) {
                totalRotation += effect.rotationDegrees(index, time);
            }
            float scaleX = 1.0f;
            float scaleY = 1.0f;
            for (ScaleEffect effect : text.scaleEffects()) {
                float effectTime = effect instanceof ImpactSlamEffect ? elapsedSinceStart : time;
                scaleX *= effect.scaleX(index, effectTime);
                scaleY *= effect.scaleY(index, effectTime);
            }
            for (GhostAfterimageEffect trail : text.afterimageEffects()) {
                for (int k = trail.trailCount(); k >= 1; k--) {
                    float trailTime = Math.max(0.0f, time - k * trail.trailDelaySeconds());
                    float tx = trail.xOffset(index, trailTime);
                    float ty = trail.yOffset(index, trailTime);
                    int alpha = Math.max(24, Math.round(130.0f / (k + 0.5f)));
                    int trailColor = (color & 0x00FFFFFF) | (alpha << 24);
                    graphics.pose().pushPose();
                    graphics.pose().translate(tx, ty, 0.0f);
                    graphics.drawString(font, glyph, (int) drawX, (int) drawY, trailColor, false);
                    graphics.pose().popPose();
                }
            }
            graphics.pose().pushPose();
            graphics.pose().translate(xOffset, yOffset, 0.0f);
            graphics.pose().translate(centerX, centerY, 0.0f);
            if (totalRotation != 0.0f) graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(totalRotation));
            if (scaleX != 1.0f || scaleY != 1.0f) graphics.pose().scale(scaleX, scaleY, 1.0f);
            graphics.pose().translate(-centerX, -centerY, 0.0f);
            drawDecorations(graphics, font, glyph, (int) drawX, (int) drawY, color, text, index, length, time);
            graphics.pose().popPose();
            cursorX += font.width(glyph);
            offset = next;
            index++;
        }
    }

    /** Calculates the visible Unicode code points for the typewriter effect. */
    static int visibleCodePointCount(int length, int delayTicks, int startDelayTicks, float timeSeconds) {
        if (length <= 0) return 0;
        if (delayTicks < 0 || delayTicks == 0) return length;

        double elapsedTicks = (double) timeSeconds * 20.0d;
        if (!Double.isFinite(elapsedTicks) || elapsedTicks < startDelayTicks) return 0;

        double revealed = Math.floor((elapsedTicks - startDelayTicks) / delayTicks) + 1.0d;
        if (revealed >= length) return length;
        return (int) Math.max(0.0d, revealed);
    }

    static String scrambleGlyph(AnimatedText text, String original, int index, int length, float time) {
        if (text.scrambleTicks() == 0) return original;
        float progress = Math.max(0.0f, Math.min(1.0f, time * 20.0f / text.scrambleTicks()));
        int resolved = (int) Math.floor(progress * length);
        if (index < resolved) return original;
        String chars = text.scrambleCharacters();
        long seed = (long) Math.floor(time * 12.0f) * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L;
        return String.valueOf(chars.charAt((int) ((seed >>> 32) & 0x7fffffff) % chars.length()));
    }

    private static void drawDecorations(GuiGraphics graphics, Font font, String glyph, int x, int y,
                                        int color, AnimatedText text, int index, int length, float time) {
        if (text.glowRadius() > 0) {
            drawGlowPass(graphics, font, glyph, x, y, text.glowColor(), text.glowRadius());
        }
        for (GlowEffect glowEffect : text.glowEffects()) {
            int gColor = glowEffect.glowColor(index, length, time, text.glowColor());
            int gRadius = glowEffect.glowRadius(index, time, text.glowRadius());
            if (gRadius > 0 && ((gColor >>> 24) & 0xFF) > 0) {
                drawGlowPass(graphics, font, glyph, x, y, gColor, gRadius);
            }
        }
        if (text.outlineRadius() > 0) {
            drawOutlinePass(graphics, font, glyph, x, y, text.outlineColor(), text.outlineRadius());
        }
        for (OutlineEffect outlineEffect : text.outlineEffects()) {
            int oColor = outlineEffect.outlineColor(index, length, time, text.outlineColor());
            int oRadius = outlineEffect.outlineRadius(index, time, text.outlineRadius());
            if (oRadius > 0 && ((oColor >>> 24) & 0xFF) > 0) {
                drawOutlinePass(graphics, font, glyph, x, y, oColor, oRadius);
            }
        }
        graphics.drawString(font, glyph, x, y, color, false);
    }

    private static void drawOutlinePass(GuiGraphics graphics, Font font, String glyph, int x, int y, int outlineColor, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                if (dx != 0 || dy != 0) graphics.drawString(font, glyph, x + dx, y + dy, outlineColor, false);
            }
        }
    }

    private static void drawGlowPass(GuiGraphics graphics, Font font, String glyph, int x, int y, int glowColor, int glowRadius) {
        for (int r = glowRadius; r >= 1; r--) {
            int alpha = ((glowColor >>> 24) & 0xFF) / Math.max(1, r);
            int glow = (glowColor & 0x00FFFFFF) | (alpha << 24);
            graphics.drawString(font, glyph, x - r, y, glow, false);
            graphics.drawString(font, glyph, x + r, y, glow, false);
            graphics.drawString(font, glyph, x, y - r, glow, false);
            graphics.drawString(font, glyph, x, y + r, glow, false);
        }
    }
}
