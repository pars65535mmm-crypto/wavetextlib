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

    // Fast scan lines scrolling upward + slower counter lines.
    float scanA = pow(max(0.0, sin((uv.y + t * 0.08) * scale * 24.0)), 6.0);
    float scanB = pow(max(0.0, sin((uv.y - t * 0.05 + 0.5) * scale * 12.0 + 1.5707)), 8.0);

    // Moving diagonal sweep.
    float sweepPhase = fract(uv.x * 0.5 - t * 0.12 + uv.y * 0.08);
    float sweep = smoothstep(0.06, 0.0, abs(sweepPhase - 0.5)) * 0.8;

    float glow = (scanA * 0.75 + scanB * 0.45 + sweep) * EffectIntensity;
    glow = clamp(glow, 0.0, 1.6);

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, clamp(uv.y + 0.15 * sin(t * 0.7), 0.0, 1.0));
    color += EffectColor3.rgb * sweep * 0.35;

    float a = clamp(glow * 0.75, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
