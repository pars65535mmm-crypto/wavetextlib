package com.tyami.watelib.effect;

import java.util.ArrayList;
import java.util.List;

/**
 * A linear gradient supporting multiple colors (2 or more, e.g. red -> black -> blue).
 */
public record MultiGradientEffect(List<Integer> colors) implements ColorEffect {

    public MultiGradientEffect {
        if (colors == null || colors.isEmpty()) {
            throw new IllegalArgumentException("MultiGradientEffect requires at least one color.");
        }
        // Normalize alpha and store immutable copy
        List<Integer> normalized = new ArrayList<>(colors.size());
        for (int c : colors) {
            normalized.add((c & 0xFF000000) == 0 ? c | 0xFF000000 : c);
        }
        colors = List.copyOf(normalized);
    }

    public MultiGradientEffect(int... colors) {
        this(toList(colors));
    }

    private static List<Integer> toList(int[] colors) {
        if (colors == null || colors.length == 0) {
            throw new IllegalArgumentException("MultiGradientEffect requires at least one color.");
        }
        List<Integer> list = new ArrayList<>(colors.length);
        for (int c : colors) {
            list.add(c);
        }
        return list;
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        float t = length <= 1 ? 0.0f : (float) index / (length - 1);
        return interpolate(colors, t);
    }

    public static int interpolate(List<Integer> colors, float t) {
        if (colors == null || colors.isEmpty()) {
            return 0xFFFFFFFF;
        }
        if (colors.size() == 1) {
            return colors.get(0);
        }
        t = Math.max(0.0f, Math.min(1.0f, t));
        int segments = colors.size() - 1;
        float scaledT = t * segments;
        int index = (int) scaledT;
        if (index >= segments) {
            return colors.get(segments);
        }
        float localT = scaledT - index;
        return GradientEffect.interpolate(colors.get(index), colors.get(index + 1), localT);
    }
}
