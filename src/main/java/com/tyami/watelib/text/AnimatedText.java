package com.tyami.watelib.text;

import com.tyami.watelib.shader.ShaderStyle;
import com.tyami.watelib.shader.ShaderStyles;

import com.tyami.watelib.effect.AuroraEffect;
import com.tyami.watelib.effect.BounceEffect;
import com.tyami.watelib.effect.BreatheColorEffect;
import com.tyami.watelib.effect.ColorEffect;
import com.tyami.watelib.effect.CyberScanlineEffect;
import com.tyami.watelib.effect.DynamicGradientEffect;
import com.tyami.watelib.effect.DynamicMultiGradientEffect;
import com.tyami.watelib.effect.ElectricSparkEffect;
import com.tyami.watelib.effect.FireEffect;
import com.tyami.watelib.effect.FloatEffect;
import com.tyami.watelib.effect.GhostAfterimageEffect;
import com.tyami.watelib.effect.GlowEffect;
import com.tyami.watelib.effect.GradientEffect;
import com.tyami.watelib.effect.HeartbeatEffect;
import com.tyami.watelib.effect.HelixEffect;
import com.tyami.watelib.effect.ImpactSlamEffect;
import com.tyami.watelib.effect.MetallicShimmerEffect;
import com.tyami.watelib.effect.MultiGradientEffect;
import com.tyami.watelib.effect.NeonFlickerEffect;
import com.tyami.watelib.effect.OrbitEffect;
import com.tyami.watelib.effect.OutlineEffect;
import com.tyami.watelib.effect.PendulumEffect;
import com.tyami.watelib.effect.PositionEffect;
import com.tyami.watelib.effect.PrismaticOutlineEffect;
import com.tyami.watelib.effect.PulseGlowEffect;
import com.tyami.watelib.effect.PulseScaleEffect;
import com.tyami.watelib.effect.RotationEffect;
import com.tyami.watelib.effect.ScaleEffect;
import com.tyami.watelib.effect.ShimmerEffect;
import com.tyami.watelib.effect.SpringBounceEffect;
import com.tyami.watelib.effect.TrembleEffect;
import com.tyami.watelib.effect.TwistFlipEffect;
import com.tyami.watelib.effect.WaveEffect;
import com.tyami.watelib.effect.HorizontalWaveEffect;
import com.tyami.watelib.effect.DirectionalGradientEffect;
import com.tyami.watelib.effect.GradientDirection;
import com.tyami.watelib.effect.GlitchEffect;
import com.tyami.watelib.effect.GlitchPositionEffect;
import com.tyami.watelib.effect.DropInEffect;
import com.tyami.watelib.effect.RainbowCycleEffect;
import com.tyami.watelib.effect.ShapeWaveEffect;
import com.tyami.watelib.effect.SmoothColorNoiseEffect;
import com.tyami.watelib.effect.SparkleShaderEffect;
import com.tyami.watelib.effect.Waveform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Reusable fluent text description. Call render each frame with elapsed animation time in seconds. */
public final class AnimatedText {
    private final String text;
    /** Optional Component source. Kept separate so of(String) remains a literal forever. */
    private final Component component;
    private final List<PositionEffect> positionEffects;
    private final List<ColorEffect> colorEffects;
    private final List<RotationEffect> rotationEffects = new ArrayList<>();
    private final List<ScaleEffect> scaleEffects = new ArrayList<>();
    private final List<GlowEffect> glowEffects = new ArrayList<>();
    private final List<OutlineEffect> outlineEffects = new ArrayList<>();
    private final List<GhostAfterimageEffect> afterimageEffects = new ArrayList<>();
    /** Optional custom shader applied per glyph; null (default) keeps vanilla rendering. */
    private ShaderStyle shaderStyle;
    private final List<RangeStyle> rangeStyles = new ArrayList<>();
    private int baseColor = 0xFFFFFFFF;
    private float rotationDegrees;
    private int revealDelayTicks = -1;
    private int revealStartTicks;
    private int outlineColor;
    private int outlineRadius;
    private int glowColor;
    private int glowRadius;
    private float circleRadius;
    private float circleStartAngle;
    private float circleCenterX;
    private float circleCenterY;
    private int scrambleTicks = -1;
    private String scrambleCharacters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?";
    /** Start of the implicit (no explicit time argument) animation timeline. */
    private float implicitAnimationStart = Float.NaN;

    private AnimatedText(String text, List<PositionEffect> positions, List<ColorEffect> colors) {
        this.text = text;
        this.component = null;
        this.positionEffects = positions;
        this.colorEffects = colors;
    }

