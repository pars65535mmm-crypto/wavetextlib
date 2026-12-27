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

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    vec2 p = uv * scale * 6.0;

    float v1 = sin(p.x + t);
    float v2 = sin(p.y + t * 0.8 + 1.3);
    float v3 = sin((p.x + p.y) * 0.5 + t * 1.3 + 2.1);
    float v4 = sin(length(p - vec2(3.0, 3.0)) - t * 1.7);

    float plasma = (v1 + v2 + v3 + v4) * 0.25;      // -1..1
    float m = clamp(plasma * 0.5 + 0.5, 0.0, 1.0);   // 0..1

    vec3 colorA = EffectColor.rgb;
    vec3 colorB = EffectColor2.rgb;
    vec3 colorC = EffectColor3.rgb;

    vec3 color = mix(colorA, colorB, m);
    color = mix(color, colorC, clamp(sin(m * 3.14159 + t * 0.4) * 0.5 + 0.5, 0.0, 1.0) * 0.6);

    float a = clamp(0.45 + 0.55 * m, 0.0, 1.0) * EffectIntensity;
    a = clamp(a, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
