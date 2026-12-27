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

    // Classic CRT scanlines.
    float lines = 0.65 + 0.35 * sin(uv.y * scale * 120.0);
    // Slow rolling scan bar.
    float roll = smoothstep(0.0, 0.12, fract(uv.y - t * 0.15)) * smoothstep(0.24, 0.12, fract(uv.y - t * 0.15));
    // Flicker.
    float flicker = 0.92 + 0.08 * sin(t * 17.0);

    float glow = (lines * 0.5 + roll * 1.2 + 0.25) * EffectIntensity * flicker;

    vec3 color = mix(EffectColor2.rgb, EffectColor.rgb, lines);
    color += EffectColor3.rgb * roll * 0.4;

    float a = clamp(glow * 0.55, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