    private AnimatedText(Component component, List<PositionEffect> positions, List<ColorEffect> colors) {
        this.text = null;
        this.component = component;
        this.positionEffects = positions;
        this.colorEffects = colors;
    }

    public static AnimatedText of(String text) {
        return new AnimatedText(text, new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Creates text from a Minecraft translation key. The key is resolved using the
     * client's current language when it is rendered. This is opt-in; of(String)
     * continues to mean literal text and is not interpreted as a translation key.
     *
     * <p>Arguments are Minecraft translation arguments, so a lang entry such as
     * {@code "hud.welcome": "Welcome, %s!"} can be used with
     * {@code translatable("hud.welcome", playerName)}.</p>
     */
    public static AnimatedText translatable(String key, Object... args) {
        return new AnimatedText(Component.translatable(key, args), new ArrayList<>(), new ArrayList<>());
    }

    /** Alias for translatable(String, Object...) for discoverability. */
    public static AnimatedText translated(String key, Object... args) {
        return translatable(key, args);
    }

    /** Creates animated text from any Minecraft Component. */
    public static AnimatedText fromComponent(Component component) {
        if (component == null) throw new IllegalArgumentException("component cannot be null");
        return new AnimatedText(component, new ArrayList<>(), new ArrayList<>());
    }

    public AnimatedText wave(float amplitude, float speed, float phaseOffset) {
        positionEffects.add(new WaveEffect(amplitude, speed, phaseOffset));
        return this;
    }

    /** Adds a horizontal travelling wave while retaining the original vertical wave() API. */
    public AnimatedText sway(float amplitude, float speed, float phaseOffset) {
        positionEffects.add(new HorizontalWaveEffect(amplitude, speed, phaseOffset));
        return this;
    }

    /** Adds both axes at once: horizontal amplitude, vertical amplitude, speed, phase. */
    public AnimatedText waveXY(float horizontalAmplitude, float verticalAmplitude, float speed, float phaseOffset) {
        return sway(horizontalAmplitude, speed, phaseOffset).wave(verticalAmplitude, speed, phaseOffset);
    }

    public AnimatedText gradient(int colorA, int colorB) {
        colorEffects.add(new GradientEffect(withOpaqueAlpha(colorA), withOpaqueAlpha(colorB)));
        return this;
    }

    public AnimatedText gradient(int colorA, int colorB, int colorC, int... moreColors) {
        List<Integer> list = new ArrayList<>(3 + (moreColors == null ? 0 : moreColors.length));
        list.add(withOpaqueAlpha(colorA));
        list.add(withOpaqueAlpha(colorB));
        list.add(withOpaqueAlpha(colorC));
        if (moreColors != null) {
            for (int c : moreColors) {
                list.add(withOpaqueAlpha(c));
            }
        }
        colorEffects.add(new MultiGradientEffect(list));
        return this;
    }

    public AnimatedText gradient(List<Integer> colors) {
        List<Integer> normalized = new ArrayList<>();
        if (colors != null) {
            for (Integer c : colors) {
                if (c != null) normalized.add(withOpaqueAlpha(c));
            }
        }
        if (normalized.isEmpty()) {
            return this;
        } else if (normalized.size() == 2) {
            colorEffects.add(new GradientEffect(normalized.get(0), normalized.get(1)));
        } else {
            colorEffects.add(new MultiGradientEffect(normalized));
        }
        return this;
    }

    public AnimatedText gradient(GradientDirection direction, int... colors) {
        List<Integer> normalized = new ArrayList<>();
        if (colors != null) for (int c : colors) normalized.add(withOpaqueAlpha(c));
        if (!normalized.isEmpty()) colorEffects.add(new DirectionalGradientEffect(normalized, direction));
        return this;
    }

    public AnimatedText dynamicGradient(int colorA, int colorB, float speed, float phaseOffset) {
        colorEffects.add(new DynamicGradientEffect(withOpaqueAlpha(colorA), withOpaqueAlpha(colorB), speed, phaseOffset));
        return this;
    }

    public AnimatedText dynamicGradient(List<Integer> colors, float speed, float phaseOffset) {
        List<Integer> normalized = new ArrayList<>();
        if (colors != null) {
            for (Integer c : colors) {
                if (c != null) normalized.add(withOpaqueAlpha(c));
            }
        }
        if (normalized.isEmpty()) {
            return this;
        } else if (normalized.size() == 2) {
            colorEffects.add(new DynamicGradientEffect(normalized.get(0), normalized.get(1), speed, phaseOffset));
        } else {
            colorEffects.add(new DynamicMultiGradientEffect(normalized, speed, phaseOffset));
        }
        return this;
    }

    public AnimatedText dynamicGradient(float speed, float phaseOffset, int... colors) {
        List<Integer> list = new ArrayList<>();
        if (colors != null) {
            for (int c : colors) {
                list.add(withOpaqueAlpha(c));
            }
        }
        return dynamicGradient(list, speed, phaseOffset);
    }

    /** Applies a speed to the most recently added gradient effect. */
    public AnimatedText gradientSpeed(float speed) {
        if (!colorEffects.isEmpty()) {
            ColorEffect last = colorEffects.get(colorEffects.size() - 1);
            if (last instanceof GradientEffect g) {
                colorEffects.set(colorEffects.size() - 1, new DynamicGradientEffect(g.colorA(), g.colorB(), speed, 0.0f));
            } else if (last instanceof MultiGradientEffect mg) {
                colorEffects.set(colorEffects.size() - 1, new DynamicMultiGradientEffect(mg.colors(), speed, 0.0f));
            }
        }
        return this;
    }

    /** Applies a per-character phase to the most recently added dynamic gradient. */
    public AnimatedText gradientPhase(float phaseOffset) {
        if (!colorEffects.isEmpty()) {
            ColorEffect last = colorEffects.get(colorEffects.size() - 1);
            if (last instanceof DynamicGradientEffect g) {
                colorEffects.set(colorEffects.size() - 1, new DynamicGradientEffect(g.colorA(), g.colorB(), g.speed(), phaseOffset));
            } else if (last instanceof DynamicMultiGradientEffect dmg) {
                colorEffects.set(colorEffects.size() - 1, new DynamicMultiGradientEffect(dmg.colors(), dmg.speed(), phaseOffset));
            }
        }
        return this;
    }

    public AnimatedText withColor(int color) {
        baseColor = withOpaqueAlpha(color);
        return this;
    }

    /** Rotates each glyph around its centre. The old renderer remains unchanged when zero. */
    public AnimatedText rotate(float degrees) { this.rotationDegrees = degrees; return this; }

    /** Reveals one Unicode code point every delayTicks. A delay of zero reveals all text. */
    public AnimatedText typewriter(int delayTicks) { return typewriter(delayTicks, 0); }
    public AnimatedText typewriter(int delayTicks, int startDelayTicks) {
        this.revealDelayTicks = Math.max(0, delayTicks);
        this.revealStartTicks = Math.max(0, startDelayTicks);
        return this;
    }

    public AnimatedText outline(int color, int radius) {
        this.outlineColor = withOpaqueAlpha(color);
        this.outlineRadius = Math.max(0, radius);
        return this;
    }

    public AnimatedText glow(int color, int radius) {
        this.glowColor = withOpaqueAlpha(color);
        this.glowRadius = Math.max(0, radius);
        return this;
    }

    public AnimatedText glitch(float speed, float chance, int color) {
        colorEffects.add(new GlitchEffect(speed, chance, withOpaqueAlpha(color)));
        positionEffects.add(new GlitchPositionEffect(speed, 1.0f));
        return this;
    }

    /** Adds a selectable waveform; the original wave() remains an identical sine wave. */
    public AnimatedText wave(Waveform waveform, float amplitude, float speed, float phaseOffset) {
        positionEffects.add(new ShapeWaveEffect(amplitude, speed, phaseOffset, waveform));
        return this;
    }

    public AnimatedText rainbowCycle(float speed, float phaseOffset) {
        return rainbowCycle(speed, phaseOffset, 1.0f, 0.5f);
    }
    public AnimatedText rainbowCycle(float speed, float phaseOffset, float saturation, float lightness) {
        colorEffects.add(new RainbowCycleEffect(speed, phaseOffset, saturation, lightness));
        return this;
    }

    public AnimatedText colorNoise(float amount, float speed, float phaseOffset) {
        colorEffects.add(new SmoothColorNoiseEffect(amount, speed, phaseOffset));
        return this;
    }

    /** Vanilla-font-safe shader-like moving sparkle highlight. */
    public AnimatedText sparkle(int color, float speed, float density) {
        colorEffects.add(new SparkleShaderEffect(speed, density, withOpaqueAlpha(color)));
        return this;
    }

    public AnimatedText dropIn(float distance, float durationTicks, float staggerTicks) {
        positionEffects.add(new DropInEffect(distance, durationTicks, staggerTicks));
        return this;
    }

    /** Arranges glyph origins around a circle centred on the supplied render origin. */
    public AnimatedText circle(float radius, float startAngleRadians) {
        this.circleRadius = radius; this.circleStartAngle = startAngleRadians;
        this.circleCenterX = 0; this.circleCenterY = 0;
        return this;
    }

    /** Reveals random-looking glyphs and resolves to the source text over durationTicks. */
    public AnimatedText scrambleResolve(int durationTicks) { return scrambleResolve(durationTicks, scrambleCharacters); }
    public AnimatedText scrambleResolve(int durationTicks, String characters) {
        this.scrambleTicks = Math.max(0, durationTicks);
        if (characters != null && !characters.isEmpty()) this.scrambleCharacters = characters;
        return this;
    }

    public AnimatedText bounce(float height, float speed, float phaseOffset) {
        positionEffects.add(new BounceEffect(height, speed, phaseOffset));
        return this;
    }

    public AnimatedText orbit(float radiusX, float radiusY, float speed, float phaseOffset) {
        positionEffects.add(new OrbitEffect(radiusX, radiusY, speed, phaseOffset));
        return this;
    }

    public AnimatedText pendulum(float maxAngleDegrees, float speed, float phaseOffset) {
        rotationEffects.add(new PendulumEffect(maxAngleDegrees, speed, phaseOffset));
        return this;
    }

    public AnimatedText pulse(float minScale, float maxScale, float speed, float phaseOffset) {
        scaleEffects.add(new PulseScaleEffect(minScale, maxScale, speed, phaseOffset));
        return this;
    }

    public AnimatedText tremble(float amplitude, float speed) {
        positionEffects.add(new TrembleEffect(amplitude, speed));
        return this;
    }

    public AnimatedText floatDrift(float amplitudeX, float amplitudeY, float speed, float phaseOffset) {
        positionEffects.add(new FloatEffect(amplitudeX, amplitudeY, speed, phaseOffset));
        return this;
    }

    public AnimatedText pulseGlow(int glowColor, int maxRadius, float speed, float phaseOffset) {
        glowEffects.add(new PulseGlowEffect(withOpaqueAlpha(glowColor), maxRadius, speed, phaseOffset));
        return this;
    }

    public AnimatedText shimmer(int highlightColor, float speed, float width, float intervalSeconds) {
        colorEffects.add(new ShimmerEffect(withOpaqueAlpha(highlightColor), speed, width, intervalSeconds));
        return this;
    }

    public AnimatedText neon(int neonColor, float speed, float flickerChance) {
        int resolved = withOpaqueAlpha(neonColor);
        colorEffects.add(new NeonFlickerEffect(resolved, speed, flickerChance));
        glowEffects.add(new PulseGlowEffect((resolved & 0x00FFFFFF) | 0x70000000, 2, speed * 0.5f, 0.25f));
        return this;
    }

    public AnimatedText fire(float speed, float phaseOffset) {
        FireEffect effect = new FireEffect(speed, phaseOffset);
        colorEffects.add(effect);
        positionEffects.add(effect);
        return this;
    }

    public AnimatedText aurora(float speed, float phaseOffset) {
        AuroraEffect effect = new AuroraEffect(speed, phaseOffset);
        colorEffects.add(effect);
        glowEffects.add(effect);
        return this;
    }

    public AnimatedText breathe(int colorA, int colorB, float speed, float phaseOffset) {
        BreatheColorEffect effect = new BreatheColorEffect(withOpaqueAlpha(colorA), withOpaqueAlpha(colorB), speed, phaseOffset);
        colorEffects.add(effect);
        glowEffects.add(effect);
        scaleEffects.add(effect);
        return this;
    }

    public AnimatedText spring(float height, float speed, float phaseOffset) {
        SpringBounceEffect effect = new SpringBounceEffect(height, speed, phaseOffset);
        positionEffects.add(effect);
        scaleEffects.add(effect);
        return this;
    }

    public AnimatedText helix(float amplitude, float speed, float phaseOffset) {
        HelixEffect effect = new HelixEffect(amplitude, speed, phaseOffset);
        positionEffects.add(effect);
        scaleEffects.add(effect);
        colorEffects.add(effect);
        return this;
    }

    public AnimatedText heartbeat(float intensity, float bpmSpeed) {
        HeartbeatEffect effect = new HeartbeatEffect(intensity, bpmSpeed);
        scaleEffects.add(effect);
        colorEffects.add(effect);
        return this;
    }

    public AnimatedText impactSlam(float startScale, float durationTicks, float staggerTicks) {
        ImpactSlamEffect effect = new ImpactSlamEffect(startScale, durationTicks, staggerTicks);
        scaleEffects.add(effect);
        positionEffects.add(effect);
        return this;
    }

    public AnimatedText twistFlip(float speed, float phaseOffset) {
        scaleEffects.add(new TwistFlipEffect(speed, phaseOffset));
        return this;
    }

    public AnimatedText electric(float speed, float arcChance) {
        ElectricSparkEffect effect = new ElectricSparkEffect(speed, arcChance);
        colorEffects.add(effect);
        positionEffects.add(effect);
        glowEffects.add(effect);
        return this;
    }

    public AnimatedText prismaticOutline(float speed, float phaseOffset, int radius) {
        PrismaticOutlineEffect effect = new PrismaticOutlineEffect(speed, phaseOffset, radius);
        outlineEffects.add(effect);
        glowEffects.add(effect);
        return this;
    }

    public AnimatedText cyberScan(int baseNeonColor, int scanColor, float speed) {
        CyberScanlineEffect effect = new CyberScanlineEffect(withOpaqueAlpha(baseNeonColor), withOpaqueAlpha(scanColor), speed);
        colorEffects.add(effect);
        glowEffects.add(effect);
        return this;
    }

    public AnimatedText metallic(int darkTone, int midTone, int glintColor, float speed) {
        colorEffects.add(new MetallicShimmerEffect(withOpaqueAlpha(darkTone), withOpaqueAlpha(midTone), withOpaqueAlpha(glintColor), speed));
        return this;
    }

    public AnimatedText ghost(float amplitudeX, float amplitudeY, float speed, float phaseOffset) {
        GhostAfterimageEffect effect = new GhostAfterimageEffect(amplitudeX, amplitudeY, speed, phaseOffset, 3, 0.08f);
        positionEffects.add(effect);
        colorEffects.add(effect);
        afterimageEffects.add(effect);
        return this;
    }

    /**
     * Applies a custom shader (see {@link com.tyami.watelib.shader.ShaderRenderer#shaders()}) to each glyph.
     * Opt-in; without this call rendering is byte-identical to previous versions.
     * Pair with {@link ShaderStyles#textLineglow()} or any {@code text_*} shader.
     */
    public AnimatedText shader(ShaderStyle style) { this.shaderStyle = style; return this; }

    /** Applies a named custom shader; use a {@code text_*} shader name for glyph rendering. */
    public AnimatedText shader(String shaderName) { return shader(ShaderStyle.of(shaderName)); }

    /** Convenience: classic lineglow scanlines + sweep on every glyph. */
    public AnimatedText shaderLineglow() { return shader(ShaderStyles.textLineglow()); }
    public AnimatedText shaderLineglow(int color, int color2) { return shader(ShaderStyles.textLineglow(color, color2)); }

    /** Convenience: animated cosmic shader on every glyph. */
    public AnimatedText shaderCosmic() { return shader(ShaderStyles.textCosmic()); }

    /** Convenience: aurora shader on every glyph. */
    public AnimatedText shaderAurora() { return shader(ShaderStyles.textAurora()); }

    /** Convenience: rainbow shader on every glyph. */
    public AnimatedText shaderRainbow() { return shader(ShaderStyles.textRainbow()); }

    /** Convenience: glitch shader on every glyph. */
    public AnimatedText shaderGlitch() { return shader(ShaderStyles.textGlitch()); }

    /** Convenience: neon pulse shader on every glyph. */
    public AnimatedText shaderNeon() { return shader(ShaderStyles.textNeon()); }
    public AnimatedText shaderNeon(int color) { return shader(ShaderStyles.textNeon(color)); }

    /** Convenience: shimmer shader on every glyph. */
    public AnimatedText shaderShimmer() { return shader(ShaderStyles.textShimmer()); }

    /** Convenience: hologram shader on every glyph. */
    public AnimatedText shaderHologram() { return shader(ShaderStyles.textHologram()); }

    /** Convenience: fire shader on every glyph. */
    public AnimatedText shaderFire() { return shader(ShaderStyles.textFire()); }

    /** Removes any custom shader, restoring the original rendering path. */
    public AnimatedText clearShader() { this.shaderStyle = null; return this; }

    /** @return active custom shader or null */
    public ShaderStyle shaderStyle() { return shaderStyle; }

    /** Applies a gradient only to [start, end), leaving the rest of the text untouched. */
    public AnimatedText rangeGradient(int start, int end, List<Integer> colors) {
        List<Integer> normalized = new ArrayList<>();
        if (colors != null) for (Integer c : colors) if (c != null) normalized.add(withOpaqueAlpha(c));
        if (normalized.isEmpty()) return this;
        rangeStyles.add(new RangeStyle(new TextRange(start, end), List.of(),
                List.of(normalized.size() == 2 ? new GradientEffect(normalized.get(0), normalized.get(1))
                        : new MultiGradientEffect(normalized))));
        return this;
    }

    /** Returns a small range builder for partial gradients and waves. */
    public Range range(int start, int end) { return new Range(this, new TextRange(start, end)); }

    public int getWidth() {
        return getWidth(Minecraft.getInstance().font);
    }

    public int getWidth(Font font) {
        return font.width(text());
    }

    public void render(GuiGraphics guiGraphics, int x, int y) {
        float clockTime = animationTime();
        if (!Float.isFinite(implicitAnimationStart) || clockTime < implicitAnimationStart) {
            implicitAnimationStart = clockTime;
        }
        AnimatedTextRenderer.render(guiGraphics, this, x, y, clockTime,
                Math.max(0.0f, clockTime - implicitAnimationStart));
    }

    public void render(GuiGraphics guiGraphics, int x, int y, float time) {
        AnimatedTextRenderer.render(guiGraphics, this, x, y, time);
    }

    /**
     * Renders with a separate elapsed timeline for entrance/reveal effects.
     * The existing explicit-time render method remains unchanged.
     */
    public void render(GuiGraphics guiGraphics, int x, int y, float time, float elapsedSinceStart) {
        AnimatedTextRenderer.render(guiGraphics, this, x, y, time, elapsedSinceStart);
    }

    /** Returns the current displayed text; translated Components are resolved here. */
    public String text() { return component == null ? text : component.getString(); }
    public Component component() { return component; }
    public List<PositionEffect> positionEffects() { return positionEffects; }
    public List<ColorEffect> colorEffects() { return colorEffects; }
    public List<RotationEffect> rotationEffects() { return rotationEffects; }
    public List<ScaleEffect> scaleEffects() { return scaleEffects; }
    public List<GlowEffect> glowEffects() { return glowEffects; }
    public List<OutlineEffect> outlineEffects() { return outlineEffects; }
    public List<GhostAfterimageEffect> afterimageEffects() { return afterimageEffects; }
    public List<RangeStyle> rangeStyles() { return rangeStyles; }
    public int baseColor() { return baseColor; }
    public float rotationDegrees() { return rotationDegrees; }
    public int revealDelayTicks() { return revealDelayTicks; }
    public int revealStartTicks() { return revealStartTicks; }
    public int outlineColor() { return outlineColor; }
    public int outlineRadius() { return outlineRadius; }
    public int glowColor() { return glowColor; }
    public int glowRadius() { return glowRadius; }
    public float circleRadius() { return circleRadius; }
    public float circleStartAngle() { return circleStartAngle; }
    public int scrambleTicks() { return scrambleTicks; }
    public String scrambleCharacters() { return scrambleCharacters; }

    public record RangeStyle(TextRange range, List<PositionEffect> positions, List<ColorEffect> colors) {}

    public static final class Range {
        private final AnimatedText owner;
        private final TextRange range;
        private Range(AnimatedText owner, TextRange range) { this.owner = owner; this.range = range; }
        public AnimatedText gradient(int... colors) {
            List<Integer> list = new ArrayList<>();
            for (int color : colors) list.add(withOpaqueAlpha(color));
            if (list.isEmpty()) return owner;
            owner.rangeStyles.add(new RangeStyle(range, List.of(), List.of(list.size() == 2
                    ? new GradientEffect(list.get(0), list.get(1)) : new MultiGradientEffect(list))));
            return owner;
        }
        public AnimatedText wave(float amplitude, float speed, float phase) {
            owner.rangeStyles.add(new RangeStyle(range, List.of(new WaveEffect(amplitude, speed, phase)), List.of()));
            return owner;
        }
    }

    private static float animationTime() {
        Minecraft minecraft = Minecraft.getInstance();
        return (minecraft.level == null ? minecraft.gui.getGuiTicks() : minecraft.level.getGameTime()) / 20.0f;
    }

    private static int withOpaqueAlpha(int color) {
        return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
    }
}
