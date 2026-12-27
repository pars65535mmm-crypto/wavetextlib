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

    // Distance to nearest border.
    float border = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));

    // Glowing neon border + soft inner halo.
    float edgeGlow = smoothstep(0.04, 0.0, border) + smoothstep(0.14, 0.04, border) * 0.35;
    // Scanline inside.
    float scan = pow(max(0.0, sin(uv.y * scale * 18.0 - t * 5.0)), 8.0) * 0.3;
    // Border pulse.
    float pulse = 0.75 + 0.25 * sin(t * 3.0);

    float glow = (edgeGlow * pulse + scan) * EffectIntensity;
    glow = clamp(glow, 0.0, 1.8);

    float mixer = clamp(1.0 - border * 4.0, 0.0, 1.0);
    vec3 color = mix(EffectColor2.rgb, EffectColor.rgb, mixer);
    color += EffectColor3.rgb * scan;

    float a = clamp(glow * 0.8, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
