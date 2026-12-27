package com.tyami.watelib.text;

import com.tyami.watelib.effect.BounceEffect;
import com.tyami.watelib.effect.DynamicGradientEffect;
import com.tyami.watelib.effect.RainbowCycleEffect;
import com.tyami.watelib.effect.WaveEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InlineTagParserTest {
    @Test
    void plainTextHasNoAnimationsAndPassesThroughUnchanged() {
        InlineTagParser.ParsedText parsed = InlineTagParser.parse("Hello World");
        assertFalse(parsed.hasAnimations());
        assertEquals("Hello World", parsed.plainText());
        assertEquals(11, parsed.glyphs().size());
        assertTrue(parsed.glyphs().get(0).effects().isEmpty());
    }

    @Test
    void wrappingWithSameTagTogglesEffectOnAndOff() {
        InlineTagParser.ParsedText parsed = InlineTagParser.parse("A§§wBC§§wD");
        assertTrue(parsed.hasAnimations());
        assertEquals("ABCD", parsed.plainText());
        assertEquals(4, parsed.glyphs().size());

        assertTrue(parsed.glyphs().get(0).effects().isEmpty());
        assertEquals(1, parsed.glyphs().get(1).effects().positions().size());
        assertInstanceOf(WaveEffect.class, parsed.glyphs().get(1).effects().positions().get(0));
        assertEquals(1, parsed.glyphs().get(2).effects().positions().size());
        assertTrue(parsed.glyphs().get(3).effects().isEmpty());
    }

    @Test
    void stackingMultipleTagsAndResettingWorks() {
        InlineTagParser.ParsedText parsed = InlineTagParser.parse("§§w§§nAB§§nC§§rD");
        assertEquals("ABCD", parsed.plainText());

        // A and B have both WaveEffect and RainbowCycleEffect
        assertEquals(1, parsed.glyphs().get(0).effects().positions().size());
        assertEquals(1, parsed.glyphs().get(0).effects().colors().size());
        assertInstanceOf(RainbowCycleEffect.class, parsed.glyphs().get(0).effects().colors().get(0));

        // C has only WaveEffect
        assertEquals(1, parsed.glyphs().get(2).effects().positions().size());
        assertEquals(0, parsed.glyphs().get(2).effects().colors().size());

        // D is reset
        assertTrue(parsed.glyphs().get(3).effects().isEmpty());
    }

    @Test
    void parametersAndHexColorsAreParsedCorrectly() {
        InlineTagParser.ParsedText parsed = InlineTagParser.parse("§§w[5.0,2.0]§§g[#FF0000,#0000FF]X§§/wY§§r");
        assertEquals("XY", parsed.plainText());

        WaveEffect wave = assertInstanceOf(WaveEffect.class, parsed.glyphs().get(0).effects().positions().get(0));
        assertEquals(5.0f, wave.amplitude(), 0.0001f);
        assertEquals(2.0f, wave.speed(), 0.0001f);

        DynamicGradientEffect grad = assertInstanceOf(DynamicGradientEffect.class, parsed.glyphs().get(0).effects().colors().get(0));
        assertEquals(0xFFFF0000, grad.colorA());
        assertEquals(0xFF0000FF, grad.colorB());

        // Y closed w via §§/w, still keeps gradient
        assertTrue(parsed.glyphs().get(1).effects().positions().isEmpty());
        assertEquals(1, parsed.glyphs().get(1).effects().colors().size());
    }

    @Test
    void vanillaFormattingCodesAndSequenceStylesArePreserved() {
        InlineTagParser.ParsedText parsed = InlineTagParser.parse("§c§§bHi§§r");
        assertEquals("Hi", parsed.plainText());
        assertEquals(ChatFormatting.RED.getColor(), parsed.glyphs().get(0).style().getColor().getValue());
        assertInstanceOf(BounceEffect.class, parsed.glyphs().get(0).effects().positions().get(0));

        FormattedCharSequence seq = sink -> {
            Style bold = Style.EMPTY.withBold(true);
            return sink.accept(0, bold, '§')
                    && sink.accept(1, bold, '§')
                    && sink.accept(2, bold, 'w')
                    && sink.accept(3, bold, 'Z')
                    && sink.accept(4, bold, '§')
                    && sink.accept(5, bold, '§')
                    && sink.accept(6, bold, 'w');
        };
        FormattedCharSequence stripped = InlineTagParser.stripTags(seq);
        StringBuilder out = new StringBuilder();
        stripped.accept((idx, style, cp) -> {
            assertTrue(style.isBold());
            out.appendCodePoint(cp);
            return true;
        });
        assertEquals("Z", out.toString());
    }

    @Test
    void allNewEffectTagsParseWithoutFallbackToLiteral() {
        String all = "§§b§§o§§v§§z§§m§§f§§e§§y§§a§§F§§A§§B§§S§§H§§P§§I§§T§§E§§O§§C§§M§§GX§§r";
        InlineTagParser.ParsedText parsed = InlineTagParser.parse(all);
        assertEquals("X", parsed.plainText());
        assertTrue(parsed.hasAnimations());
        assertFalse(parsed.glyphs().get(0).effects().isEmpty());
        assertEquals(1, parsed.glyphs().get(0).effects().outlines().size());
        assertEquals(1, parsed.glyphs().get(0).effects().afterimages().size());
    }
}
