package com.tyami.watelib.client;

import com.tyami.watelib.text.AnimatedText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.util.Collections;
import java.util.List;

/**
 * Utility for rendering animated tooltips with exact vanilla placement and cursor collision avoidance.
 */
public final class WaveTooltipRenderer {
    private WaveTooltipRenderer() {}

    /**
     * Calculates tooltip (x, y) coordinates identical to vanilla Minecraft's DefaultTooltipPositioner,
     * ensuring that the cursor never overlaps with the tooltip text.
     */
    public static Vector2i calculateTooltipPosition(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) {
        ClientTooltipPositioner positioner = DefaultTooltipPositioner.INSTANCE;
        Vector2ic pos = positioner.positionTooltip(screenWidth, screenHeight, mouseX, mouseY, tooltipWidth, tooltipHeight);
        return new Vector2i(pos.x(), Math.max(4, pos.y()));
    }

    /**
     * Convenience method to render an animated title with optional additional components at vanilla tooltip coordinates.
     */
    public static void renderTooltip(GuiGraphics graphics, Font font, AnimatedText animatedTitle, List<Component> lines, int mouseX, int mouseY, float time) {
        if (animatedTitle == null) return;
        List<Component> extraLines = lines == null ? Collections.emptyList() : lines;

        int titleWidth = animatedTitle.getWidth(font);
        int maxTextWidth = titleWidth;
        for (Component c : extraLines) {
            int w = font.width(c);
            if (w > maxTextWidth) maxTextWidth = w;
        }

        int lineHeight = font.lineHeight; // 9
        int totalHeight = lineHeight;
        if (!extraLines.isEmpty()) {
            totalHeight += 2 + extraLines.size() * (lineHeight + 2);
        }

        Vector2i pos = calculateTooltipPosition(graphics.guiWidth(), graphics.guiHeight(), mouseX, mouseY, maxTextWidth, totalHeight);
        int x = pos.x;
        int y = pos.y;

        // Render standard vanilla tooltip background at Z = 400
        TooltipRenderUtil.renderTooltipBackground(graphics, x, y, maxTextWidth, totalHeight, 400);

        // Draw text atop background
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, 400.0f);

        // Render animated title
        animatedTitle.render(graphics, x, y, time);

        // Render remaining lines
        int currentY = y + lineHeight + 2;
        for (Component line : extraLines) {
            graphics.drawString(font, line, x, currentY, 0xFFAAAAAA, true);
            currentY += lineHeight + 2;
        }

        graphics.pose().popPose();
    }
}
