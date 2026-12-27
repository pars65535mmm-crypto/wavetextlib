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

    float n1 = noise(uv * scale * 8.0 + vec2(t * 0.3, -t * 0.2));
    float n2 = noise(uv * scale * 16.0 - vec2(t * 0.5, t * 0.4));
    float n = clamp(n1 * 0.65 + n2 * 0.35, 0.0, 1.0);

    vec3 color = mix(EffectColor2.rgb, EffectColor.rgb, n);
    color += EffectColor3.rgb * pow(n, 3.0) * 0.3;

    float a = clamp(n * EffectIntensity * 0.8 + 0.1, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
