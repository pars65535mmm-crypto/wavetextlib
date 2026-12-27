#version 150

in vec4 vertexColor;
in vec2 texCoord0;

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

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;

    float pulse = 0.5 + 0.5 * sin(t * 3.0);
    float pulseFast = 0.5 + 0.5 * sin(t * 9.0 + 1.0);

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);

    float glow = clamp((pulse * 0.7 + pulseFast * 0.15 + exp(-r * 2.0) * pulse * 0.5) * EffectIntensity, 0.0, 1.6);

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, pulse * 0.5);
    color += EffectColor3.rgb * pulseFast * 0.15;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
