#version 150

in vec4 vertexColor;
in vec2 texCoord0;

uniform vec4 ColorModulator;

uniform float EffectTime;
uniform float EffectSpeed;
uniform float EffectIntensity;
uniform float EffectScale;
uniform float EffectPhase;
uniform float EffectAlpha;

uniform vec4 EffectColor;
uniform vec4 EffectColor2;
uniform vec4 EffectColor3;

out vec4 fragColor;

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    // Fine scanlines.
    float scan = 0.7 + 0.3 * sin(uv.y * scale * 90.0 + t * 4.0);
    // Slow vertical sweep.
    float sweepPos = fract(uv.y - t * 0.12);
    float sweep = smoothstep(0.0, 0.06, sweepPos) * smoothstep(0.14, 0.06, sweepPos);
    // Flicker + slight chromatic wobble.
    float flicker = 0.85 + 0.15 * sin(t * 23.0 + uv.y * 30.0);
    float wobble = sin(uv.y * 50.0 + t * 8.0) * 0.02;

    float glow = (scan * 0.6 + sweep * 1.4 + 0.3) * EffectIntensity * flicker;

    vec3 base = EffectColor.rgb;
    vec3 edge = EffectColor2.rgb;
    vec3 accent = EffectColor3.rgb;
    vec3 color = base * scan + edge * sweep * 0.5 + accent * wobble * 5.0;

    float a = clamp(glow * 0.55, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
