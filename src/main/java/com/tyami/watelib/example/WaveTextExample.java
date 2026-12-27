package com.tyami.watelib.example;

import com.tyami.watelib.text.AnimatedText;
import net.minecraft.client.gui.GuiGraphics;

/** Copyable GUI example; a consuming screen can call render(...) from its render method. */
public final class WaveTextExample {
    private WaveTextExample() {}

    public static final AnimatedText MYTHIC = AnimatedText.of("MYTHIC")
            .wave(3.0f, 0.10f, 0.50f)
            .gradient(0x00FFFF, 0xFF00FF)
            .gradientSpeed(0.05f)
            .gradientPhase(0.50f);

    public static void render(GuiGraphics guiGraphics, int x, int y, float time) {
        MYTHIC.render(guiGraphics, x, y, time);
    }
}
