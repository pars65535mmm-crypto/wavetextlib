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

    // Jagged electric bolts: noise-displaced vertical + diagonal streaks.
    float seed = floor(t * 8.0);
    float jitter = (hash(vec2(floor(uv.x * 8.0 * scale), seed)) - 0.5) * 0.25;
    float boltX = fract(uv.x + jitter);
    float bolt = smoothstep(0.03, 0.0, abs(boltX - 0.5)) * (0.5 + 0.5 * hash(vec2(seed, floor(uv.y * 4.0))));

    float arcNoise = noise(uv * scale * 8.0 + vec2(0.0, -t * 3.0));
    float arcs = smoothstep(0.72, 0.98, arcNoise) * 0.8;

    float pulse = 0.6 + 0.4 * sin(t * 12.0 + hash(vec2(seed, 1.0)) * 6.28);
    float glow = clamp((bolt * 1.3 + arcs + pulse * 0.25) * EffectIntensity, 0.0, 1.8);

    vec3 color = EffectColor.rgb;
    color = mix(color, EffectColor2.rgb, clamp(arcs + bolt * 0.3, 0.0, 1.0));
    color += EffectColor3.rgb * bolt * 0.4;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
