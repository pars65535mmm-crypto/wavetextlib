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

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);

    float pulse = 0.75 + 0.25 * sin(t * 2.0);
    // Glowing edges, dark center fall-off like vignette reversed for "glow".
    float edgeGlow = pow(clamp(r, 0.0, 1.0), max(EffectScale, 0.001) * 1.5);
    float rim = smoothstep(0.55, 1.0, r);

    float glow = clamp((edgeGlow * 0.5 + rim * 0.8) * pulse * EffectIntensity, 0.0, 1.6);

    vec3 color = mix(EffectColor3.rgb, EffectColor.rgb, rim);
    color += EffectColor2.rgb * rim * 0.3;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
