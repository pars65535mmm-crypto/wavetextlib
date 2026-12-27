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

// =========================================================
// ノイズ
// =========================================================
float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), f.x),
        mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise(p);
        p *= 2.02;
        a *= 0.5;
    }
    return v;
}

void main() {
    vec2 uv = texCoord0;
    float t = (EffectTime * EffectSpeed + EffectPhase) * 0.15;
    float scale = max(EffectScale, 0.001);

    // 1. オーロラの帯
    float curtain1 = fbm(vec2(uv.x * 3.0 * scale + t, uv.y * 2.0 + t * 0.5));
    float curtain2 = fbm(vec2(uv.x * 5.0 * scale - t * 0.7, uv.y * 3.0));
    float curtain3 = fbm(vec2(uv.x * 7.0 * scale + t * 1.3, uv.y * 4.0 - t * 0.3));

    float curtain = curtain1 * 0.5 + curtain2 * 0.3 + curtain3 * 0.2;

    float vertFade = smoothstep(0.0, 0.4, uv.y) * smoothstep(1.0, 0.6, uv.y);

    // 2. 縦縞
    float stripes = sin(uv.x * 40.0 * scale + fbm(vec2(uv.x * 2.0, t)) * 5.0) * 0.5 + 0.5;
    stripes = pow(stripes, 2.0);

    float aurora = curtain * vertFade * (0.7 + 0.3 * stripes);
    aurora *= EffectIntensity;

    // 3. 色
    vec3 green = EffectColor.rgb;
    vec3 teal = EffectColor2.rgb;
    vec3 purple = EffectColor3.rgb;

    vec3 color = mix(green, teal, smoothstep(0.0, 0.5, uv.y));
    color = mix(color, purple, smoothstep(0.6, 1.0, uv.y));

    float alpha = clamp(aurora, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * aurora * vertexColor.rgb * ColorModulator.rgb, alpha);
}
