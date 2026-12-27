package com.tyami.watelib.effect;

import java.util.ArrayList;
import java.util.List;

/**
 * A multi-color gradient whose interpolation position oscillates per character over time.
 */
public record DynamicMultiGradientEffect(List<Integer> colors, float speed, float phaseOffset) implements ColorEffect {

    public DynamicMultiGradientEffect {
        if (colors == null || colors.isEmpty()) {
            throw new IllegalArgumentException("DynamicMultiGradientEffect requires at least one color.");
        }
        List<Integer> normalized = new ArrayList<>(colors.size());
        for (int c : colors) {
            normalized.add((c & 0xFF000000) == 0 ? c | 0xFF000000 : c);
        }
        colors = List.copyOf(normalized);
    }

    public DynamicMultiGradientEffect(float speed, float phaseOffset, int... colors) {
        this(toList(colors), speed, phaseOffset);
    }

    private static List<Integer> toList(int[] colors) {
        if (colors == null || colors.length == 0) {
            throw new IllegalArgumentException("DynamicMultiGradientEffect requires at least one color.");
        }
        List<Integer> list = new ArrayList<>(colors.length);
        for (int c : colors) {
            list.add(c);
        }
        return list;
    }

    @Override
    public int color(int index, int length, float time, int baseColor) {
        float t = (float) ((Math.sin(time * speed + index * phaseOffset) + 1.0) * 0.5);
        return MultiGradientEffect.interpolate(colors, t);
    }
}
