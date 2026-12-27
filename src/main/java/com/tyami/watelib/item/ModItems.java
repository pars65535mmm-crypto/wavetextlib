package com.tyami.watelib.item;

import com.tyami.watelib.WaveTextLib;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WaveTextLib.MOD_ID);

    public static final RegistryObject<Item> PROTOTYPE_STICK = ITEMS.register("prototype_stick",
            () -> new PrototypeStickItem(new Item.Properties()));
    public static final RegistryObject<Item> KATANA_TEST = ITEMS.register("katana_test",
            () -> new KatanaTestItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SHAKE_STICK = demo("shake_stick", FeatureStickItem.Demo.SHAKE);
    public static final RegistryObject<Item> WOBBLE_STICK = demo("wobble_stick", FeatureStickItem.Demo.WOBBLE);
    public static final RegistryObject<Item> RIPPLE_STICK = demo("ripple_stick", FeatureStickItem.Demo.RIPPLE);
    public static final RegistryObject<Item> OUTLINE_STICK = demo("outline_stick", FeatureStickItem.Demo.OUTLINE);
    public static final RegistryObject<Item> SPARKLE_STICK = demo("sparkle_stick", FeatureStickItem.Demo.SPARKLE);
    public static final RegistryObject<Item> DROP_STICK = demo("drop_stick", FeatureStickItem.Demo.DROP);
    public static final RegistryObject<Item> RAINBOW_STICK = demo("rainbow_stick", FeatureStickItem.Demo.RAINBOW);
    public static final RegistryObject<Item> CIRCLE_STICK = demo("circle_stick", FeatureStickItem.Demo.CIRCLE);
    public static final RegistryObject<Item> SCRAMBLE_STICK = demo("scramble_stick", FeatureStickItem.Demo.SCRAMBLE);
    public static final RegistryObject<Item> COMBO_STICK = demo("combo_stick", FeatureStickItem.Demo.COMBO);

    // 1.0.7 new effect test sticks
    public static final RegistryObject<Item> BOUNCE_STICK = demo("bounce_stick", FeatureStickItem.Demo.BOUNCE);
    public static final RegistryObject<Item> ORBIT_STICK = demo("orbit_stick", FeatureStickItem.Demo.ORBIT);
    public static final RegistryObject<Item> PENDULUM_STICK = demo("pendulum_stick", FeatureStickItem.Demo.PENDULUM);
    public static final RegistryObject<Item> PULSE_STICK = demo("pulse_stick", FeatureStickItem.Demo.PULSE);
    public static final RegistryObject<Item> TREMBLE_STICK = demo("tremble_stick", FeatureStickItem.Demo.TREMBLE);
    public static final RegistryObject<Item> FLOAT_STICK = demo("float_stick", FeatureStickItem.Demo.FLOAT);
    public static final RegistryObject<Item> PULSE_GLOW_STICK = demo("pulse_glow_stick", FeatureStickItem.Demo.PULSE_GLOW);
    public static final RegistryObject<Item> SHIMMER_STICK = demo("shimmer_stick", FeatureStickItem.Demo.SHIMMER);
    public static final RegistryObject<Item> NEON_STICK = demo("neon_stick", FeatureStickItem.Demo.NEON);
    public static final RegistryObject<Item> FIRE_STICK = demo("fire_stick", FeatureStickItem.Demo.FIRE);
    public static final RegistryObject<Item> AURORA_STICK = demo("aurora_stick", FeatureStickItem.Demo.AURORA);
    public static final RegistryObject<Item> BREATHE_STICK = demo("breathe_stick", FeatureStickItem.Demo.BREATHE);
    public static final RegistryObject<Item> INLINE_TAG_STICK = ITEMS.register("inline_tag_stick",
            () -> new InlineTagStickItem(new Item.Properties()));

    // 1.0.7 second wave new effect test sticks
    public static final RegistryObject<Item> SPRING_STICK = demo("spring_stick", FeatureStickItem.Demo.SPRING);
    public static final RegistryObject<Item> HELIX_STICK = demo("helix_stick", FeatureStickItem.Demo.HELIX);
    public static final RegistryObject<Item> HEARTBEAT_STICK = demo("heartbeat_stick", FeatureStickItem.Demo.HEARTBEAT);
    public static final RegistryObject<Item> SLAM_STICK = demo("slam_stick", FeatureStickItem.Demo.SLAM);
    public static final RegistryObject<Item> TWIST_STICK = demo("twist_stick", FeatureStickItem.Demo.TWIST);
    public static final RegistryObject<Item> ELECTRIC_STICK = demo("electric_stick", FeatureStickItem.Demo.ELECTRIC);
    public static final RegistryObject<Item> PRISM_OUTLINE_STICK = demo("prism_outline_stick", FeatureStickItem.Demo.PRISM_OUTLINE);
    public static final RegistryObject<Item> CYBER_STICK = demo("cyber_stick", FeatureStickItem.Demo.CYBER);
    public static final RegistryObject<Item> METALLIC_STICK = demo("metallic_stick", FeatureStickItem.Demo.METALLIC);
    public static final RegistryObject<Item> GHOST_STICK = demo("ghost_stick", FeatureStickItem.Demo.GHOST);

    // 1.0.7 custom shader test stick
    public static final RegistryObject<Item> SHADER_STICK = ITEMS.register("shader_stick",
            () -> new ShaderStickItem(new Item.Properties()));

    private static RegistryObject<Item> demo(String id, FeatureStickItem.Demo demo) {
        return ITEMS.register(id, () -> new FeatureStickItem(new Item.Properties(), demo));
    }

    private ModItems() {}

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(PROTOTYPE_STICK);
            event.accept(KATANA_TEST);
            event.accept(SHAKE_STICK); event.accept(WOBBLE_STICK); event.accept(RIPPLE_STICK);
            event.accept(OUTLINE_STICK); event.accept(SPARKLE_STICK); event.accept(DROP_STICK);
            event.accept(RAINBOW_STICK); event.accept(CIRCLE_STICK); event.accept(SCRAMBLE_STICK); event.accept(COMBO_STICK);
            event.accept(BOUNCE_STICK); event.accept(ORBIT_STICK); event.accept(PENDULUM_STICK); event.accept(PULSE_STICK);
            event.accept(TREMBLE_STICK); event.accept(FLOAT_STICK); event.accept(PULSE_GLOW_STICK); event.accept(SHIMMER_STICK);
            event.accept(NEON_STICK); event.accept(FIRE_STICK); event.accept(AURORA_STICK); event.accept(BREATHE_STICK);
            event.accept(INLINE_TAG_STICK);
            event.accept(SPRING_STICK); event.accept(HELIX_STICK); event.accept(HEARTBEAT_STICK); event.accept(SLAM_STICK);
            event.accept(TWIST_STICK); event.accept(ELECTRIC_STICK); event.accept(PRISM_OUTLINE_STICK); event.accept(CYBER_STICK);
            event.accept(METALLIC_STICK); event.accept(GHOST_STICK);
            event.accept(SHADER_STICK);
        }
    }
}
