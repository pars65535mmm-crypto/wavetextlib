package com.tyami.watelib.mixin;

import com.tyami.watelib.text.InlineAnimatedTextRenderer;
import com.tyami.watelib.text.InlineTagParser;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures {@link StringSplitter#stringWidth} ignores {@code §§} inline animation tags
 * so tooltips, books, bossbars, and wrapped text compute accurate widths.
 */
@Mixin(StringSplitter.class)
public abstract class StringSplitterMixin {
    @Inject(method = "stringWidth(Ljava/lang/String;)F", at = @At("HEAD"), cancellable = true)
    private void watelib$stringWidthStr(String content, CallbackInfoReturnable<Float> cir) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(content)) {
            return;
        }
        String stripped = InlineTagParser.stripTags(content);
        if (!InlineTagParser.containsTags(stripped)) {
            cir.setReturnValue(((StringSplitter) (Object) this).stringWidth(stripped));
        }
    }

    @Inject(method = "stringWidth(Lnet/minecraft/util/FormattedCharSequence;)F", at = @At("HEAD"), cancellable = true)
    private void watelib$stringWidthSeq(FormattedCharSequence content, CallbackInfoReturnable<Float> cir) {
        if (InlineAnimatedTextRenderer.isRendering() || !InlineTagParser.containsTags(content)) {
            return;
        }
        FormattedCharSequence stripped = InlineTagParser.stripTags(content);
        if (!InlineTagParser.containsTags(stripped)) {
            cir.setReturnValue(((StringSplitter) (Object) this).stringWidth(stripped));
        }
    }

    @Inject(method = "stringWidth(Lnet/minecraft/network/chat/FormattedText;)F", at = @At("HEAD"), cancellable = true)
    private void watelib$stringWidthFormattedText(FormattedText content, CallbackInfoReturnable<Float> cir) {
        if (InlineAnimatedTextRenderer.isRendering() || content == null) {
            return;
        }
        if (!InlineTagParser.containsTags(content.getString())) {
            return;
        }
        FormattedCharSequence seq = sink -> StringDecomposer.iterateFormatted(content, Style.EMPTY, sink);
        FormattedCharSequence stripped = InlineTagParser.stripTags(seq);
        if (!InlineTagParser.containsTags(stripped)) {
            cir.setReturnValue(((StringSplitter) (Object) this).stringWidth(stripped));
        }
    }
}
