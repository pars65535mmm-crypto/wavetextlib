package com.tyami.watelib.animation;
import net.minecraft.world.entity.player.Player;
import java.util.Map; import java.util.UUID; import java.util.concurrent.ConcurrentHashMap;
/** Thread-safe registry of animations currently requested for players. */
public final class PlayerAnimationController {
    private static final Map<UUID, Playback> PLAYBACKS = new ConcurrentHashMap<>(); private PlayerAnimationController() {}
    public static void play(Player player, AnimationClip clip) {
        if (player == null) return;
        if (player.level().isClientSide) play(player.getUUID(), clip);
        else {
            String id = AnimationRegistry.idOf(clip);
            if (id == null) throw new IllegalArgumentException("The clip must be registered before synchronized playback");
            AnimationNetwork.broadcast(player, id);
        }
    }
    public static void play(UUID playerId, AnimationClip clip) { if (playerId == null || clip == null) throw new IllegalArgumentException("playerId and clip are required"); PLAYBACKS.put(playerId, new Playback(clip)); }
    public static void stop(Player player) { if (player != null) stop(player.getUUID()); } public static void stop(UUID playerId) { if (playerId != null) PLAYBACKS.remove(playerId); }
    public static boolean isPlaying(UUID playerId) { return playerId != null && PLAYBACKS.containsKey(playerId); }
    public static void tick() { PLAYBACKS.forEach((id, playback) -> { if (!playback.clip.loop() && playback.time >= playback.clip.length()) PLAYBACKS.remove(id); else playback.time++; }); }
    public static AnimationTransform sample(UUID playerId, AnimationPart part, float partialTick) { Playback p = playerId == null ? null : PLAYBACKS.get(playerId); return p == null ? AnimationTransform.IDENTITY : p.clip.sample(part, p.time + partialTick); }
    private static final class Playback { private final AnimationClip clip; private float time; private Playback(AnimationClip clip) { this.clip = clip; } }
}
