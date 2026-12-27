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

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;

    vec2 center = uv - 0.5;
    float amount = 0.008 * max(EffectScale, 0.001) * EffectIntensity;
    amount *= 1.0 + 0.5 * sin(t * 2.0);

    vec2 dir = normalize(center + vec2(0.0001)) * amount;

    float r = texture(Sampler0, uv + dir).r;
    float g = texture(Sampler0, uv).g;
    float b = texture(Sampler0, uv - dir).b;
    float a = texture(Sampler0, uv).a;

    vec3 split = vec3(r, g, b);

    // Blend in spectral tints so plain-white input still shows chromatic split.
    vec3 tintSplit = vec3(
        EffectColor.r,
        EffectColor2.g,
        EffectColor3.b
    );

    bool sourceIsPlain = abs(g - 1.0) < 0.02 && abs(texture(Sampler0, uv).r - 1.0) < 0.02 && abs(texture(Sampler0, uv).b - 1.0) < 0.02;
    vec3 color = sourceIsPlain ? tintSplit : split;

    float outA = (sourceIsPlain ? 0.85 : a) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, clamp(outA, 0.0, 1.0));
}
