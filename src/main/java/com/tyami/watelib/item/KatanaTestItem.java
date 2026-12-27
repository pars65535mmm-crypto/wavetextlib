package com.tyami.watelib.item;

import com.tyami.watelib.animation.AnimationClip;
import com.tyami.watelib.animation.AnimationEasing;
import com.tyami.watelib.animation.AnimationPart;
import com.tyami.watelib.animation.AnimationRegistry;
import com.tyami.watelib.animation.PlayerAnimationController;
import com.tyami.watelib.animation.AnimationTransform;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Test item for the player animation API. It intentionally uses the vanilla stick appearance. */
@Mod.EventBusSubscriber(modid = "watelib", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KatanaTestItem extends Item {
    private static final Map<UUID, Integer> RUSHING_PLAYERS = new ConcurrentHashMap<>();

    public static final AnimationClip SLASH = AnimationClip.builder(40)
            .keyframe(AnimationPart.BODY, 0, AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.BODY, 10,
                    new AnimationTransform(0, -1, 0, (float) Math.toRadians(-12), (float) Math.toRadians(90), (float) Math.toRadians(20)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.BODY, 20,
                    new AnimationTransform(0, 0, 0, 0, (float) Math.toRadians(180), (float) Math.toRadians(-35)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.BODY, 30,
                    new AnimationTransform(0, 1, 0, (float) Math.toRadians(15), (float) Math.toRadians(270), (float) Math.toRadians(30)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.BODY, 40,
                    new AnimationTransform(0, 0, 0, 0, (float) Math.toRadians(360), 0),
                    AnimationEasing.EASE_OUT)
            .keyframe(AnimationPart.RIGHT_ARM, 0,
                    AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.RIGHT_ARM, 5,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(-130), (float) Math.toRadians(-80), (float) Math.toRadians(100)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.RIGHT_ARM, 12,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(165), (float) Math.toRadians(70), (float) Math.toRadians(-130)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.RIGHT_ARM, 20,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(-80), (float) Math.toRadians(120), (float) Math.toRadians(180)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.RIGHT_ARM, 28,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(140), (float) Math.toRadians(-90), (float) Math.toRadians(-160)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.RIGHT_ARM, 36,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(-170), (float) Math.toRadians(45), (float) Math.toRadians(90)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.RIGHT_ARM, 40, AnimationTransform.IDENTITY, AnimationEasing.EASE_OUT)
            .keyframe(AnimationPart.LEFT_ARM, 0, AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.LEFT_ARM, 8,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(120), (float) Math.toRadians(60), (float) Math.toRadians(-90)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.LEFT_ARM, 16,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(-150), (float) Math.toRadians(-70), (float) Math.toRadians(140)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.LEFT_ARM, 24,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(95), (float) Math.toRadians(115), (float) Math.toRadians(170)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.LEFT_ARM, 32,
                    new AnimationTransform(0, 0, 0, (float) Math.toRadians(-135), (float) Math.toRadians(-45), (float) Math.toRadians(-150)),
                    AnimationEasing.LINEAR)
            .keyframe(AnimationPart.LEFT_ARM, 40, AnimationTransform.IDENTITY, AnimationEasing.EASE_OUT)
            .keyframe(AnimationPart.RIGHT_LEG, 0, AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.RIGHT_LEG, 20,
                    new AnimationTransform(0, 2, 0, (float) Math.toRadians(35), 0, (float) Math.toRadians(-25)))
            .keyframe(AnimationPart.RIGHT_LEG, 40, AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.LEFT_LEG, 0, AnimationTransform.IDENTITY)
            .keyframe(AnimationPart.LEFT_LEG, 20,
                    new AnimationTransform(0, -2, 0, (float) Math.toRadians(-35), 0, (float) Math.toRadians(25)))
            .keyframe(AnimationPart.LEFT_LEG, 40, AnimationTransform.IDENTITY)
            .build();

    static {
        AnimationRegistry.register("katana_slash", SLASH);
    }

    public KatanaTestItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        PlayerAnimationController.play(player, SLASH);
        player.swing(hand, true);
        player.getCooldowns().addCooldown(this, 40);
        if (!level.isClientSide) {
            RUSHING_PLAYERS.put(player.getUUID(), 40);
            player.setOnGround(false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        for (Map.Entry<UUID, Integer> entry : RUSHING_PLAYERS.entrySet()) {
            UUID uuid = entry.getKey();
            int remaining = entry.getValue();
            ServerPlayerTarget target = find(server, uuid);
            if (target == null || remaining <= 0) {
                RUSHING_PLAYERS.remove(uuid, remaining);
                continue;
            }
            Vec3 look = target.player.getLookAngle();
            Vec3 velocity = new Vec3(look.x, Math.max(0.08, look.y * 0.55 + 0.08), look.z).normalize().scale(0.55);
            target.player.setDeltaMovement(velocity);
            target.player.hurtMarked = true;
            RUSHING_PLAYERS.replace(uuid, remaining, remaining - 1);
        }
    }

    private static ServerPlayerTarget find(MinecraftServer server, UUID uuid) {
        net.minecraft.server.level.ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        return player == null ? null : new ServerPlayerTarget(player);
    }

    private record ServerPlayerTarget(net.minecraft.server.level.ServerPlayer player) {}
}
