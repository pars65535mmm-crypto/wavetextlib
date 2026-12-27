package com.tyami.watelib.animation;
/** Additive model-part transform. Rotations are in radians and positions in model pixels. */
public record AnimationTransform(float x, float y, float z, float xRot, float yRot, float zRot) {
    public static final AnimationTransform IDENTITY = new AnimationTransform(0, 0, 0, 0, 0, 0);
    public AnimationTransform add(AnimationTransform other) { return new AnimationTransform(x + other.x, y + other.y, z + other.z, xRot + other.xRot, yRot + other.yRot, zRot + other.zRot); }
    public AnimationTransform multiply(float amount) { return new AnimationTransform(x * amount, y * amount, z * amount, xRot * amount, yRot * amount, zRot * amount); }
    public static AnimationTransform lerp(AnimationTransform a, AnimationTransform b, float amount) { return new AnimationTransform(a.x + (b.x - a.x) * amount, a.y + (b.y - a.y) * amount, a.z + (b.z - a.z) * amount, a.xRot + (b.xRot - a.xRot) * amount, a.yRot + (b.yRot - a.yRot) * amount, a.zRot + (b.zRot - a.zRot) * amount); }
}
