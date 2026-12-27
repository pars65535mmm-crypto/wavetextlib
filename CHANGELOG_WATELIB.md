# waveTextLib 1.0.7

- Added an opt-in custom shader API in `com.tyami.watelib.shader`:
  `ShaderRenderer`, `ShaderStyle`, `ShaderStyles`, `ShaderRenderTypes`, `ShaderRegistry`.
- Added `renderQuad`, `renderTexture`, `renderText`, and raw render-type access; renderable
  from any client screen / HUD / world-space GUI context using a `GuiGraphics` / `MultiBufferSource`.
- Added `shader_stick` test item (one hover line per `text_*` shader + custom shader title).
- Added 37 quad shaders + 13 `text_*` glyph shaders. Highlights: `lineglow`, `lineglow_dual`,
  `lineglow_edge`, `scanline`, `hologram`, `glitch`, `plasma`, `rainbow`, `fire`, `electric`,
  `starfield`, `shimmer`, `portal`, `blackhole`, `matrix_rain`, `grid_glow`, `speed_lines`,
  `prismatic`, `laser`, `pulse_glow`, `sweep`, `noise`, `smoke`, `galaxy`, `warp`, `dissolve`,
  `pixelate`, `chromatic`, `vignette_glow`, `radial_glow`, `neon_pulse`.
- Ported shaders from Forlaism: `cosmic_blade` (遊戯者の剣), `aurora`, `cherenkov`,
  `infinity_cosmos`, `void_field`, `gmb_glitch`.
- Added `AnimatedText.shader(...)`, `shaderLineglow`, `shaderCosmic`, `shaderAurora`,
  `shaderRainbow`, `shaderGlitch`, `shaderNeon`, `shaderShimmer`, `shaderHologram`,
  `shaderFire`, `clearShader`, `shaderStyle`.
- Custom shader parameters: speed, intensity, scale, phase, primary/secondary/accent color,
  alpha; per-call `time` overloads for deterministic rendering.
- **Backwards compatibility:** purely additive. No existing API was removed, renamed, or
  reordered; no existing rendering behavior changes. When no shader is requested the original
  rendering path runs unchanged; `AnimatedText.shaderStyle()` defaults to null; same code
  renders identically before and after updating. Vanilla `GlyphRenderTypes` returns exactly
  the original render type whenever no shader scope is active.

# waveTextLib 1.0.6

- Added opt-in localized text with `AnimatedText.translatable` / `translated`.
- Added `AnimatedText.fromComponent` and translation arguments for variables such as `%s`.
- Kept `AnimatedText.of(String)` literal and preserved the existing public API and rendering behavior.

# waveTextLib 1.0.5

- Added an opt-in keyframe player animation API under `com.tyami.watelib.animation`.
- Preserved the complete 1.0.4 public API and behavior.

# waveTextLib 1.0.4

- Fixed entrance/reveal effects being skipped when automatic item and tooltip rendering used the world's total age as animation time.
- `typewriter`, `dropIn`, and `scrambleResolve` now start from first display while normal explicit-time animation remains unchanged.
- Preserved the complete 1.0.3 public API and behavior outside these bug fixes.

# waveTextLib 1.0.3fix

- Fixed typewriter reveal timing while preserving the existing `typewriter` API.
- Made empty gradient inputs safe no-ops instead of runtime failures.
- Preserved the 1.0.3 public API and behavior outside these bug fixes.
