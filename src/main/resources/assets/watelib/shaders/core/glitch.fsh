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

float hash(float n) {
    return fract(sin(n) * 43758.5453);
}

float hash2(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    // Horizontal glitch bands that randomly activate.
    float blockSize = max(4.0, 12.0 / scale);
    float blockY = floor(uv.y * blockSize) / blockSize;
    float blockTime = t + hash2(vec2(blockY, 0.0)) * 100.0;
    float blockNoise = hash2(vec2(blockY, floor(blockTime * 4.0)));
    float glitchActive = step(0.72, blockNoise);

    // RGB-style separation expressed as shifting tint bands.
    float chroma = (0.1 + 0.2 * glitchActive) * EffectIntensity;

    vec3 colorA = EffectColor.rgb;
    vec3 colorB = EffectColor2.rgb;
    vec3 colorC = EffectColor3.rgb;

    float hueMix = clamp(uv.x + (blockNoise - 0.5) * 0.4 * glitchActive, 0.0, 1.0);
    vec3 color = mix(colorA, colorB, hueMix);
    color = mix(color, colorC, clamp(sin(uv.x * 12.0 + t * 3.0 + chroma * 10.0) * 0.5 + 0.5 - (1.0 - chroma), 0.0, 1.0) * glitchActive);

    // Scanline + flashing corrupt lines.
    float scan = 0.85 + 0.15 * sin(uv.y * 240.0 + t * 30.0);
    float corrupt = 0.0;
    float linePos = fract(t * 0.7);
    if (abs(uv.y - linePos) < 0.02 || abs(uv.y - (1.0 - linePos)) < 0.02) corrupt = 1.0;

    color *= scan;
    color += vec3(corrupt) * colorC * 0.6;

    float a = clamp((0.55 + 0.45 * glitchActive + corrupt * 0.4) * EffectIntensity, 0.0, 1.0)
            * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
