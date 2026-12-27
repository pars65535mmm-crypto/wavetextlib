package com.tyami.watelib.client;

import com.tyami.watelib.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "watelib", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DropDebugScratch {
    private static int ticks;
    private static boolean inserted;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        Minecraft mc = Minecraft.getInstance();
        if (!inserted && ticks > 80 && mc.player != null) {
            inserted = true;
            ItemStack stack = new ItemStack(ModItems.DROP_STICK.get());
            mc.player.getInventory().setItem(0, stack);
            mc.player.getInventory().selected = 0;
            System.out.println("DROPDBG inserted id=" + System.identityHashCode(stack));
        }
    }
}
