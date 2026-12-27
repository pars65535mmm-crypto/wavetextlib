package com.tyami.watelib.effect;

import java.util.List;

/** Multi-colour gradient with a selectable traversal direction. */
public record DirectionalGradientEffect(List<Integer> colors, GradientDirection direction) implements ColorEffect {
    public DirectionalGradientEffect {
        if (colors == null || colors.isEmpty()) throw new IllegalArgumentException("At least one color is required.");
        colors = List.copyOf(colors);
        if (direction == null) direction = GradientDirection.LEFT_TO_RIGHT;
    }

    @Override public int color(int index, int length, float time, int baseColor) {
        float p = length <= 1 ? 0.0f : (float) index / (length - 1);
        return MultiGradientEffect.interpolate(colors, position(p));
    }

    private float position(float p) {
        return switch (direction) {
            case RIGHT_TO_LEFT -> 1.0f - p;
            case CENTER_OUT -> Math.abs(p * 2.0f - 1.0f);
            case OUTSIDE_IN -> 1.0f - Math.abs(p * 2.0f - 1.0f);
            case LEFT_TO_RIGHT -> p;
        };
    }
}
