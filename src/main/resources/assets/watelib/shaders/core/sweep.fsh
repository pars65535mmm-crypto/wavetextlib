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

    // Shining sweep band moving across diagonally.
    float pos = fract(t * 0.3);
    float diagonal = uv.x + uv.y * 0.5;
    float width = clamp(0.12 / scale, 0.02, 0.9);
    float band = smoothstep(pos - width, pos, diagonal) * smoothstep(pos + width, pos, diagonal);
    float band2 = smoothstep(pos - width - 0.5, pos - 0.5, diagonal) * smoothstep(pos + width - 0.5, pos - 0.5, diagonal);

    float glow = clamp((band * 1.3 + band2 * 0.5 + 0.15) * EffectIntensity, 0.0, 1.6);

    vec3 color = EffectColor2.rgb + EffectColor.rgb * band + EffectColor3.rgb * band2 * 0.4;

    float a = clamp(glow * 0.55, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
