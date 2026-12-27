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
    vec4 s = texture(Sampler0, uv);
    float mask = max(max(s.r, s.g), s.b) * s.a;
    return clamp(mask, 0.0, 1.0);
}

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
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = (EffectTime * EffectSpeed + EffectPhase) * 0.25;
    float scale = max(EffectScale, 0.001);

    vec2 spaceUV = uv * 3.0 * scale + vec2(t * 0.2, t * 0.1);
    float n1 = noise(spaceUV * 1.5 + vec2(t * 0.3, -t * 0.15));
    float n2 = noise(spaceUV * 2.5 - vec2(t * 0.2, t * 0.25));
    float n3 = noise(spaceUV * 4.0 + vec2(t * 0.1, t * 0.05));

    vec3 color = vec3(0.03, 0.02, 0.08);
    color += EffectColor.rgb * n1 * 0.55;
    color += EffectColor2.rgb * n2 * 0.45;
    color += EffectColor3.rgb * pow(n1 * n2, 1.5) * 0.8;
    color *= clamp(EffectIntensity, 0.0, 4.0);
    color += EffectColor3.rgb * n3 * 0.15;

    float a = ink * EffectAlpha * vertexColor.a * ColorModulator.a;
    a *= clamp(0.85 + 0.3 * n1, 0.0, 1.0);
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
