package com.tyami.watelib.animation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
/** Immutable keyframe animation. Time is expressed in ticks. */
public final class AnimationClip {
    public record Keyframe(float time, AnimationTransform transform, AnimationEasing easing) {}
    private final Map<AnimationPart, List<Keyframe>> tracks; private final float length; private final boolean loop;
    private AnimationClip(Map<AnimationPart, List<Keyframe>> tracks, float length, boolean loop) { this.tracks = tracks; this.length = Math.max(0.0f, length); this.loop = loop; }
    public static Builder builder(float lengthTicks) { return new Builder(lengthTicks); }
    public float length() { return length; } public boolean loop() { return loop; }
    public AnimationTransform sample(AnimationPart part, float timeTicks) {
        List<Keyframe> frames = tracks.get(part); if (frames == null || frames.isEmpty()) return AnimationTransform.IDENTITY;
        float time = loop && length > 0 ? timeTicks % length : Math.max(0, Math.min(length, timeTicks));
        if (time <= frames.get(0).time()) return frames.get(0).transform();
        for (int i = 1; i < frames.size(); i++) { Keyframe next = frames.get(i); if (time <= next.time()) { Keyframe previous = frames.get(i - 1); float span = next.time() - previous.time(); float t = span <= 0 ? 1 : (time - previous.time()) / span; return AnimationTransform.lerp(previous.transform(), next.transform(), next.easing().apply(t)); } }
        return frames.get(frames.size() - 1).transform();
    }
    public static final class Builder {
        private final float length; private boolean loop; private final Map<AnimationPart, List<Keyframe>> tracks = new EnumMap<>(AnimationPart.class);
        private Builder(float length) { this.length = length; }
        public Builder loop(boolean loop) { this.loop = loop; return this; }
        public Builder keyframe(AnimationPart part, float timeTicks, AnimationTransform transform) { return keyframe(part, timeTicks, transform, AnimationEasing.SMOOTH); }
        public Builder keyframe(AnimationPart part, float timeTicks, AnimationTransform transform, AnimationEasing easing) { if (part == null || transform == null || easing == null || timeTicks < 0) throw new IllegalArgumentException("Invalid animation keyframe"); tracks.computeIfAbsent(part, ignored -> new ArrayList<>()).add(new Keyframe(timeTicks, transform, easing)); return this; }
        public AnimationClip build() { Map<AnimationPart, List<Keyframe>> copy = new EnumMap<>(AnimationPart.class); tracks.forEach((part, frames) -> { List<Keyframe> sorted = new ArrayList<>(frames); sorted.sort(Comparator.comparingDouble(Keyframe::time)); copy.put(part, List.copyOf(sorted)); }); return new AnimationClip(Map.copyOf(copy), length, loop); }
    }
}
