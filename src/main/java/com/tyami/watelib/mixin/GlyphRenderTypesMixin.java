package com.tyami.watelib.mixin;

import com.tyami.watelib.shader.ShaderRenderTypes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds an opt-in shader render-type override on top of vanilla glyph render
 * types. With no active {@code ShaderRenderContext} scope, {@code select}
 * returns exactly what vanilla would return; nothing changes for existing text.
 */
@Mixin(GlyphRenderTypes.class)
public abstract class GlyphRenderTypesMixin {

    @Inject(method = "createForIntensityTexture", at = @At("RETURN"))
    private static void watelib$recordIntensityPage(ResourceLocation location, CallbackInfoReturnable<GlyphRenderTypes> cir) {
        ShaderRenderTypes.recordGlyphPage(cir.getReturnValue(), location, true);
    }

    @Inject(method = "createForColorTexture", at = @At("RETURN"))
    private static void watelib$recordColorPage(ResourceLocation location, CallbackInfoReturnable<GlyphRenderTypes> cir) {
        ShaderRenderTypes.recordGlyphPage(cir.getReturnValue(), location, false);
    }

    @Inject(method = "select", at = @At("RETURN"), cancellable = true)
    private void watelib$applyShaderRenderType(Font.DisplayMode mode, CallbackInfoReturnable<RenderType> cir) {
        RenderType replacement = ShaderRenderTypes.replaceGlyphRenderType((GlyphRenderTypes) (Object) this, mode, cir.getReturnValue());
        if (replacement != null) {
            cir.setReturnValue(replacement);
        }
    }
}
