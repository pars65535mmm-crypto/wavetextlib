package com.tyami.watelib.client;

import com.tyami.watelib.WaveTextRegistry;
import com.tyami.watelib.text.AnimatedText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector2ic;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Client event subscriber ensuring reliable, stateless animated rendering for tooltips and hotbar HUD.
 * Fully addresses rapid slot-switching glitches and mouse cursor overlap.
 */
@Mod.EventBusSubscriber(modid = "watelib", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WaveTextClientEvents {
    private static final Field TOOL_HIGHLIGHT_TIMER_FIELD;
    private static final Map<ItemStack, Map<String, Float>> ANIMATION_STARTS = new WeakHashMap<>();

    static {
        Field f = null;
        try {
            f = Gui.class.getDeclaredField("toolHighlightTimer");
            f.setAccessible(true);
        } catch (NoSuchFieldException e) {
            try {
                // SRG name fallback for obfuscated production environment
                f = Gui.class.getDeclaredField("f_92985_");
                f.setAccessible(true);
            } catch (Throwable ignored) {}
        }
        TOOL_HIGHLIGHT_TIMER_FIELD = f;
    }

    private WaveTextClientEvents() {}

    private static int getToolHighlightTimer(Gui gui) {
        if (TOOL_HIGHLIGHT_TIMER_FIELD != null) {
            try {
                return TOOL_HIGHLIGHT_TIMER_FIELD.getInt(gui);
            } catch (Throwable ignored) {}
        }
        return 40;
    }

    private static float getAnimationTime() {
        Minecraft mc = Minecraft.getInstance();
        return (mc.level == null ? mc.gui.getGuiTicks() : mc.level.getGameTime()) / 20.0f;
    }

    /** Entrance effects must start when this stack/text is first shown, not at world time zero. */
    private static float elapsedSinceFirstRender(ItemStack stack, String slot, AnimatedText text, float now) {
        String key = slot + "\u0000" + text.text();
        synchronized (ANIMATION_STARTS) {
            Map<String, Float> starts = ANIMATION_STARTS.computeIfAbsent(stack, ignored -> new HashMap<>());
            float start = starts.computeIfAbsent(key, ignored -> now);
            if (now < start) {
                starts.put(key, now);
                start = now;
            }
            return Math.max(0.0f, now - start);
        }
    }

    @SubscribeEvent
    public static void onRenderTooltipPre(RenderTooltipEvent.Pre event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) return;

        AnimatedText animatedTitle = WaveTextRegistry.getAnimatedTooltip(stack, 0);
        if (animatedTitle == null) animatedTitle = WaveTextRegistry.getAnimatedName(stack);
        if (animatedTitle == null) return;

        // Cancel vanilla tooltip drawing to prevent duplicate text
        event.setCanceled(true);

        GuiGraphics graphics = event.getGraphics();
        Font font = event.getFont();
        List<ClientTooltipComponent> components = event.getComponents();
        float time = getAnimationTime();

        // 1. Calculate dimensions accurately
        int titleWidth = animatedTitle.getWidth(font);
        int maxWidth = titleWidth;
        int totalHeight = components.isEmpty() ? 9 : (components.size() == 1 ? -2 : 0);

        for (int i = 0; i < components.size(); i++) {
            ClientTooltipComponent comp = components.get(i);
            if (i > 0) { // Line 1 is the animated title
                int w = comp.getWidth(font);
                AnimatedText animatedLine = WaveTextRegistry.getAnimatedTooltip(stack, i);
                if (animatedLine != null) w = animatedLine.getWidth(font);
                if (w > maxWidth) maxWidth = w;
            }
            totalHeight += comp.getHeight();
        }
        if (components.isEmpty()) totalHeight = 9;

        // 2. Calculate position using vanilla positioner (strictly prevents cursor overlap)
        ClientTooltipPositioner positioner = event.getTooltipPositioner();
        if (positioner == null) positioner = DefaultTooltipPositioner.INSTANCE;

        Vector2ic pos = positioner.positionTooltip(event.getScreenWidth(), event.getScreenHeight(), event.getX(), event.getY(), maxWidth, totalHeight);
        int x = pos.x();
        int y = Math.max(4, pos.y());

        // 3. Render vanilla standard background at Z=400
        TooltipRenderUtil.renderTooltipBackground(graphics, x, y, maxWidth, totalHeight, 400);

        // 4. Render text and icons
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, 400.0f);

        // Render animated title
        float titleElapsed = elapsedSinceFirstRender(stack, "tooltip-title", animatedTitle, time);
        animatedTitle.render(graphics, x, y, time, titleElapsed);

        // Render remaining components (subsequent lines)
        int currentY = y + (components.isEmpty() ? 9 : components.get(0).getHeight()) + (components.size() > 1 ? 2 : 0);
        for (int i = 1; i < components.size(); i++) {
            ClientTooltipComponent comp = components.get(i);
            AnimatedText animatedLine = WaveTextRegistry.getAnimatedTooltip(stack, i);
            if (animatedLine != null) {
                float lineElapsed = elapsedSinceFirstRender(stack, "tooltip-line-" + i, animatedLine, time);
                animatedLine.render(graphics, x, currentY, time, lineElapsed);
            } else {
                comp.renderText(font, x, currentY, graphics.pose().last().pose(), graphics.bufferSource());
                graphics.flush();
                comp.renderImage(font, x, currentY, graphics);
            }
            currentY += comp.getHeight();
        }

        graphics.pose().popPose();
    }

    @SubscribeEvent
    public static void onRenderGuiOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.ITEM_NAME.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Evaluate item immediately each frame (stateless & synchronous)
        ItemStack mainHand = mc.player.getMainHandItem();
        if (!WaveTextRegistry.hasAnimatedName(mainHand)) return;

        AnimatedText animatedName = WaveTextRegistry.getAnimatedName(mainHand);
        if (animatedName == null) return;

        // Follow vanilla toolHighlightTimer behavior
        int timer = getToolHighlightTimer(mc.gui);
        if (timer <= 0) return;

        // Cancel vanilla ITEM_NAME overlay
        event.setCanceled(true);

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = mc.font;
        float time = getAnimationTime();

        // Calculate vanilla coordinates
        int x = (graphics.guiWidth() - animatedName.getWidth(font)) / 2;
        int y = graphics.guiHeight() - 59;
        if (mc.gameMode != null && !mc.gameMode.canHurtPlayer()) {
            y += 14;
        }

        graphics.pose().pushPose();
        float nameElapsed = elapsedSinceFirstRender(mainHand, "item-name", animatedName, time);
        if (mainHand.getItem() == com.tyami.watelib.item.ModItems.DROP_STICK.get()) {
            System.out.println("DROPDBG id=" + System.identityHashCode(mainHand) + " time=" + time + " elapsed=" + nameElapsed + " text=" + animatedName.text());
        }
        animatedName.render(graphics, x, y, time, nameElapsed);
        graphics.pose().popPose();
    }
}
