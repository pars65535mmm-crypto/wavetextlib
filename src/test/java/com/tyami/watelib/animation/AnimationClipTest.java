package com.tyami.watelib.animation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnimationClipTest {
    @Test
    void samplesAndInterpolatesKeyframes() {
        AnimationClip clip = AnimationClip.builder(10)
                .keyframe(AnimationPart.RIGHT_ARM, 0, AnimationTransform.IDENTITY, AnimationEasing.LINEAR)
                .keyframe(AnimationPart.RIGHT_ARM, 10, new AnimationTransform(8, 0, 0, 0, 0, 0), AnimationEasing.LINEAR)
                .build();

        assertEquals(4.0f, clip.sample(AnimationPart.RIGHT_ARM, 5).x(), 0.0001f);
        assertEquals(0.0f, clip.sample(AnimationPart.LEFT_ARM, 5).x(), 0.0001f);
    }

    @Test
    void loopWrapsAtClipLength() {
        AnimationClip clip = AnimationClip.builder(10).loop(true)
                .keyframe(AnimationPart.HEAD, 0, AnimationTransform.IDENTITY)
                .keyframe(AnimationPart.HEAD, 10, new AnimationTransform(6, 0, 0, 0, 0, 0), AnimationEasing.LINEAR)
                .build();
        assertEquals(0.0f, clip.sample(AnimationPart.HEAD, 10).x(), 0.0001f);
        assertEquals(3.0f, clip.sample(AnimationPart.HEAD, 5).x(), 0.0001f);
    }
}
