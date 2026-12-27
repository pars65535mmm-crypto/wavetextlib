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

out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float hue = fract(uv.x * scale * 1.0 + uv.y * 0.15 + t * 0.2);
    vec3 rainbow = hsv2rgb(vec3(hue, 0.85, 1.0));

    float pulse = clamp(EffectIntensity, 0.0, 4.0);
    float a = (0.75 + 0.25 * sin(t * 3.0 + uv.x * 6.0)) * pulse;
    a = clamp(a * 0.85, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;

    // Optional tint blend; pure rainbow when EffectColor is white.
    vec3 tint = EffectColor.rgb;
    vec3 color = rainbow * mix(vec3(1.0), tint, clamp(EffectIntensity - 1.0, 0.0, 1.0));

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
