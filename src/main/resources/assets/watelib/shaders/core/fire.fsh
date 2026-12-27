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
    for (int i = 0; i < 4; i++) {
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

    // Fire rises upward.
    vec2 p = vec2(uv.x * 3.0 * scale, uv.y * 3.0 * scale - t * 1.5);
    float n = fbm(p);
    float flame = clamp((1.0 - uv.y) * 1.4 + n * 0.8 - 0.45, 0.0, 1.0);
    flame *= clamp(0.4 + 0.6 * sin(uv.x * 9.0 + t * 3.0 + n * 4.0) * 0.5 + 0.5, 0.0, 1.0);
    flame *= EffectIntensity;

    vec3 ember = EffectColor.rgb;      // base orange
    vec3 hot = EffectColor2.rgb;       // yellow core
    vec3 white = EffectColor3.rgb;     // hottest tip

    vec3 color = mix(ember, hot, clamp(flame * 1.4, 0.0, 1.0));
    color = mix(color, white, clamp(flame * flame * 1.2, 0.0, 1.0));

    float a = clamp(flame, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
