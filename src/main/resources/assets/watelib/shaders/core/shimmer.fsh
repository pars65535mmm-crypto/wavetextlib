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

    // Base color + moving shine band.
    vec3 baseColor = EffectColor.rgb;

    float bandPos = fract(t * 0.25);
    float bandWidth = clamp(0.18 / scale, 0.02, 1.0);
    float diagonal = uv.x + uv.y * 0.3;
    float shine = smoothstep(bandPos - bandWidth, bandPos, diagonal) * smoothstep(bandPos + bandWidth, bandPos, diagonal);

    // Secondary micro-sparkle shimmer.
    float micro = pow(max(0.0, sin((uv.x * 31.0 + uv.y * 17.0) + t * 6.0)), 12.0) * 0.4;

    float glow = clamp((shine * 1.2 + micro) * EffectIntensity, 0.0, 1.5);

    vec3 color = baseColor + EffectColor2.rgb * shine * 0.5 + EffectColor3.rgb * micro * 0.3;

    float a = clamp(0.65 + glow * 0.5, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
