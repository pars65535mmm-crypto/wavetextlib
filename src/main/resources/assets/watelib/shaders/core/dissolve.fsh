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

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
        mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float n = noise(uv * scale * 6.0);

    // Dissolve threshold oscillates; edge glows at the boundary.
    float threshold = clamp(0.5 + 0.5 * sin(t * 0.8), 0.0, 1.0);
    float edgeWidth = 0.08;

    float dissolved = step(threshold, n);
    float edge = smoothstep(threshold - edgeWidth, threshold, n) * (1.0 - smoothstep(threshold, threshold + edgeWidth * 0.5, n));

    vec3 baseColor = EffectColor3.rgb * 0.3;
    vec3 solidColor = EffectColor2.rgb * 0.4 + vec3(0.1);
    vec3 color = mix(baseColor, solidColor, dissolved);
    color += EffectColor.rgb * edge * 1.5;
    color += EffectColor2.rgb * edge * 0.5;

    float a = clamp(dissolved * 0.5 + edge, 0.0, 1.0) * EffectIntensity;
    a = clamp(a, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
