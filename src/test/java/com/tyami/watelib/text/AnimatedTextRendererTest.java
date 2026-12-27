package com.tyami.watelib.text;

import org.junit.jupiter.api.Test;

import com.tyami.watelib.effect.DropInEffect;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnimatedTextRendererTest {
    @Test
    void typewriterStartsWithFirstCharacterAndAdvancesByTicks() {
        assertEquals(1, AnimatedTextRenderer.visibleCodePointCount(5, 3, 0, 0.0f));
        assertEquals(1, AnimatedTextRenderer.visibleCodePointCount(5, 3, 0, 0.149f));
        assertEquals(2, AnimatedTextRenderer.visibleCodePointCount(5, 3, 0, 0.15f));
    }

    @Test
    void typewriterHonoursStartDelay() {
        assertEquals(0, AnimatedTextRenderer.visibleCodePointCount(5, 3, 10, 0.49f));
        assertEquals(1, AnimatedTextRenderer.visibleCodePointCount(5, 3, 10, 0.5f));
    }

    @Test
    void typewriterCountsUnicodeCodePointsAndClampsToTextLength() {
        assertEquals(2, AnimatedTextRenderer.visibleCodePointCount(2, 1, 0, 100.0f));
        assertEquals(0, AnimatedTextRenderer.visibleCodePointCount(2, 1, 0, Float.NaN));
    }

    @Test
    void entranceEffectsUseElapsedTimeRatherThanWorldAge() {
        DropInEffect drop = new DropInEffect(12.0f, 8.0f, 2.0f);
        assertEquals(-12.0f, drop.yOffset(0, 0.0f), 0.0001f);
        assertEquals(0.0f, drop.yOffset(0, 0.4f), 0.0001f);

        AnimatedText text = AnimatedText.of("ABC").scrambleResolve(40, "#");
        assertEquals("#", AnimatedTextRenderer.scrambleGlyph(text, "A", 0, 3, 0.0f));
        assertEquals("A", AnimatedTextRenderer.scrambleGlyph(text, "A", 0, 3, 2.0f));
    }
}
