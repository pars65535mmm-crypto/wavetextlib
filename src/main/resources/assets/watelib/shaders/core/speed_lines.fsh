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

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    // Radial speed lines from center.
    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    float lines = 24.0 * scale;
    float a01 = (angle + 3.14159265) / 6.2831853;
    float seg = floor(a01 * lines);
    float segRand = hash(seg);

    // Lines scroll outward along their spoke.
    float travel = fract(r - t * (0.4 + segRand * 0.6) + segRand * 10.0);
    float line = smoothstep(0.12, 0.0, travel * (0.5 + segRand)) * smoothstep(0.0, 0.2, r);
    // Thin angular sliver per spoke.
    float spokeWidth = 0.5 + segRand * 0.5;
    float sliver = smoothstep(spokeWidth * 0.35, spokeWidth * 0.1, abs(fract(a01 * lines) - 0.5));
    line *= sliver;

    float centerFade = smoothstep(0.05, 0.35, r);

    float glow = clamp(line * centerFade * EffectIntensity, 0.0, 1.5);

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, segRand);
    color += EffectColor3.rgb * 0.1;

    float a = clamp(glow * 0.8, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
