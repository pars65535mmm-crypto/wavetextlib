package com.tyami.watelib.mixin;

import com.tyami.watelib.text.InlineAnimatedTextRenderer;
import com.tyami.watelib.text.InlineTagParser;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts {@link Font} rendering and width queries when text contains {@code §§} inline animation tags.
 * Plain text without {@code §§} bypasses this mixin with zero behavior change.
 */
@Mixin(Font.class)
public abstract class FontMixin {
    @Inject(
            method = "drawInBatch(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void watelib$drawAnimatedString(
            String text,
            float x,
            float y,
            int color,
            boolean dropShadow,
            Matrix4f matrix,
            MultiBufferSource buffer,
            Font.DisplayMode displayMode,
            int backgroundColor,
            int packedLightCoords,
            boolean bidirectional,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(text)) {
            return;
        }
        InlineTagParser.ParsedText parsed = InlineTagParser.parse(text);
        if (parsed.hasAnimations()) {
            cir.setReturnValue(InlineAnimatedTextRenderer.render(
                    (Font) (Object) this, parsed, x, y, color, dropShadow,
                    matrix, buffer, displayMode, backgroundColor, packedLightCoords));
        }
    }

    @Inject(
            method = "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void watelib$drawAnimatedSequence(
            FormattedCharSequence text,
            float x,
            float y,
            int color,
            boolean dropShadow,
            Matrix4f matrix,
            MultiBufferSource buffer,
            Font.DisplayMode displayMode,
            int backgroundColor,
            int packedLightCoords,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(text)) {
            return;
        }
        InlineTagParser.ParsedText parsed = InlineTagParser.parse(text);
        if (parsed.hasAnimations()) {
            cir.setReturnValue(InlineAnimatedTextRenderer.render(
                    (Font) (Object) this, parsed, x, y, color, dropShadow,
                    matrix, buffer, displayMode, backgroundColor, packedLightCoords));
        }
    }

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void watelib$widthString(String text, CallbackInfoReturnable<Integer> cir) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(text)) {
            return;
        }
        String stripped = InlineTagParser.stripTags(text);
        if (!InlineTagParser.containsTags(stripped)) {
            cir.setReturnValue(((Font) (Object) this).width(stripped));
        }
    }

    @Inject(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("HEAD"), cancellable = true)
    private void watelib$widthSequence(FormattedCharSequence text, CallbackInfoReturnable<Integer> cir) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(text)) {
            return;
        }
        FormattedCharSequence stripped = InlineTagParser.stripTags(text);
        if (!InlineTagParser.containsTags(stripped)) {
            cir.setReturnValue(((Font) (Object) this).width(stripped));
        }
    }
}
