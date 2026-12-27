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

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);

    float pulse = 0.75 + 0.25 * sin(t * 3.0);
    float core = exp(-r * r * (4.0 * scale));
    float halo = exp(-r * (3.0 * scale)) * 0.5;
    float ripple = pow(max(0.0, sin(r * scale * 8.0 - t * 2.5)), 6.0) * exp(-r * 2.0) * 0.4;

    float glow = clamp((core * 1.2 + halo + ripple) * pulse * EffectIntensity, 0.0, 1.8);

    vec3 color = EffectColor.rgb;
    color = mix(color, EffectColor2.rgb, clamp(ripple, 0.0, 1.0));
    color += EffectColor3.rgb * core * 0.3;

    float a = clamp(glow * 0.8, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
