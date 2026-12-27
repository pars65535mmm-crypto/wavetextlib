package com.tyami.watelib;

import com.tyami.watelib.item.ModItems;
import com.tyami.watelib.animation.AnimationNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Client-side entry point for waveTextLib. Author: tyamizumoti. */
@Mod(WaveTextLib.MOD_ID)
public final class WaveTextLib {
    public static final String MOD_ID = "watelib";

    public WaveTextLib() {
        this(FMLJavaModLoadingContext.get());
    }

    public WaveTextLib(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        AnimationNetwork.register();
        ModItems.register(modEventBus);
        modEventBus.addListener(ModItems::addCreativeTabContents);
    }
}
