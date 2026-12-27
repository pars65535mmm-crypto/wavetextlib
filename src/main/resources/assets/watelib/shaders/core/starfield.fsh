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

float starLayer(vec2 p, float density, float t, float speed) {
    vec2 id = floor(p * density);
    vec2 gv = fract(p * density) - 0.5;
    float n = hash21(id);
    if (n > 0.85) {
        float size = (n - 0.85) * 6.0;
        float d = length(gv);
        float blink = 0.5 + 0.5 * sin(t * speed + n * 6.28);
        return smoothstep(size * 0.15, 0.0, d) * blink;
    }
    return 0.0;
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    vec2 space = uv * scale * 3.0 + vec2(t * 0.03, t * 0.015);

    float s1 = starLayer(space, 18.0, t, 3.0);
    float s2 = starLayer(space * 1.8 - vec2(t * 0.05, 0.0), 28.0, t, 2.0);
    float s3 = starLayer(space * 3.0 + vec2(0.0, t * 0.04), 45.0, t, 4.0);

    float stars = s1 * 1.5 + s2 * 1.2 + s3 * 0.9;
    float nebula = hash21(floor(space * 4.0)) * 0.04;

    vec3 starColor = EffectColor.rgb;
    vec3 starColor2 = EffectColor2.rgb;
    vec3 bg = EffectColor3.rgb * 0.15 + vec3(0.02, 0.02, 0.05);

    vec3 color = bg + starColor * s1 + starColor2 * (s2 + s3 * 0.5) + vec3(nebula);
    color *= clamp(EffectIntensity, 0.0, 4.0);

    float a = clamp(0.35 + stars * 0.8, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
