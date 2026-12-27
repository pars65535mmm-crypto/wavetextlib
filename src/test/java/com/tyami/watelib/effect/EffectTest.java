package com.tyami.watelib.effect;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class EffectTest {
    @Test
    void waveUsesCharacterPhase() {
        WaveEffect wave = new WaveEffect(3.0f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(0.0f, wave.yOffset(0, 0.0f), 0.0001f);
        assertEquals(3.0f, wave.yOffset(1, 0.0f), 0.0001f);
    }

    @Test
    void gradientInterpolatesEndpointsAndMiddle() {
        assertEquals(0xFF000000, GradientEffect.interpolate(0xFF000000, 0xFFFFFFFF, 0.0f));
        assertEquals(0xFFFFFFFF, GradientEffect.interpolate(0xFF000000, 0xFFFFFFFF, 1.0f));
        assertEquals(0xFF808080, GradientEffect.interpolate(0xFF000000, 0xFFFFFFFF, 0.5f));
    }

    @Test
    void dynamicGradientChangesWithTimeAndPhase() {
        DynamicGradientEffect effect = new DynamicGradientEffect(0xFF000000, 0xFFFFFFFF, 1.0f, 0.5f);
        assertNotEquals(effect.color(0, 2, 0.0f, 0), effect.color(1, 2, 0.0f, 0));
        assertNotEquals(effect.color(0, 2, 0.0f, 0), effect.color(0, 2, 1.0f, 0));
    }

    @Test
    void multiGradientThreeColorsInterpolatesCorrectly() {
        int red = 0xFFFF0000;
        int black = 0xFF000000;
        int blue = 0xFF0000FF;

        MultiGradientEffect effect = new MultiGradientEffect(red, black, blue);

        // Endpoints and middle
        assertEquals(red, MultiGradientEffect.interpolate(effect.colors(), 0.0f));
        assertEquals(black, MultiGradientEffect.interpolate(effect.colors(), 0.5f));
        assertEquals(blue, MultiGradientEffect.interpolate(effect.colors(), 1.0f));

        // Intermediate segments
        assertEquals(0xFF800000, MultiGradientEffect.interpolate(effect.colors(), 0.25f));
        assertEquals(0xFF000080, MultiGradientEffect.interpolate(effect.colors(), 0.75f));

        // Character indexing evaluation
        assertEquals(red, effect.color(0, 3, 0.0f, 0));
        assertEquals(black, effect.color(1, 3, 0.0f, 0));
        assertEquals(blue, effect.color(2, 3, 0.0f, 0));
    }

    @Test
    void dynamicMultiGradientChangesWithTimeAndPhase() {
        DynamicMultiGradientEffect effect = new DynamicMultiGradientEffect(1.0f, 0.5f, 0xFFFF0000, 0xFF000000, 0xFF0000FF);
        assertNotEquals(effect.color(0, 3, 0.0f, 0), effect.color(1, 3, 0.0f, 0));
        assertNotEquals(effect.color(0, 3, 0.0f, 0), effect.color(0, 3, 1.0f, 0));
    }

    @Test
    void horizontalWaveUsesXOffsetAndKeepsYZero() {
        HorizontalWaveEffect effect = new HorizontalWaveEffect(3.0f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(0.0f, effect.yOffset(0, 0.0f), 0.0001f);
        assertEquals(3.0f, effect.xOffset(1, 0.0f), 0.0001f);
    }

    @Test
    void directionalGradientCanRunRightToLeft() {
        DirectionalGradientEffect effect = new DirectionalGradientEffect(
                java.util.List.of(0xFFFF0000, 0xFF0000FF), GradientDirection.RIGHT_TO_LEFT);
        assertEquals(0xFF0000FF, effect.color(0, 2, 0, 0));
        assertEquals(0xFFFF0000, effect.color(1, 2, 0, 0));
    }

    @Test
    void newMovementAndTransformEffectsProduceExpectedRanges() {
        BounceEffect bounce = new BounceEffect(4.0f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(0.0f, bounce.yOffset(0, 0.0f), 0.0001f);
        assertEquals(-4.0f, bounce.yOffset(1, 0.0f), 0.0001f);

        OrbitEffect orbit = new OrbitEffect(3.0f, 2.0f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(3.0f, orbit.xOffset(0, 0.0f), 0.0001f);
        assertEquals(0.0f, orbit.yOffset(0, 0.0f), 0.0001f);
        assertEquals(0.0f, orbit.xOffset(1, 0.0f), 0.0001f);
        assertEquals(2.0f, orbit.yOffset(1, 0.0f), 0.0001f);

        PendulumEffect pendulum = new PendulumEffect(20.0f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(0.0f, pendulum.rotationDegrees(0, 0.0f), 0.0001f);
        assertEquals(20.0f, pendulum.rotationDegrees(1, 0.0f), 0.0001f);

        PulseScaleEffect pulse = new PulseScaleEffect(0.5f, 1.5f, 1.0f, (float) (Math.PI / 2.0));
        assertEquals(1.0f, pulse.scale(0, 0.0f), 0.0001f);
        assertEquals(1.5f, pulse.scale(1, 0.0f), 0.0001f);

        TrembleEffect tremble = new TrembleEffect(2.0f, 1.0f);
        assertNotEquals(tremble.xOffset(0, 0.0f), tremble.xOffset(0, 0.1f));

        FloatEffect floating = new FloatEffect(1.5f, 2.0f, 1.0f, 0.5f);
        assertNotEquals(floating.yOffset(0, 0.0f), floating.yOffset(0, 1.0f));
    }

    @Test
    void newColorAndGlowEffectsVaryOverTimeAndPosition() {
        PulseGlowEffect pulseGlow = new PulseGlowEffect(0xFF00FFFF, 3, 1.0f, 0.5f);
        assertNotEquals(pulseGlow.glowColor(0, 3, 0.0f, 0), pulseGlow.glowColor(0, 3, 1.5f, 0));

        ShimmerEffect shimmer = new ShimmerEffect(0xFFFFFFFF, 1.0f, 0.3f, 1.0f);
        assertEquals(0xFF000000, shimmer.color(2, 3, 0.0f, 0xFF000000));
        assertNotEquals(0xFF000000, shimmer.color(0, 3, 0.15f, 0xFF000000));

        NeonFlickerEffect neon = new NeonFlickerEffect(0xFF00FFAA, 2.0f, 0.0f);
        assertEquals(0xFF00FFAA, neon.color(0, 3, 0.0f, 0xFFFFFFFF));

        FireEffect fire = new FireEffect(2.0f, 0.5f);
        assertNotEquals(fire.color(0, 3, 0.0f, 0xFFFFFFFF), fire.color(0, 3, 1.0f, 0xFFFFFFFF));

        AuroraEffect aurora = new AuroraEffect(2.0f, 0.5f);
        assertNotEquals(aurora.color(0, 3, 0.0f, 0xFFFFFFFF), aurora.color(1, 3, 0.0f, 0xFFFFFFFF));

        BreatheColorEffect breathe = new BreatheColorEffect(0xFF000000, 0xFFFFFFFF, 1.0f, 0.0f);
        assertEquals(0xFF000000, breathe.color(0, 2, 0.0f, 0));
        assertNotEquals(0xFF000000, breathe.color(0, 2, 1.1f, 0));
        assertNotEquals(breathe.scale(0, 0.0f), breathe.scale(0, 1.1f));
    }

    @Test
    void secondWaveTenEffectsProduceDistinctOutputs() {
        SpringBounceEffect spring = new SpringBounceEffect(4.0f, 1.0f, 0.0f);
        assertNotEquals(spring.scaleX(0, 0.5f), spring.scaleY(0, 0.5f));

        HelixEffect helix = new HelixEffect(3.0f, 1.0f, 0.0f);
        assertNotEquals(helix.scale(0, 0.0f), helix.scale(0, (float) Math.PI));
        assertNotEquals(helix.color(0, 2, 0.0f, 0xFFFFFFFF), helix.color(0, 2, (float) Math.PI, 0xFFFFFFFF));

        HeartbeatEffect hb = new HeartbeatEffect(1.0f, 1.0f);
        assertNotEquals(hb.scale(0, 0.0f), hb.scale(0, 0.12f));

        ImpactSlamEffect slam = new ImpactSlamEffect(2.5f, 10.0f, 0.0f);
        assertEquals(2.5f, slam.scale(0, 0.0f), 0.0001f);
        assertEquals(1.0f, slam.scale(0, 1.0f), 0.0001f);

        TwistFlipEffect twist = new TwistFlipEffect(2.0f, 0.0f);
        assertEquals(1.0f, twist.scaleX(0, 0.0f), 0.0001f);
        assertNotEquals(1.0f, twist.scaleX(0, 0.785f));

        ElectricSparkEffect electric = new ElectricSparkEffect(1.0f, 1.0f);
        assertEquals(0xFFFFFFFF, electric.color(0, 2, 0.0f, 0xFF000000));

        PrismaticOutlineEffect prism = new PrismaticOutlineEffect(1.0f, 0.2f, 1);
        assertNotEquals(prism.outlineColor(0, 3, 0.0f, 0), prism.outlineColor(1, 3, 0.0f, 0));

        CyberScanlineEffect cyber = new CyberScanlineEffect(0xFF0099CC, 0xFFFFFFFF, 1.0f);
        assertEquals(0xFFFFFFFF, cyber.color(0, 3, 0.0f, 0));

        MetallicShimmerEffect metal = new MetallicShimmerEffect(0xFF886611, 0xFFFFCC33, 0xFFFFFFFF, 1.0f);
        assertEquals(0xFFFFFFFF, metal.color(0, 3, 0.0f, 0));

        GhostAfterimageEffect ghost = new GhostAfterimageEffect(2.0f, 1.5f, 2.0f, 0.5f, 3, 0.08f);
        assertNotEquals(ghost.xOffset(0, 0.0f), ghost.xOffset(0, 0.5f));
    }
}
