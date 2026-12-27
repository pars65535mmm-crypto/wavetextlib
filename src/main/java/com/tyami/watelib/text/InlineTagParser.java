package com.tyami.watelib.text;

import com.tyami.watelib.effect.AuroraEffect;
import com.tyami.watelib.effect.BounceEffect;
import com.tyami.watelib.effect.BreatheColorEffect;
import com.tyami.watelib.effect.ColorEffect;
import com.tyami.watelib.effect.CyberScanlineEffect;
import com.tyami.watelib.effect.DropInEffect;
import com.tyami.watelib.effect.DynamicGradientEffect;
import com.tyami.watelib.effect.DynamicMultiGradientEffect;
import com.tyami.watelib.effect.ElectricSparkEffect;
import com.tyami.watelib.effect.FireEffect;
import com.tyami.watelib.effect.FloatEffect;
import com.tyami.watelib.effect.GhostAfterimageEffect;
import com.tyami.watelib.effect.GlitchEffect;
import com.tyami.watelib.effect.GlitchPositionEffect;
import com.tyami.watelib.effect.GlowEffect;
import com.tyami.watelib.effect.HeartbeatEffect;
import com.tyami.watelib.effect.HelixEffect;
import com.tyami.watelib.effect.HorizontalWaveEffect;
import com.tyami.watelib.effect.ImpactSlamEffect;
import com.tyami.watelib.effect.MetallicShimmerEffect;
import com.tyami.watelib.effect.NeonFlickerEffect;
import com.tyami.watelib.effect.OrbitEffect;
import com.tyami.watelib.effect.OutlineEffect;
import com.tyami.watelib.effect.PendulumEffect;
import com.tyami.watelib.effect.PositionEffect;
import com.tyami.watelib.effect.PrismaticOutlineEffect;
import com.tyami.watelib.effect.PulseGlowEffect;
import com.tyami.watelib.effect.PulseScaleEffect;
import com.tyami.watelib.effect.RainbowCycleEffect;
import com.tyami.watelib.effect.RotationEffect;
import com.tyami.watelib.effect.ScaleEffect;
import com.tyami.watelib.effect.ShapeWaveEffect;
import com.tyami.watelib.effect.ShimmerEffect;
import com.tyami.watelib.effect.SmoothColorNoiseEffect;
import com.tyami.watelib.effect.SparkleShaderEffect;
import com.tyami.watelib.effect.SpringBounceEffect;
import com.tyami.watelib.effect.TrembleEffect;
import com.tyami.watelib.effect.TwistFlipEffect;
import com.tyami.watelib.effect.WaveEffect;
import com.tyami.watelib.effect.Waveform;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses inline {@code §§} animation tags in strings and {@link FormattedCharSequence}s.
 * Supports toggling/wrapping (e.g. {@code §§wtext§§w}), stacking multiple tags, explicit reset ({@code §§r}),
 * explicit closing ({@code §§/w}), hex colors ({@code §§#FF55AA}), and optional parameters ({@code §§w[3.0,4.0]}).
 */
public final class InlineTagParser {
    public static final String PREFIX = "§§";

    private InlineTagParser() {}

    public static boolean containsTags(String text) {
        return text != null && text.contains(PREFIX);
    }

    public static boolean containsTags(FormattedCharSequence sequence) {
        if (sequence == null) return false;
        final boolean[] sawSection = {false};
        final boolean[] found = {false};
        sequence.accept((index, style, codePoint) -> {
            if (codePoint == '§') {
                if (sawSection[0]) {
                    found[0] = true;
                    return false;
                }
                sawSection[0] = true;
            } else {
                sawSection[0] = false;
            }
            return true;
        });
        return found[0];
    }

    /** Strips all {@code §§} tags from a string while preserving vanilla {@code §x} formatting codes. */
    public static String stripTags(String text) {
        if (!containsTags(text)) return text == null ? "" : text;
        ParsedText parsed = parse(text);
        return parsed.plainText();
    }

    /** Returns a {@link FormattedCharSequence} with all {@code §§} tags removed while preserving original {@link Style}s. */
    public static FormattedCharSequence stripTags(FormattedCharSequence sequence) {
        if (sequence == null) return FormattedCharSequence.EMPTY;
        if (!containsTags(sequence)) return sequence;
        ParsedText parsed = parse(sequence);
        return sink -> {
            int idx = 0;
            for (Glyph g : parsed.glyphs()) {
                if (!sink.accept(idx, g.style(), g.codePoint())) {
                    return false;
                }
                idx += Character.charCount(g.codePoint());
            }
            return true;
        };
    }

    public static ParsedText parse(String text) {
        if (text == null || text.isEmpty()) {
            return new ParsedText(List.of(), "", false);
        }
        List<RawChar> rawChars = new ArrayList<>(text.length());
        Style currentStyle = Style.EMPTY;
        int len = text.length();
        for (int i = 0; i < len; ) {
            char c = text.charAt(i);
            if (c == '§' && i + 1 < len) {
                char next = text.charAt(i + 1);
                if (next == '§') {
                    // Keep both '§' characters as raw characters for tag parsing below
                    rawChars.add(new RawChar('§', currentStyle));
                    rawChars.add(new RawChar('§', currentStyle));
                    i += 2;
                    continue;
                }
                ChatFormatting fmt = ChatFormatting.getByCode(next);
                if (fmt != null) {
                    currentStyle = currentStyle.applyLegacyFormat(fmt);
                }
                i += 2;
                continue;
            }
            int cp = text.codePointAt(i);
            rawChars.add(new RawChar(cp, currentStyle));
            i += Character.charCount(cp);
        }
        return parseRawChars(rawChars);
    }

    public static ParsedText parse(FormattedCharSequence sequence) {
        if (sequence == null) {
            return new ParsedText(List.of(), "", false);
        }
        List<RawChar> rawChars = new ArrayList<>();
        sequence.accept((index, style, codePoint) -> {
            rawChars.add(new RawChar(codePoint, style == null ? Style.EMPTY : style));
            return true;
        });
        return parseRawChars(rawChars);
    }

    private static ParsedText parseRawChars(List<RawChar> chars) {
        List<Glyph> glyphs = new ArrayList<>(chars.size());
        StringBuilder plain = new StringBuilder(chars.size());
        Map<String, TagEffect> activeTags = new LinkedHashMap<>();
        boolean hasAnyAnimation = false;

        int n = chars.size();
        for (int i = 0; i < n; ) {
            RawChar rc = chars.get(i);
            if (rc.codePoint == '§' && i + 1 < n && chars.get(i + 1).codePoint == '§') {
                TagParseResult tag = tryReadTag(chars, i + 2);
                if (tag != null) {
                    hasAnyAnimation = true;
                    applyTag(activeTags, tag);
                    i = tag.nextIndex;
                    continue;
                }
            }

            TagEffectSnapshot snapshot = activeTags.isEmpty()
                    ? TagEffectSnapshot.EMPTY
                    : TagEffectSnapshot.from(activeTags.values());
            if (!activeTags.isEmpty()) {
                hasAnyAnimation = true;
            }
            glyphs.add(new Glyph(rc.codePoint, rc.style, snapshot));
            plain.appendCodePoint(rc.codePoint);
            i++;
        }
        return new ParsedText(glyphs, plain.toString(), hasAnyAnimation);
    }

    private static TagParseResult tryReadTag(List<RawChar> chars, int start) {
        int n = chars.size();
        if (start >= n) return null;

        int cp = chars.get(start).codePoint;
        if (cp == 'r') {
            return new TagParseResult("r", true, false, List.of(), start + 1);
        }
        if (cp == '/') {
            if (start + 1 >= n) return null;
            int nextCp = chars.get(start + 1).codePoint;
            if (nextCp == '#') {
                int end = Math.min(n, start + 8);
                StringBuilder hex = new StringBuilder("#");
                for (int j = start + 2; j < end; j++) {
                    hex.appendCodePoint(chars.get(j).codePoint);
                }
                return new TagParseResult(hex.toString(), false, true, List.of(), end);
            }
            String key = new String(Character.toChars(nextCp));
            return new TagParseResult(key, false, true, List.of(), start + 2);
        }
        if (cp == '#') {
            // Hex color §§#RRGGBB
            if (start + 7 <= n) {
                StringBuilder hex = new StringBuilder("#");
                boolean valid = true;
                for (int j = start + 1; j < start + 7; j++) {
                    int h = chars.get(j).codePoint;
                    if (!isHexDigit(h)) {
                        valid = false;
                        break;
                    }
                    hex.appendCodePoint(h);
                }
                if (valid) {
                    return new TagParseResult(hex.toString(), false, false, List.of(hex.toString()), start + 7);
                }
            }
            return null;
        }

        String key = new String(Character.toChars(cp));
        if (!isKnownTag(key)) {
            return null;
        }
        int cursor = start + 1;
        List<String> args = List.of();
        if (cursor < n && chars.get(cursor).codePoint == '[') {
            int close = -1;
            StringBuilder buf = new StringBuilder();
            for (int j = cursor + 1; j < n; j++) {
                int c = chars.get(j).codePoint;
                if (c == ']') {
                    close = j;
                    break;
                }
                buf.appendCodePoint(c);
            }
            if (close != -1) {
                args = splitArgs(buf.toString());
                cursor = close + 1;
            }
        }
        return new TagParseResult(key, false, false, args, cursor);
    }

    private static List<String> splitArgs(String raw) {
        if (raw.isEmpty()) return List.of();
        String[] parts = raw.split(",");
        List<String> result = new ArrayList<>(parts.length);
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }

    private static boolean isHexDigit(int cp) {
        return (cp >= '0' && cp <= '9') || (cp >= 'a' && cp <= 'f') || (cp >= 'A' && cp <= 'F');
    }

    private static void applyTag(Map<String, TagEffect> activeTags, TagParseResult tag) {
        if (tag.isResetAll) {
            activeTags.clear();
            return;
        }
        if (tag.isExplicitClose) {
            activeTags.remove(tag.key);
            return;
        }
        if (tag.args.isEmpty() && activeTags.containsKey(tag.key)) {
            // Toggle OFF when wrapped with the same tag (e.g. §§w...§§w)
            activeTags.remove(tag.key);
            return;
        }
        if (tag.key.startsWith("#") && activeTags.containsKey(tag.key)) {
            activeTags.remove(tag.key);
            return;
        }
        TagEffect effect = buildTagEffect(tag.key, tag.args);
        if (effect != null) {
            activeTags.put(tag.key, effect);
        }
    }

    private static boolean isKnownTag(String key) {
        return switch (key) {
            case "w", "s", "x", "q", "p", "j", "d", "c", "k", "t",
                    "b", "o", "v", "z", "m", "f",
                    "n", "g", "l", "h", "i", "u",
                    "e", "y", "a", "F", "A", "B",
                    "S", "H", "P", "I", "T", "E", "O", "C", "M", "G" -> true;
            default -> false;
        };
    }

    private static TagEffect buildTagEffect(String key, List<String> args) {
        if (key.startsWith("#")) {
            int color = parseColor(key, 0xFFFFFFFF);
            return TagEffect.color((idx, len, time, base) -> (base & 0xFF000000) | (color & 0x00FFFFFF));
        }
        return switch (key) {
            case "w" -> TagEffect.position(new WaveEffect(
                    argFloat(args, 0, 2.0f), argFloat(args, 1, 3.0f), argFloat(args, 2, 0.5f)));
            case "s" -> TagEffect.position(new HorizontalWaveEffect(
                    argFloat(args, 0, 2.0f), argFloat(args, 1, 3.0f), argFloat(args, 2, 0.5f)));
            case "x" -> {
                float ax = argFloat(args, 0, 1.5f);
                float ay = argFloat(args, 1, 2.0f);
                float sp = argFloat(args, 2, 2.5f);
                float ph = argFloat(args, 3, 0.5f);
                yield TagEffect.positions(List.of(new HorizontalWaveEffect(ax, sp, ph), new WaveEffect(ay, sp, ph)));
            }
            case "q" -> TagEffect.position(new ShapeWaveEffect(
                    argFloat(args, 0, 1.4f), argFloat(args, 1, 4.0f), argFloat(args, 2, 1.1f), Waveform.SQUARE));
            case "p" -> TagEffect.position(new ShapeWaveEffect(
                    argFloat(args, 0, 1.8f), argFloat(args, 1, 2.5f), argFloat(args, 2, 0.6f), Waveform.SAW));
            case "j" -> {
                float sp = argFloat(args, 0, 1.2f);
                float ch = argFloat(args, 1, 0.25f);
                int col = argColor(args, 2, 0xFFFF0055);
                yield new TagEffect(List.of(new GlitchPositionEffect(sp, 1.0f)),
                        List.of(new GlitchEffect(sp, ch, col)), List.of(), List.of(), List.of(), List.of(), List.of(),
                        0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "d" -> TagEffect.position(new DropInEffect(
                    argFloat(args, 0, 10.0f), argFloat(args, 1, 8.0f), argFloat(args, 2, 2.0f)));
            case "c" -> new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, argFloat(args, 0, 14.0f), argFloat(args, 1, -1.57f), -1, -1);
            case "k" -> new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, Math.max(1, Math.round(argFloat(args, 0, 30.0f))), -1);
            case "t" -> new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, Math.max(1, Math.round(argFloat(args, 0, 3.0f))));
            case "b" -> TagEffect.position(new BounceEffect(
                    argFloat(args, 0, 3.0f), argFloat(args, 1, 3.5f), argFloat(args, 2, 0.5f)));
            case "o" -> TagEffect.position(new OrbitEffect(
                    argFloat(args, 0, 2.0f), argFloat(args, 1, 2.0f), argFloat(args, 2, 3.5f), argFloat(args, 3, 0.5f)));
            case "v" -> TagEffect.rotation(new PendulumEffect(
                    argFloat(args, 0, 18.0f), argFloat(args, 1, 3.5f), argFloat(args, 2, 0.5f)));
            case "z" -> TagEffect.scale(new PulseScaleEffect(
                    argFloat(args, 0, 0.8f), argFloat(args, 1, 1.25f), argFloat(args, 2, 3.5f), argFloat(args, 3, 0.5f)));
            case "m" -> TagEffect.position(new TrembleEffect(
                    argFloat(args, 0, 1.0f), argFloat(args, 1, 1.5f)));
            case "f" -> TagEffect.position(new FloatEffect(
                    argFloat(args, 0, 1.2f), argFloat(args, 1, 1.8f), argFloat(args, 2, 2.2f), argFloat(args, 3, 0.6f)));
            case "n" -> TagEffect.color(new RainbowCycleEffect(
                    argFloat(args, 0, 2.2f), argFloat(args, 1, 0.08f), argFloat(args, 2, 1.0f), argFloat(args, 3, 0.55f)));
            case "g" -> buildGradientTag(args);
            case "l" -> new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    argColor(args, 0, 0xFF000000), Math.max(1, Math.round(argFloat(args, 1, 1.0f))),
                    0, 0, 0.0f, 0.0f, -1, -1);
            case "h" -> new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, argColorWithAlpha(args, 0, 0x8000FFFF), Math.max(1, Math.round(argFloat(args, 1, 2.0f))),
                    0.0f, 0.0f, -1, -1);
            case "i" -> TagEffect.color(new SparkleShaderEffect(
                    argFloat(args, 1, 4.0f), argFloat(args, 2, 0.7f), argColor(args, 0, 0xFFFFFFFF)));
            case "u" -> TagEffect.color(new SmoothColorNoiseEffect(
                    argFloat(args, 0, 28.0f), argFloat(args, 1, 2.5f), argFloat(args, 2, 0.6f)));
            case "e" -> TagEffect.glow(new PulseGlowEffect(
                    argColorWithAlpha(args, 0, 0xA000FFFF), Math.max(1, Math.round(argFloat(args, 1, 2.0f))),
                    argFloat(args, 2, 3.0f), argFloat(args, 3, 0.4f)));
            case "y" -> TagEffect.color(new ShimmerEffect(
                    argColor(args, 0, 0xFFFFFFFF), argFloat(args, 1, 0.9f), argFloat(args, 2, 0.25f), argFloat(args, 3, 0.8f)));
            case "a" -> {
                int neonCol = argColor(args, 0, 0xFF00FFAA);
                float sp = argFloat(args, 1, 2.5f);
                float chance = argFloat(args, 2, 0.10f);
                yield new TagEffect(List.of(), List.of(new NeonFlickerEffect(neonCol, sp, chance)),
                        List.of(), List.of(), List.of(new PulseGlowEffect((neonCol & 0x00FFFFFF) | 0x70000000, 2, sp * 0.5f, 0.25f)),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "F" -> {
                FireEffect fire = new FireEffect(argFloat(args, 0, 3.5f), argFloat(args, 1, 0.5f));
                yield new TagEffect(List.of(fire), List.of(fire), List.of(), List.of(), List.of(),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "A" -> {
                AuroraEffect aurora = new AuroraEffect(argFloat(args, 0, 2.2f), argFloat(args, 1, 0.4f));
                yield new TagEffect(List.of(), List.of(aurora), List.of(), List.of(), List.of(aurora),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "B" -> {
                BreatheColorEffect breathe = new BreatheColorEffect(
                        argColor(args, 0, 0xFF3366AA), argColor(args, 1, 0xFFFFFFFF),
                        argFloat(args, 2, 2.5f), argFloat(args, 3, 0.15f));
                yield new TagEffect(List.of(), List.of(breathe), List.of(), List.of(breathe), List.of(breathe),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "S" -> {
                SpringBounceEffect spring = new SpringBounceEffect(
                        argFloat(args, 0, 3.5f), argFloat(args, 1, 3.5f), argFloat(args, 2, 0.5f));
                yield new TagEffect(List.of(spring), List.of(), List.of(), List.of(spring), List.of(),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "H" -> {
                HelixEffect helix = new HelixEffect(
                        argFloat(args, 0, 3.0f), argFloat(args, 1, 3.0f), argFloat(args, 2, 0.55f));
                yield new TagEffect(List.of(helix), List.of(helix), List.of(), List.of(helix), List.of(),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "P" -> {
                HeartbeatEffect hb = new HeartbeatEffect(argFloat(args, 0, 1.0f), argFloat(args, 1, 1.2f));
                yield new TagEffect(List.of(), List.of(hb), List.of(), List.of(hb), List.of(),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "I" -> {
                ImpactSlamEffect slam = new ImpactSlamEffect(
                        argFloat(args, 0, 2.6f), argFloat(args, 1, 7.0f), argFloat(args, 2, 2.0f));
                yield new TagEffect(List.of(slam), List.of(), List.of(), List.of(slam), List.of(),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "T" -> TagEffect.scale(new TwistFlipEffect(argFloat(args, 0, 3.0f), argFloat(args, 1, 0.4f)));
            case "E" -> {
                ElectricSparkEffect elec = new ElectricSparkEffect(argFloat(args, 0, 1.5f), argFloat(args, 1, 0.14f));
                yield new TagEffect(List.of(elec), List.of(elec), List.of(), List.of(), List.of(elec),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "O" -> {
                PrismaticOutlineEffect prism = new PrismaticOutlineEffect(
                        argFloat(args, 0, 2.0f), argFloat(args, 1, 0.1f), Math.max(1, Math.round(argFloat(args, 2, 1.0f))));
                yield new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(prism),
                        List.of(prism), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "C" -> {
                CyberScanlineEffect cyber = new CyberScanlineEffect(
                        argColor(args, 0, 0xFF0099CC), argColor(args, 1, 0xFFAAFFFF), argFloat(args, 2, 1.2f));
                yield new TagEffect(List.of(), List.of(cyber), List.of(), List.of(), List.of(cyber),
                        List.of(), List.of(), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            case "M" -> TagEffect.color(new MetallicShimmerEffect(
                    argColor(args, 0, 0xFF886611), argColor(args, 1, 0xFFFFCC33),
                    argColor(args, 2, 0xFFFFFFFF), argFloat(args, 3, 1.0f)));
            case "G" -> {
                GhostAfterimageEffect ghost = new GhostAfterimageEffect(
                        argFloat(args, 0, 2.0f), argFloat(args, 1, 1.5f),
                        argFloat(args, 2, 2.5f), argFloat(args, 3, 0.5f), 3, 0.08f);
                yield new TagEffect(List.of(ghost), List.of(ghost), List.of(), List.of(), List.of(),
                        List.of(), List.of(ghost), 0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
            }
            default -> null;
        };
    }

    private static TagEffect buildGradientTag(List<String> args) {
        List<Integer> colors = new ArrayList<>();
        float speed = 2.5f;
        float phase = 0.4f;
        for (String a : args) {
            if (a.startsWith("#") || a.startsWith("0x") || a.startsWith("0X")) {
                colors.add(parseColor(a, 0xFFFFFFFF));
            } else {
                try {
                    if (colors.size() >= 2 && speed == 2.5f) {
                        speed = Float.parseFloat(a);
                    } else if (colors.size() >= 2) {
                        phase = Float.parseFloat(a);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        if (colors.isEmpty()) {
            return TagEffect.color(new DynamicGradientEffect(0xFF00FFFF, 0xFFFF00FF, speed, phase));
        }
        if (colors.size() == 1) {
            int c = colors.get(0);
            return TagEffect.color(new DynamicGradientEffect(c, 0xFFFFFFFF, speed, phase));
        }
        if (colors.size() == 2) {
            return TagEffect.color(new DynamicGradientEffect(colors.get(0), colors.get(1), speed, phase));
        }
        return TagEffect.color(new DynamicMultiGradientEffect(colors, speed, phase));
    }

    private static float argFloat(List<String> args, int idx, float def) {
        if (idx >= args.size()) return def;
        try {
            return Float.parseFloat(args.get(idx));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int argColor(List<String> args, int idx, int def) {
        if (idx >= args.size()) return def;
        return parseColor(args.get(idx), def);
    }

    private static int argColorWithAlpha(List<String> args, int idx, int def) {
        if (idx >= args.size()) return def;
        int parsed = parseColor(args.get(idx), def);
        return (parsed & 0xFF000000) == 0 ? (parsed | 0x80000000) : parsed;
    }

    private static int parseColor(String s, int def) {
        try {
            String hex = s.startsWith("#") ? s.substring(1)
                    : (s.startsWith("0x") || s.startsWith("0X")) ? s.substring(2) : s;
            long val = Long.parseLong(hex, 16);
            if (hex.length() <= 6) {
                return (int) (val | 0xFF000000L);
            }
            return (int) val;
        } catch (Exception e) {
            return def;
        }
    }

    private record RawChar(int codePoint, Style style) {}

    private record TagParseResult(String key, boolean isResetAll, boolean isExplicitClose, List<String> args, int nextIndex) {}

    private record TagEffect(
            List<PositionEffect> positions,
            List<ColorEffect> colors,
            List<RotationEffect> rotations,
            List<ScaleEffect> scales,
            List<GlowEffect> glows,
            List<OutlineEffect> outlines,
            List<GhostAfterimageEffect> afterimages,
            int outlineColor,
            int outlineRadius,
            int glowColor,
            int glowRadius,
            float circleRadius,
            float circleStartAngle,
            int scrambleTicks,
            int typewriterDelayTicks
    ) {
        static TagEffect position(PositionEffect p) {
            return positions(List.of(p));
        }

        static TagEffect positions(List<PositionEffect> ps) {
            return new TagEffect(ps, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
        }

        static TagEffect color(ColorEffect c) {
            return new TagEffect(List.of(), List.of(c), List.of(), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
        }

        static TagEffect rotation(RotationEffect r) {
            return new TagEffect(List.of(), List.of(), List.of(r), List.of(), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
        }

        static TagEffect scale(ScaleEffect s) {
            return new TagEffect(List.of(), List.of(), List.of(), List.of(s), List.of(), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
        }

        static TagEffect glow(GlowEffect g) {
            return new TagEffect(List.of(), List.of(), List.of(), List.of(), List.of(g), List.of(), List.of(),
                    0, 0, 0, 0, 0.0f, 0.0f, -1, -1);
        }
    }

    public record TagEffectSnapshot(
            List<PositionEffect> positions,
            List<ColorEffect> colors,
            List<RotationEffect> rotations,
            List<ScaleEffect> scales,
            List<GlowEffect> glows,
            List<OutlineEffect> outlines,
            List<GhostAfterimageEffect> afterimages,
            int outlineColor,
            int outlineRadius,
            int glowColor,
            int glowRadius,
            float circleRadius,
            float circleStartAngle,
            int scrambleTicks,
            int typewriterDelayTicks
    ) {
        public static final TagEffectSnapshot EMPTY = new TagEffectSnapshot(
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                0, 0, 0, 0, 0.0f, 0.0f, -1, -1);

        public boolean isEmpty() {
            return positions.isEmpty() && colors.isEmpty() && rotations.isEmpty()
                    && scales.isEmpty() && glows.isEmpty() && outlines.isEmpty() && afterimages.isEmpty()
                    && outlineRadius <= 0 && glowRadius <= 0 && circleRadius == 0.0f
                    && scrambleTicks < 0 && typewriterDelayTicks < 0;
        }

        static TagEffectSnapshot from(Iterable<TagEffect> effects) {
            List<PositionEffect> pos = new ArrayList<>();
            List<ColorEffect> col = new ArrayList<>();
            List<RotationEffect> rot = new ArrayList<>();
            List<ScaleEffect> scl = new ArrayList<>();
            List<GlowEffect> glw = new ArrayList<>();
            List<OutlineEffect> out = new ArrayList<>();
            List<GhostAfterimageEffect> aft = new ArrayList<>();
            int outC = 0, outR = 0, glwC = 0, glwR = 0, scr = -1, tw = -1;
            float cirR = 0.0f, cirA = 0.0f;

            for (TagEffect e : effects) {
                pos.addAll(e.positions);
                col.addAll(e.colors);
                rot.addAll(e.rotations);
                scl.addAll(e.scales);
                glw.addAll(e.glows);
                out.addAll(e.outlines);
                aft.addAll(e.afterimages);
                if (e.outlineRadius > 0) { outC = e.outlineColor; outR = e.outlineRadius; }
                if (e.glowRadius > 0) { glwC = e.glowColor; glwR = e.glowRadius; }
                if (e.circleRadius != 0.0f) { cirR = e.circleRadius; cirA = e.circleStartAngle; }
                if (e.scrambleTicks >= 0) scr = e.scrambleTicks;
                if (e.typewriterDelayTicks >= 0) tw = e.typewriterDelayTicks;
            }
            return new TagEffectSnapshot(
                    List.copyOf(pos), List.copyOf(col), List.copyOf(rot), List.copyOf(scl),
                    List.copyOf(glw), List.copyOf(out), List.copyOf(aft),
                    outC, outR, glwC, glwR, cirR, cirA, scr, tw);
        }
    }

    public record Glyph(int codePoint, Style style, TagEffectSnapshot effects) {
        public String asString() {
            return new String(Character.toChars(codePoint));
        }
    }

    public record ParsedText(List<Glyph> glyphs, String plainText, boolean hasAnimations) {}
}
