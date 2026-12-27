package com.tyami.watelib.mixin;

import com.tyami.watelib.text.InlineTagParser;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Preserves {@code §§} inline animation tags when vanilla {@link StringDecomposer}
 * decomposes formatted strings into {@link net.minecraft.util.FormattedCharSequence}.
 */
@Mixin(StringDecomposer.class)
public abstract class StringDecomposerMixin {
    @Inject(
            method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void watelib$preserveInlineTags(
            String text,
            int skip,
            Style currentStyle,
            Style defaultStyle,
            FormattedCharSink sink,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!InlineTagParser.containsTags(text)) {
            return;
        }
        int len = text.length();
        Style style = currentStyle;
        for (int i = skip; i < len; ++i) {
            char c = text.charAt(i);
            if (c == '§') {
                if (i + 1 >= len) {
                    break;
                }
                char next = text.charAt(i + 1);
                if (next == '§') {
                    // Emit both section signs untouched so FontMixin / InlineTagParser can handle them
                    if (!sink.accept(i, style, '§') || !sink.accept(i + 1, style, '§')) {
                        cir.setReturnValue(false);
                        return;
                    }
                    ++i;
                    continue;
                }
                ChatFormatting fmt = ChatFormatting.getByCode(next);
                if (fmt != null) {
                    style = fmt == ChatFormatting.RESET ? defaultStyle : style.applyLegacyFormat(fmt);
                }
                ++i;
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 >= len) {
                    if (!sink.accept(i, style, 65533)) {
                        cir.setReturnValue(false);
                        return;
                    }
                    break;
                }
                char low = text.charAt(i + 1);
                if (Character.isLowSurrogate(low)) {
                    if (!sink.accept(i, style, Character.toCodePoint(c, low))) {
                        cir.setReturnValue(false);
                        return;
                    }
                    ++i;
                } else if (!sink.accept(i, style, 65533)) {
                    cir.setReturnValue(false);
                    return;
                }
            } else if (!sink.accept(i, style, c)) {
                cir.setReturnValue(false);
                return;
            }
        }
        cir.setReturnValue(true);
    }
}
