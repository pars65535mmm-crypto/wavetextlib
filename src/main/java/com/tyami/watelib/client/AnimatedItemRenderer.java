package com.tyami.watelib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Client helpers for safe item animation in hand and GUI item slots. */
public final class AnimatedItemRenderer {
    private AnimatedItemRenderer() {}

    public record Visual(float sway, float shake, float wave, int outlineColor, int outlineRadius, float speed) {
        public static final Visual NONE = new Visual(0, 0, 0, 0, 0, 1);
        public boolean hasMotion() { return sway != 0 || shake != 0 || wave != 0; }
        public boolean hasOutline() { return outlineRadius > 0 && (outlineColor >>> 24) != 0; }
    }

    public static void applyHandTransform(PoseStack pose, Visual visual, float time) {
        if (visual == null || visual == Visual.NONE) return;
        float wave = (float) Math.sin(time * visual.speed) * visual.wave;
        float shakeX = visual.shake == 0 ? 0 : (float) Math.sin(time * visual.speed * 17) * visual.shake;
        float shakeY = visual.shake == 0 ? 0 : (float) Math.cos(time * visual.speed * 23) * visual.shake;
        pose.translate(shakeX, wave + shakeY, 0);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) Math.sin(time * visual.speed) * visual.sway));
    }

    /** Draws a simple pixel outline over a 16x16 GUI slot; callers can use this after renderItem. */
    public static void renderSlotOutline(GuiGraphics graphics, Visual visual, int x, int y) {
        if (visual == null || !visual.hasOutline()) return;
        int c = visual.outlineColor();
        int r = visual.outlineRadius();
        for (int i = 0; i < r; i++) {
            graphics.fill(x - i, y - i, x + 16 + i, y - i + 1, c);
            graphics.fill(x - i, y + 15 + i, x + 16 + i, y + 16 + i, c);
            graphics.fill(x - i, y - i, x - i + 1, y + 16 + i, c);
            graphics.fill(x + 15 + i, y - i, x + 16 + i, y + 16 + i, c);
        }
    }
}
