# waveTextLib 1.0.7

`waveTextLib` is a text and synchronized player animation library for Minecraft Java Edition 1.20.1 Forge. It is authored by **tyamizumoti** and does not know about rarity systems or any other gameplay mod.

## Environment and installation

- Minecraft 1.20.1
- Forge 47.x
- Java 17

Build the library with `./gradlew build`, then put the generated jar in the client `mods` directory. A consuming mod can also depend on the published jar from its Maven repository.

## Basic usage

```java
AnimatedText text = AnimatedText.of("Hello World")
        .wave(3.0f, 0.10f, 0.50f)
        .gradient(0x00FFFF, 0xFF00FF)
        .gradientSpeed(1.0f)
        .gradientPhase(0.50f);

// In a Screen#render method:
text.render(guiGraphics, x, y);
// Or pass deterministic elapsed seconds (useful for tests/replays):
text.render(guiGraphics, x, y, animationTime);
```

`wave(amplitude, speed, phaseOffset)` applies a smooth sine-based Y offset to every code point. Fractional pose translation prevents whole-pixel snapping. The X cursor advances using Minecraft's `Font.width`, so glyph widths are not hard-coded. `gradient(a, b)` creates a left-to-right gradient. Calling `gradientSpeed` and `gradientPhase` on that gradient turns it into a time-varying per-character color wave. For direct control, use `dynamicGradient(a, b, speed, phaseOffset)`.

`getWidth()` (or `getWidth(Font)`) can be used for centering. Colors may be supplied as RGB (`0xRRGGBB`) or ARGB (`0xAARRGGBB`); RGB values receive opaque alpha.

## Translations and variables

Literal text remains available through `AnimatedText.of(String)` and is never treated as a translation key. For localized text, use `translatable` (or its alias `translated`):

```java
AnimatedText welcome = AnimatedText.translatable("mymod.welcome", playerName)
        .wave(3.0f, 0.10f, 0.50f);
```

With `assets/mymod/lang/en_us.json` containing `"mymod.welcome": "Welcome, %s!"` and `ja_jp.json` containing `"mymod.welcome": "ようこそ、%sさん！"`, Minecraft resolves the correct language and substitutes the argument. Translation arguments use Minecraft's normal Component formatting rules and can include other Components. A prebuilt `Component` can also be passed to `AnimatedText.fromComponent(component)`.

1.0.5 keeps the complete 1.0.4 API and adds opt-in synchronized player animations while preserving existing text behavior.
1.0.4 fixes entrance/reveal timing when text is rendered
repeatedly by an item or tooltip provider. Typewriter, `dropIn`, and `scrambleResolve` now
start when that text is first shown instead of inheriting the world's total age. All previous
methods remain backward compatible.

1.0.2 additions include horizontal motion (`sway`, `waveXY`), directional gradients,
partial ranges (`range`), per-glyph rotation, typewriter reveal, outline/glow layers,
glitch colouring, and independent animated tooltip lines. See `API_USAGE_ja.txt` for
the user guide and `API_USAGE_en.txt` for an AI-oriented API reference. All 1.0.1
methods remain backward compatible.

When supplying time yourself, use continuous elapsed seconds. A `Screen#render` `partialTick` alone is not an animation clock because it resets every tick. Tooltip and selected-item-name HUD rendering are intentionally left to the consuming client mod; if replacing a vanilla tooltip from `RenderTooltipEvent.Pre`, cancel that event after drawing to avoid duplicate text.

## Example

`com.tyami.watelib.example.WaveTextExample` contains a copyable GUI example:

```java
WaveTextExample.render(guiGraphics, x, y, animationTime);
```

## Custom shaders (1.0.7)

Opt-in custom shaders for quads, textures, and rendered text — `lineglow`, scanlines,
hologram, glitch, `cosmic_blade`, `aurora`, `cherenkov`, `infinity_cosmos`, `void_field`,
`gmb_glitch`, plasma, fire, electric, starfield, portal, blackhole, and more, plus `text_*`
glyph shaders. See **[SHADERS.md](SHADERS.md)**.

```java
ShaderRenderer.renderQuad(graphics, x, y, w, h, ShaderStyles.lineglow());
ShaderRenderer.renderText(graphics, "Hello", x, y, ShaderStyles.textLineglow());
AnimatedText.of("Hello").shader(ShaderStyles.textCosmic()).render(graphics, x, y);
```

Everything is additive; existing rendering is unchanged when no shader is requested.

## Extending the library

Position and color effects are separate. New effects can implement `PositionEffect` or
`ColorEffect`. Existing `PositionEffect` implementations remain valid; `xOffset` has a
default implementation for horizontal effects.

## License and attribution

The project metadata credits **tyamizumoti** as author. See `LICENSE.txt` for the current project license.
