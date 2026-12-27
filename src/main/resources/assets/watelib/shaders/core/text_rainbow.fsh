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

out vec4 fragColor;

float sampleInk(vec2 uv) {
    vec4 s = texture(Sampler0, uv);
    return clamp(max(max(s.r, s.g), s.b) * s.a, 0.0, 1.0);
}

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float hue = fract(uv.x * scale * 0.5 + uv.y * 0.1 + t * 0.15 + EffectPhase);
    vec3 color = hsv2rgb(vec3(hue, 0.8, 1.0));

    float pulse = clamp(EffectIntensity, 0.0, 4.0);
    color = mix(color, EffectColor.rgb, clamp(EffectIntensity - 1.0, 0.0, 1.0) * 0.3);

    float a = ink * clamp(0.8 + 0.2 * sin(t * 3.0 + uv.x * 8.0), 0.0, 1.0) * pulse;
    a = clamp(a * 0.9, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, clamp(a, 0.0, 1.0));
}
