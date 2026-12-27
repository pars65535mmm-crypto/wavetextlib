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

    // Centered vortex.
    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    // Swirling arms.
    float swirl = sin(angle * 4.0 + t * 1.5 - r * 8.0 * scale + noise(uv * 4.0 + t * 0.2) * 2.0);
    float arms = clamp(swirl * 0.5 + 0.5, 0.0, 1.0) * smoothstep(1.0, 0.1, r);

    // Concentric rings spiraling inward.
    float rings = pow(max(0.0, sin(r * scale * 10.0 - t * 2.5 + angle * 0.5)), 4.0) * smoothstep(1.0, 0.15, r);

    // Bright rim + dark core.
    float rim = exp(-pow((r - 0.85) * 6.0, 2.0));
    float core = exp(-r * r * 6.0);

    float glow = clamp((arms * 0.8 + rings * 0.8 + rim * 0.6 + core * 0.4) * EffectIntensity, 0.0, 1.8);

    vec3 color = mix(EffectColor3.rgb * 0.2, EffectColor.rgb, arms);
    color = mix(color, EffectColor2.rgb, clamp(rings + core * 0.5, 0.0, 1.0));
    color += EffectColor2.rgb * rim * 0.4;

    float a = clamp(glow * 0.75, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
