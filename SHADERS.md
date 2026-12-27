# waveTextLib custom shaders

Everything here is **opt-in and additive**. Existing `AnimatedText`, render types,
inline tags, item rendering, colors, positions, and rendering output are unchanged
unless you explicitly call one of the new shader APIs. Same code in, same pixels
out; upgrading never alters old rendering. Backwards compatibility is preserved.

## One-call rendering

```java
import com.tyami.watelib.shader.ShaderRenderer;
import com.tyami.watelib.shader.ShaderStyle;
import com.tyami.watelib.shader.ShaderStyles;

// Shader panel / quad
ShaderRenderer.renderQuad(graphics, x, y, width, height, ShaderStyles.lineglow());
ShaderRenderer.renderQuad(graphics, x, y, width, height, ShaderStyles.lineglow(0x66E0FF, 0x1A7BFF));
ShaderRenderer.renderQuad(graphics, x, y, width, height,
        ShaderStyles.cosmicBlade().withSpeed(1.2f).withIntensity(1.5f));

// Sample any texture as Sampler0
ShaderRenderer.renderTexture(graphics, x, y, width, height, myTexture, ShaderStyles.cosmicBlade());

// Text shader (custom shader applied to rendered glyphs)
ShaderRenderer.renderText(graphics, "Hello shader", x, y, ShaderStyles.textLineglow());
ShaderRenderer.renderText(graphics, "Hello shader", x, y, ShaderStyles.textCosmic(), 0xFFFFFFFF, time);
```

Simple quad shader name:

```java
ShaderRenderer.renderQuad(graphics, x, y, w, h, "lineglow");
```

Deterministic replays: pass `float timeSeconds` to overloads that accept `time`.
Default overloads use `ShaderRenderer.elapsedSeconds()`.

## AnimatedText

```java
AnimatedText.of("COSMIC TEXT")
        .wave(1.5f, 0.1f, 0.4f)
        .shader(ShaderStyles.textCosmic())
        .render(graphics, x, y, time);
```

Convenience methods:

```java
AnimatedText.of("LINEGLOW").shaderLineglow().render(graphics, x, y);
AnimatedText.of("LINEGLOW").shaderLineglow(0x66E0FF, 0x1A7BFF);
AnimatedText.of("COSMIC").shaderCosmic();
AnimatedText.of("AURORA").shaderAurora();
AnimatedText.of("RAINBOW").shaderRainbow();
AnimatedText.of("GLITCH").shaderGlitch();
AnimatedText.of("NEON").shaderNeon(0x66E0FF);
AnimatedText.of("SHIMMER").shaderShimmer();
AnimatedText.of("HOLOGRAM").shaderHologram();
AnimatedText.of("FIRE").shaderFire();
```

`clearShader()` returns to the original rendering path. `shader(String name)`
accepts a registered `text_*` shader name; `shader(ShaderStyle)` accepts full
customization.

## ShaderStyle

```java
ShaderStyle style = ShaderStyle.of("lineglow")   // shader name
        .withSpeed(1.5f)                         // animation speed
        .withIntensity(1.2f)                     // strength
        .withScale(1.4f)                         // pattern scale
        .withPhase(0.25f)                        // phase offset
        .withColor(0x66E0FF)                     // RGB or ARGB
        .withColor2(0x1A7BFF)
        .withColor3(0xFFFFFF)
        .withAlpha(0.9f);

ShaderStyle textStyle = ShaderStyles.textLineglow(0x66E0FF, 0x1A7BFF)
        .withSpeed(1.5f)
        .withIntensity(1.2f);
```

Colors accept `0xRRGGBB` or `0xAARRGGBB`; RGB values receive opaque alpha.
Records are immutable; `withX` returns a copy.

## Built-in shaders

```java
ShaderRenderer.shaders();      // every shipped shader name
ShaderRenderer.quadShaders();  // quad-only
ShaderRenderer.textShaders();  // text_* glyph shaders
ShaderRenderer.isLoaded(name); // registered + loaded on this client
```

### `lineglow` + variations

- `lineglow` — scan lines + moving diagonal sweep
- `lineglow_dual` — counter-scrolling lines + dual color
- `lineglow_edge` — glowing border + inner scanline
- `scanline` — CRT scanlines + rolling bar
- `hologram` — fine scanlines + sweep + flicker
- `glitch` — horizontal glitch + corrupt lines
- `text_lineglow`, `text_scanline`, `text_hologram`, `text_glitch`, `text_neon`,
  `text_shimmer`, `text_fire`, `text_cosmic`, `text_aurora`, `text_rainbow`,
  `text_cherenkov`, `text_prismatic`, `text_dissolve`, plus `text_lineglow`
  presets

### Ported from Forlaism

The 遊戯者の剣 cosmic shader and friends, reusable anywhere:

- `cosmic_blade` — deep-space nebula + stars (originally on 遊戯者の剣)
- `aurora`
- `cherenkov`
- `infinity_cosmos`
- `void_field`
- `gmb_glitch`

`ShaderStyles.cosmicBlade()`, `ShaderStyles.aurora()`, `ShaderStyles.cherenkov()`,
`ShaderStyles.infinityCosmos()`, `ShaderStyles.voidField()`, `ShaderStyles.gmbGlitch()`.

### More shaders

- `plasma`, `rainbow`, `prismatic`, `noise`, `smoke`, `fire`, `electric`
- `neon_pulse`, `pulse_glow`, `radial_glow`, `vignette_glow`, `sweep`, `shimmer`
- `starfield`, `galaxy`, `blackhole`, `portal`, `matrix_rain`, `speed_lines`
- `grid_glow`, `laser`, `dissolve`, `pixelate`, `chromatic`, `warp`

## Test stick

The additive `watelib:shader_stick` item (creative tab) renders its title with a
custom shader and includes **one hover line per `text_*` shader** for quick
in-game testing. Nothing existing is replaced.

## Raw render types

```java
RenderType type = ShaderRenderer.renderType("cosmic_blade", myTexture);
RenderType type2 = ShaderRenderer.renderType(style, myTexture, time);
RenderType textType = ShaderRenderer.textRenderType(
        "text_lineglow", myFontTexture, Font.DisplayMode.NORMAL, true);
```

Quad render types use `POSITION_COLOR_TEX`. Text render types use
`POSITION_COLOR_TEX_LIGHTMAP`, matching vanilla `Font`. Parameters can also be
recorded directly:

```java
ShaderRenderTypes.setParams(type, style, time);
```

If a shader failed to load, `renderQuad` silently skips shader rendering and
`renderText` falls back to vanilla text; nothing else in waveTextLib is affected.
