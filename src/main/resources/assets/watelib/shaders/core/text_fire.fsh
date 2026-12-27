#version 150

in vec4 vertexColor;
in vec2 texCoord0;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

uniform float EffectTime;
uniform float EffectSpeed;
uniform float EffectIntensity;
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

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;

    // Fire color cycles inside the glyph + flicker.
    float flicker = 0.8 + 0.2 * hash(vec2(floor(uv.x * 8.0), floor(t * 8.0)));
    float heat = clamp(1.0 - uv.y * 0.6 + 0.2 * sin(uv.x * 9.0 + t * 3.0), 0.0, 1.0);

    vec3 ember = EffectColor.rgb;
    vec3 hot = EffectColor2.rgb;
    vec3 white = EffectColor3.rgb;

    vec3 color = mix(ember, hot, heat);
    color = mix(color, white, clamp(heat * heat - 0.2, 0.0, 1.0));
    color *= flicker * clamp(EffectIntensity, 0.0, 4.0);
    color *= clamp(0.75 + heat * 0.4, 0.0, 1.3);

    float a = ink * clamp(0.75 + heat * 0.3, 0.0, 1.1) * flicker;
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
