#version 150

in vec4 vertexColor;
in vec2 texCoord0;

uniform sampler2D Sampler0;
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

float sampleInk(vec2 uv) {
    vec4 s = texture(Sampler0, clamp(uv, vec2(0.0), vec2(1.0)));
    return clamp(max(max(s.r, s.g), s.b) * s.a, 0.0, 1.0);
}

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

    // Random horizontal band shifts.
    float blockSize = max(4.0, 8.0 * scale);
    float blockY = floor(uv.y * blockSize) / blockSize;
    float blockTime = t + hash2(vec2(blockY, 0.0)) * 100.0;
    float blockNoise = hash2(vec2(blockY, floor(blockTime * 4.0)));
    float glitchActive = step(0.72, blockNoise);

    vec2 sampleUV = uv;
    sampleUV.x += (blockNoise - 0.5) * 0.15 * glitchActive * EffectIntensity;

    float ink = sampleInk(sampleUV);
    if (ink < 0.05) discard;

    // Flicker + corrupt flashes.
    float flicker = 1.0 - 0.25 * glitchActive * (0.5 + 0.5 * hash(floor(t * 12.0)));
    float corrupt = 0.0;
    float linePos = fract(t * 0.7);
    if (abs(uv.y - linePos) < 0.03) corrupt = 1.0;

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, blockNoise * glitchActive);
    color = mix(color, EffectColor3.rgb, corrupt * 0.6);
    color += EffectColor3.rgb * glitchActive * 0.2;

    float a = ink * flicker * clamp(0.8 + glitchActive * 0.4 + corrupt * 0.4, 0.0, 1.4);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a * clamp(EffectIntensity, 0.0, 4.0);
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
