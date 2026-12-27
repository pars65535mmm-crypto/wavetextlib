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

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    // Spiral arms.
    float arms = sin(angle * 2.0 + r * scale * 4.0 - t * 0.8 + noise(uv * 3.0 + t * 0.1) * 1.5);
    arms = clamp(arms * 0.5 + 0.5, 0.0, 1.0);
    arms *= smoothstep(1.0, 0.1, r);

    // Star speckle.
    float stars = 0.0;
    vec2 space = uv * scale * 30.0;
    vec2 id = floor(space);
    vec2 gv = fract(space) - 0.5;
    float n = hash21(id);
    if (n > 0.92) {
        float size = (n - 0.92) * 8.0;
        stars = smoothstep(size * 0.15, 0.0, length(gv)) * (0.5 + 0.5 * sin(t * 3.0 + n * 6.28));
    }

    float core = exp(-r * r * 4.0);

    float glow = clamp((arms * 0.6 + stars * 1.2 + core * 0.8) * EffectIntensity, 0.0, 1.8);

    vec3 color = mix(EffectColor3.rgb * 0.3, EffectColor.rgb, arms);
    color = mix(color, EffectColor2.rgb, clamp(core + stars * 0.3, 0.0, 1.0));
    color += EffectColor2.rgb * stars * 0.5;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
