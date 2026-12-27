package com.tyami.watelib.animation;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.UUID;
import java.util.function.Supplier;

/** Server-authoritative animation synchronization for multiplayer. */
public final class AnimationNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new net.minecraft.resources.ResourceLocation("watelib", "animation"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int nextMessageId;

    private AnimationNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(nextMessageId++, PlayPacket.class, PlayPacket::encode, PlayPacket::decode, PlayPacket::handle);
    }

    /** Broadcasts a registered animation to every client, including the sender. Server side only. */
    public static void broadcast(Player player, String animationId) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (AnimationRegistry.get(animationId) == null) throw new IllegalArgumentException("Unknown animation: " + animationId);
        CHANNEL.send(PacketDistributor.ALL.noArg(), new PlayPacket(serverPlayer.getUUID(), animationId));
    }

    private record PlayPacket(UUID playerId, String animationId) {
        private static void encode(PlayPacket packet, FriendlyByteBuf buffer) { buffer.writeUUID(packet.playerId); buffer.writeUtf(packet.animationId, 128); }
        private static PlayPacket decode(FriendlyByteBuf buffer) { return new PlayPacket(buffer.readUUID(), buffer.readUtf(128)); }
        private static void handle(PlayPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                AnimationClip clip = AnimationRegistry.get(packet.animationId);
                if (clip != null) PlayerAnimationController.play(packet.playerId, clip);
            });
            context.setPacketHandled(true);
        }
    }
}
