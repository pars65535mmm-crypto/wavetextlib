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

    // Pulsing neon glow across the quad + border shimmer.
    float pulse = 0.55 + 0.45 * sin(t * 3.0);
    float wave = 0.5 + 0.5 * sin((uv.x + uv.y) * scale * 4.0 - t * 4.0);
    float border = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
    float borderGlow = smoothstep(0.12, 0.0, border);

    float glow = clamp((pulse * 0.7 + wave * 0.3 + borderGlow * 0.6) * EffectIntensity, 0.0, 1.8);

    vec3 color = EffectColor.rgb;
    color = mix(color, EffectColor2.rgb, wave * 0.35);
    color += EffectColor3.rgb * borderGlow * 0.3;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
