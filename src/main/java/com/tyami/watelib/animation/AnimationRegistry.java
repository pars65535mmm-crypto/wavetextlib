package com.tyami.watelib.animation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Shared animation definitions. Both the server and every client register the same IDs. */
public final class AnimationRegistry {
    private static final Map<String, AnimationClip> CLIPS = new ConcurrentHashMap<>();

    private AnimationRegistry() {}

    public static void register(String id, AnimationClip clip) {
        if (id == null || id.isBlank() || clip == null) throw new IllegalArgumentException("id and clip are required");
        AnimationClip previous = CLIPS.putIfAbsent(id, clip);
        if (previous != null && previous != clip) throw new IllegalArgumentException("Animation ID is already registered: " + id);
    }

    public static AnimationClip get(String id) { return id == null ? null : CLIPS.get(id); }

    public static String idOf(AnimationClip clip) {
        if (clip == null) return null;
        return CLIPS.entrySet().stream().filter(entry -> entry.getValue() == clip).map(Map.Entry::getKey).findFirst().orElse(null);
    }
}
