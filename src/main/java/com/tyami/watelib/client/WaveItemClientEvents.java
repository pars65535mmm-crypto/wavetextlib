package com.tyami.watelib.client;

import com.tyami.watelib.item.IAnimatedItemVisual;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Applies optional item motion only to opted-in items; vanilla item rendering stays untouched. */
@Mod.EventBusSubscriber(modid = "watelib", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WaveItemClientEvents {
    private WaveItemClientEvents() {}
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (!(event.getItemStack().getItem() instanceof IAnimatedItemVisual item)) return;
        float time = (Minecraft.getInstance().level == null ? Minecraft.getInstance().gui.getGuiTicks() : Minecraft.getInstance().level.getGameTime()) / 20.0f;
        AnimatedItemRenderer.applyHandTransform(event.getPoseStack(), item.createVisual(event.getItemStack()), time);
    }
}
