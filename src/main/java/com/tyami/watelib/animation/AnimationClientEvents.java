package com.tyami.watelib.animation;
import net.minecraft.client.model.PlayerModel; import net.minecraft.client.model.geom.ModelPart; import net.minecraft.world.InteractionHand; import net.minecraft.world.entity.player.Player; import net.minecraftforge.api.distmarker.Dist; import net.minecraftforge.client.event.RenderHandEvent; import net.minecraftforge.client.event.RenderLivingEvent; import net.minecraftforge.client.event.RenderPlayerEvent; import net.minecraftforge.event.TickEvent; import net.minecraftforge.eventbus.api.SubscribeEvent; import net.minecraftforge.fml.common.Mod;
import java.util.IdentityHashMap; import java.util.Map;
/** Bridges the generic animation API to vanilla's player renderer. */
@Mod.EventBusSubscriber(modid = "watelib", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AnimationClientEvents {
    private static final Map<ModelPart, AnimationTransform> ORIGINALS = new IdentityHashMap<>(); private AnimationClientEvents() {}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) { if (event.phase == TickEvent.Phase.END) PlayerAnimationController.tick(); }
    @SubscribeEvent public static void beforePlayerRoot(RenderPlayerEvent.Pre event) {
        AnimationTransform body = PlayerAnimationController.sample(event.getEntity().getUUID(), AnimationPart.BODY, event.getPartialTick());
        event.getPoseStack().translate(body.x() / 16.0f, body.y() / 16.0f, body.z() / 16.0f);
        event.getPoseStack().mulPose(com.mojang.math.Axis.XP.rotation(body.xRot()));
        event.getPoseStack().mulPose(com.mojang.math.Axis.YP.rotation(body.yRot()));
        event.getPoseStack().mulPose(com.mojang.math.Axis.ZP.rotation(body.zRot()));
    }
    @SubscribeEvent public static void beforePlayer(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getRenderer().getModel() instanceof PlayerModel<?> model)) return;
        apply(model.head, PlayerAnimationController.sample(player.getUUID(), AnimationPart.HEAD, event.getPartialTick())); apply(model.hat, PlayerAnimationController.sample(player.getUUID(), AnimationPart.HAT, event.getPartialTick())); apply(model.body, PlayerAnimationController.sample(player.getUUID(), AnimationPart.BODY, event.getPartialTick())); apply(model.rightArm, PlayerAnimationController.sample(player.getUUID(), AnimationPart.RIGHT_ARM, event.getPartialTick())); apply(model.leftArm, PlayerAnimationController.sample(player.getUUID(), AnimationPart.LEFT_ARM, event.getPartialTick())); apply(model.rightLeg, PlayerAnimationController.sample(player.getUUID(), AnimationPart.RIGHT_LEG, event.getPartialTick())); apply(model.leftLeg, PlayerAnimationController.sample(player.getUUID(), AnimationPart.LEFT_LEG, event.getPartialTick()));
    }
    @SubscribeEvent public static void afterPlayer(RenderLivingEvent.Post<?, ?> event) { if (event.getEntity() instanceof Player) { ORIGINALS.forEach(AnimationClientEvents::set); ORIGINALS.clear(); } }
    private static void apply(ModelPart part, AnimationTransform t) { if (part == null) return; ORIGINALS.put(part, new AnimationTransform(part.x, part.y, part.z, part.xRot, part.yRot, part.zRot)); set(part, new AnimationTransform(part.x + t.x(), part.y + t.y(), part.z + t.z(), part.xRot + t.xRot(), part.yRot + t.yRot(), part.zRot + t.zRot())); }
    private static void set(ModelPart part, AnimationTransform t) { part.x = t.x(); part.y = t.y(); part.z = t.z(); part.xRot = t.xRot(); part.yRot = t.yRot(); part.zRot = t.zRot(); }
    /** First-person held items and hands are rendered through RenderHandEvent. */
    @SubscribeEvent public static void beforeHand(RenderHandEvent event) {
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;
        AnimationPart part = event.getHand() == InteractionHand.MAIN_HAND ? AnimationPart.RIGHT_ARM : AnimationPart.LEFT_ARM;
        AnimationTransform t = PlayerAnimationController.sample(player.getUUID(), part, event.getPartialTick());
        event.getPoseStack().translate(t.x() / 16.0f, t.y() / 16.0f, t.z() / 16.0f);
        event.getPoseStack().mulPose(com.mojang.math.Axis.XP.rotation(t.xRot()));
        event.getPoseStack().mulPose(com.mojang.math.Axis.YP.rotation(t.yRot()));
        event.getPoseStack().mulPose(com.mojang.math.Axis.ZP.rotation(t.zRot()));
    }
}
