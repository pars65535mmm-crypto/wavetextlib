package com.tyami.watelib.text;

import com.tyami.watelib.effect.ColorEffect;
import com.tyami.watelib.effect.DropInEffect;
import com.tyami.watelib.effect.GhostAfterimageEffect;
import com.tyami.watelib.effect.GlowEffect;
import com.tyami.watelib.effect.ImpactSlamEffect;
import com.tyami.watelib.effect.OutlineEffect;
import com.tyami.watelib.effect.PositionEffect;
import com.tyami.watelib.effect.RotationEffect;
import com.tyami.watelib.effect.ScaleEffect;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders {@link InlineTagParser.ParsedText} directly via {@link Font#drawInBatch},
 * supporting GUI, BossBar, Books, Chat, Signs, NameTags, JEI, EMI, and any mod UI.
 */
public final class InlineAnimatedTextRenderer {
    private static final ThreadLocal<Boolean> RENDERING = ThreadLocal.withInitial(() -> false);
    private static final String SCRAMBLE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?";
    private static final int MAX_START_CACHE = 512;

    private static final Map<String, Long> START_TIMES = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > MAX_START_CACHE;
        }
    };

    private InlineAnimatedTextRenderer() {}

    public static boolean isRendering() {
        return Boolean.TRUE.equals(RENDERING.get());
    }

    public static int render(
            Font font,
            InlineTagParser.ParsedText parsed,
            float x,
            float y,
            int baseColor,
            boolean dropShadow,
            Matrix4f matrix,
            MultiBufferSource buffer,
            Font.DisplayMode displayMode,
            int backgroundColor,
            int packedLightCoords
    ) {
        List<InlineTagParser.Glyph> glyphs = parsed.glyphs();
        if (glyphs.isEmpty()) {
            return (int) x;
        }

        long nowMillis = Util.getMillis();
        float time = nowMillis / 1000.0f;
        float elapsedSinceStart = elapsedSeconds(parsed.plainText(), nowMillis);

        int alpha = (baseColor >>> 24) & 0xFF;
        if (alpha == 0) {
            // Vanilla Font treats alpha < 4 as opaque 0xFF when caller passes 0xRRGGBB
            alpha = 0xFF;
        }
        int normalizedBaseColor = (alpha << 24) | (baseColor & 0x00FFFFFF);

        boolean prev = RENDERING.get();
        RENDERING.set(true);
        try {
            int length = glyphs.size();
            float cursorX = x;

            for (int index = 0; index < length; index++) {
                InlineTagParser.Glyph glyph = glyphs.get(index);
                InlineTagParser.TagEffectSnapshot fx = glyph.effects();

                String glyphStr = glyph.asString();
                if (fx.typewriterDelayTicks() > 0) {
                    int visible = AnimatedTextRenderer.visibleCodePointCount(
                            length, fx.typewriterDelayTicks(), 0, elapsedSinceStart);
                    if (index >= visible) {
                        break;
                    }
                }
                if (fx.scrambleTicks() >= 0) {
                    glyphStr = scrambleGlyph(glyphStr, index, length, elapsedSinceStart, fx.scrambleTicks());
                }

                FormattedCharSequence widthSeq = asSingleCharSequence(glyphStr, glyph.style());
                float glyphWidth = font.width(widthSeq);

                float xOffset = 0.0f;
                float yOffset = 0.0f;
                for (PositionEffect effect : fx.positions()) {
                    float effectTime = (effect instanceof DropInEffect || effect instanceof ImpactSlamEffect) ? elapsedSinceStart : time;
                    xOffset += effect.xOffset(index, effectTime);
                    yOffset += effect.yOffset(index, effectTime);
                }

                float drawX = cursorX;
                float drawY = y;
                if (fx.circleRadius() != 0.0f) {
                    double angle = fx.circleStartAngle() + (Math.PI * 2.0 * index / Math.max(1, length));
                    drawX = x + (float) Math.cos(angle) * fx.circleRadius() - glyphWidth * 0.5f;
                    drawY = y + (float) Math.sin(angle) * fx.circleRadius() - font.lineHeight * 0.5f;
                }

                int color = normalizedBaseColor;
                TextColor styleColor = glyph.style().getColor();
                if (styleColor != null) {
                    color = (alpha << 24) | (styleColor.getValue() & 0x00FFFFFF);
                }
                boolean hasColorEffects = !fx.colors().isEmpty();
                for (ColorEffect effect : fx.colors()) {
                    color = effect.color(index, length, time, color);
                }

                float totalRotation = 0.0f;
                for (RotationEffect effect : fx.rotations()) {
                    totalRotation += effect.rotationDegrees(index, time);
                }
                float scaleX = 1.0f;
                float scaleY = 1.0f;
                for (ScaleEffect effect : fx.scales()) {
                    float effectTime = effect instanceof ImpactSlamEffect ? elapsedSinceStart : time;
                    scaleX *= effect.scaleX(index, effectTime);
                    scaleY *= effect.scaleY(index, effectTime);
                }

                Matrix4f drawMatrix = matrix;
                if (xOffset != 0.0f || yOffset != 0.0f || totalRotation != 0.0f || scaleX != 1.0f || scaleY != 1.0f) {
                    drawMatrix = new Matrix4f(matrix);
                    float centerX = drawX + glyphWidth * 0.5f;
                    float centerY = drawY + font.lineHeight * 0.5f;
                    drawMatrix.translate(xOffset, yOffset, 0.0f);
                    if (totalRotation != 0.0f || scaleX != 1.0f || scaleY != 1.0f) {
                        drawMatrix.translate(centerX, centerY, 0.0f);
                        if (totalRotation != 0.0f) {
                            drawMatrix.rotateZ((float) Math.toRadians(totalRotation));
                        }
                        if (scaleX != 1.0f || scaleY != 1.0f) {
                            drawMatrix.scale(scaleX, scaleY, 1.0f);
                        }
                        drawMatrix.translate(-centerX, -centerY, 0.0f);
                    }
                }

                Style drawStyle = hasColorEffects ? glyph.style().withColor((TextColor) null) : glyph.style();
                FormattedCharSequence charSeq = asSingleCharSequence(glyphStr, drawStyle);

                // Afterimages (drawn behind main glyph)
                for (GhostAfterimageEffect trail : fx.afterimages()) {
                    for (int k = trail.trailCount(); k >= 1; k--) {
                        float trailTime = Math.max(0.0f, time - k * trail.trailDelaySeconds());
                        float tx = trail.xOffset(index, trailTime);
                        float ty = trail.yOffset(index, trailTime);
                        int tAlpha = Math.max(24, Math.round((alpha * 0.5f) / (k + 0.5f)));
                        int trailColor = (color & 0x00FFFFFF) | (tAlpha << 24);
                        Matrix4f trailMatrix = new Matrix4f(matrix).translate(tx, ty, 0.0f);
                        font.drawInBatch(charSeq, drawX, drawY, trailColor, false,
                                trailMatrix, buffer, displayMode, 0, packedLightCoords);
                    }
                }

                // Glow passes
                if (fx.glowRadius() > 0) {
                    drawGlow(font, charSeq, drawX, drawY, fx.glowColor(), fx.glowRadius(),
                            drawMatrix, buffer, displayMode, packedLightCoords);
                }
                for (GlowEffect glowEffect : fx.glows()) {
                    int gColor = glowEffect.glowColor(index, length, time, fx.glowColor());
                    int gRadius = glowEffect.glowRadius(index, time, fx.glowRadius());
                    if (gRadius > 0 && ((gColor >>> 24) & 0xFF) > 0) {
                        drawGlow(font, charSeq, drawX, drawY, gColor, gRadius,
                                drawMatrix, buffer, displayMode, packedLightCoords);
                    }
                }

                // Outline pass
                if (fx.outlineRadius() > 0) {
                    int outColor = applyAlpha(fx.outlineColor(), alpha);
                    drawOutline(font, charSeq, drawX, drawY, outColor, fx.outlineRadius(),
                            drawMatrix, buffer, displayMode, packedLightCoords);
                }
                for (OutlineEffect outlineEffect : fx.outlines()) {
                    int oColor = applyAlpha(outlineEffect.outlineColor(index, length, time, fx.outlineColor()), alpha);
                    int oRadius = outlineEffect.outlineRadius(index, time, fx.outlineRadius());
                    if (oRadius > 0 && ((oColor >>> 24) & 0xFF) > 0) {
                        drawOutline(font, charSeq, drawX, drawY, oColor, oRadius,
                                drawMatrix, buffer, displayMode, packedLightCoords);
                    }
                }

                // Main glyph
                font.drawInBatch(charSeq, drawX, drawY, color, dropShadow,
                        drawMatrix, buffer, displayMode, backgroundColor, packedLightCoords);

                cursorX += glyphWidth;
            }
            return (int) Math.ceil(cursorX);
        } finally {
            RENDERING.set(prev);
        }
    }

    private static void drawOutline(
            Font font,
            FormattedCharSequence charSeq,
            float x,
            float y,
            int outlineColor,
            int radius,
            Matrix4f matrix,
            MultiBufferSource buffer,
            Font.DisplayMode displayMode,
            int packedLightCoords
    ) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                if (dx != 0 || dy != 0) {
                    font.drawInBatch(charSeq, x + dx, y + dy, outlineColor, false,
                            matrix, buffer, displayMode, 0, packedLightCoords);
                }
            }
        }
    }

    private static void drawGlow(
            Font font,
            FormattedCharSequence charSeq,
            float x,
            float y,
            int glowColor,
            int glowRadius,
            Matrix4f matrix,
            MultiBufferSource buffer,
            Font.DisplayMode displayMode,
            int packedLightCoords
    ) {
        for (int r = glowRadius; r >= 1; r--) {
            int a = ((glowColor >>> 24) & 0xFF) / Math.max(1, r);
            if (a <= 0) continue;
            int glow = (glowColor & 0x00FFFFFF) | (a << 24);
            font.drawInBatch(charSeq, x - r, y, glow, false, matrix, buffer, displayMode, 0, packedLightCoords);
            font.drawInBatch(charSeq, x + r, y, glow, false, matrix, buffer, displayMode, 0, packedLightCoords);
            font.drawInBatch(charSeq, x, y - r, glow, false, matrix, buffer, displayMode, 0, packedLightCoords);
            font.drawInBatch(charSeq, x, y + r, glow, false, matrix, buffer, displayMode, 0, packedLightCoords);
        }
    }

    private static FormattedCharSequence asSingleCharSequence(String glyphStr, Style style) {
        return sink -> {
            int cp = glyphStr.codePointAt(0);
            return sink.accept(0, style, cp);
        };
    }

    private static int applyAlpha(int color, int outerAlpha) {
        int cAlpha = (color >>> 24) & 0xFF;
        if (cAlpha == 0) cAlpha = 0xFF;
        int combined = (cAlpha * outerAlpha) / 255;
        return (combined << 24) | (color & 0x00FFFFFF);
    }

    private static String scrambleGlyph(String original, int index, int length, float elapsed, int durationTicks) {
        if (durationTicks == 0) return original;
        float progress = Math.max(0.0f, Math.min(1.0f, elapsed * 20.0f / durationTicks));
        int resolved = (int) Math.floor(progress * length);
        if (index < resolved) return original;
        long seed = (long) Math.floor(elapsed * 12.0f) * 0x9E3779B97F4A7C15L + index * 0xBF58476D1CE4E5B9L;
        return String.valueOf(SCRAMBLE_CHARS.charAt((int) ((seed >>> 32) & 0x7fffffff) % SCRAMBLE_CHARS.length()));
    }

    private static float elapsedSeconds(String key, long nowMillis) {
        synchronized (START_TIMES) {
            Long start = START_TIMES.get(key);
            if (start == null) {
                START_TIMES.put(key, nowMillis);
                return 0.0f;
            }
            return Math.max(0.0f, (nowMillis - start) / 1000.0f);
        }
    }
}
