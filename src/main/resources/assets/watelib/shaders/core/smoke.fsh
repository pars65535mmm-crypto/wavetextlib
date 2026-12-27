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

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p *= 2.02;
        a *= 0.5;
    }
    return v;
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    vec2 p = uv * scale * 3.0;
    // Smoke drifts upward + sideways.
    p.y -= t * 0.4;
    p.x += sin(uv.y * 4.0 + t * 0.3) * 0.15;

    float density = fbm(p + fbm(p + vec2(0.0, -t * 0.2)) * 0.5);
    density = clamp((density - 0.25) * 1.8, 0.0, 1.0);
    density *= EffectIntensity;

    // Vertical fade so smoke rises.
    density *= smoothstep(1.0, 0.3, uv.y);

    vec3 color = mix(EffectColor3.rgb, EffectColor.rgb, density);
    color = mix(color, EffectColor2.rgb, density * density * 0.4);

    float a = clamp(density * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
