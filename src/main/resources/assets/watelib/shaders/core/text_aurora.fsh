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
    return clamp(max(max(s.r, s.g), s.b) * s.a, 0.0, 1.0);
}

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

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = (EffectTime * EffectSpeed + EffectPhase) * 0.15;
    float scale = max(EffectScale, 0.001);

    float curtain = noise(vec2(uv.x * 3.0 * scale + t, uv.y * 2.0 + t * 0.5)) * 0.5
                  + noise(vec2(uv.x * 5.0 * scale - t * 0.7, uv.y * 3.0)) * 0.3
                  + noise(vec2(uv.x * 7.0 * scale + t * 1.3, uv.y * 4.0 - t * 0.3)) * 0.2;

    float stripes = sin(uv.x * 40.0 + noise(vec2(uv.x * 2.0, t)) * 5.0) * 0.5 + 0.5;
    stripes = pow(stripes, 2.0);

    float aurora = curtain * (0.7 + 0.3 * stripes) * clamp(EffectIntensity, 0.0, 4.0);

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, clamp(uv.y * 0.5 + 0.3 * sin(t), 0.0, 1.0));
    color = mix(color, EffectColor3.rgb, clamp(uv.y - 0.4 + curtain * 0.3, 0.0, 1.0));
    color *= clamp(0.4 + aurora, 0.0, 1.4);

    float a = ink * clamp(aurora * 0.4 + 0.6, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
