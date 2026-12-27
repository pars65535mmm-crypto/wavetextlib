package com.tyami.watelib.shader;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import java.util.ArrayList;
import java.util.List;

/** Thread-local rendering context; only code that pushes a scope changes rendering. */
public final class ShaderRenderContext {
    private ShaderRenderContext() {}

    public record Scope(ShaderStyle style, float time, List<RenderType> usedRenderTypes) {}

    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<>();

    public static Scope current() { return CURRENT.get(); }

    /** Pushes a new scope; returns the previously active scope for {@link #pop(Scope)}. */
    public static Scope push(ShaderStyle style, float time) {
        Scope previous = CURRENT.get();
        CURRENT.set(new Scope(style == null ? ShaderStyle.of("lineglow") : style, time, new ArrayList<>()));
        return previous;
    }

    /** Pops the current scope, restoring the previously active scope (or none). */
    public static void pop(Scope previous) {
        if (previous == null) CURRENT.remove(); else CURRENT.set(previous);
    }

    /** Runs {@code body} with shader rendering active; restores prior state afterwards. */
    public static void run(ShaderStyle style, float time, Runnable body) {
        Scope previous = push(style, time);
        try {
            body.run();
        } finally {
            pop(previous);
        }
    }

    public static void flushUsed(MultiBufferSource.BufferSource bufferSource) {
        Scope scope = CURRENT.get();
        ShaderRenderTypes.flushUsed(scope, bufferSource);
    }
}
