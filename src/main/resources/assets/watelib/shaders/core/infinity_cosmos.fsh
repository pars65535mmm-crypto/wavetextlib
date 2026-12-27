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

// ハッシュ関数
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

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    mat2 rot = mat2(cos(0.5), sin(0.5), -sin(0.5), cos(0.5));
    for (int i = 0; i < 4; i++) {
        v += a * noise(p);
        p = rot * p * 2.0 + vec2(100.0);
        a *= 0.5;
    }
    return v;
}

float stars(vec2 p, float density) {
    vec2 id = floor(p * density);
    vec2 gv = fract(p * density) - 0.5;
    float n = hash21(id);
    if (n > 0.88) {
        float size = (n - 0.88) * 8.0;
        float d = length(gv);
        float blink = 0.6 + 0.4 * sin(EffectTime * EffectSpeed * 3.0 + n * 6.28);
        return smoothstep(size * 0.15, 0.0, d) * blink;
    }
    return 0.0;
}

vec2 rot(vec2 p, float a) {
    float s = sin(a);
    float c = cos(a);
    return vec2(p.x * c - p.y * s, p.x * s + p.y * c);
}

void main() {
    float u = texCoord0.x;
    float v = texCoord0.y;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float theta = u * 6.2831853;
    float phi   = v * 3.1415926;

    vec3 spherePos = vec3(
        sin(phi) * cos(theta),
        cos(phi),
        sin(phi) * sin(theta)
    );

    float edge = pow(sin(phi), 0.5);

    vec2 spaceUV = texCoord0 * 3.0 * scale + spherePos.xy * 0.5;
    spaceUV += vec2(t * 0.2, t * 0.1);

    // 多層渦
    vec2 r1 = rot(spherePos.xz, t * 0.6);
    vec2 r2 = rot(spherePos.xz, -t * 0.9);
    float nebula = fbm((vec3(r1.x, spherePos.y, r1.y) * 3.5 + vec3(0.0, t * 0.3, 0.0)).xy) * 0.45
                 + fbm((vec3(r2.x, spherePos.y, r2.y) * 6.0 - vec3(t * 0.4, 0.0, t * 0.5)).xy) * 0.35
                 + fbm(spaceUV * 2.5 - vec2(t * 0.2, t * 0.25)) * 0.20;
    nebula *= EffectIntensity;

    float s1 = stars(spaceUV + vec2(t * 0.05), 18.0);
    float s2 = stars(spaceUV * 1.8 - vec2(t * 0.08), 28.0);
    float s3 = stars(spaceUV * 3.0 + vec2(t * 0.12), 45.0);
    float star = s1 * 1.5 + s2 * 1.2 + s3 * 0.9;

    float horizon = pow(1.0 - edge, 2.5);
    horizon += 0.15 * sin(theta * 8.0 + t * 2.0) * (1.0 - edge);

    vec3 deepBlack = vec3(0.0, 0.0, 0.012);
    vec3 cherenkov = EffectColor.rgb;
    vec3 hotCore = EffectColor3.rgb;
    vec3 warmStar = EffectColor2.rgb;

    vec3 color = deepBlack;
    color += cherenkov * (0.18 + 0.55 * nebula) * (0.35 + edge);
    color += hotCore * star;
    color += warmStar * s3 * 0.35;
    color += cherenkov * horizon * 1.2;

    float alpha = (0.18 + 0.55 * edge) * (0.65 + 0.35 * nebula);
    alpha *= vertexColor.a * ColorModulator.a * EffectAlpha;
    alpha = clamp(alpha, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, alpha);
}
