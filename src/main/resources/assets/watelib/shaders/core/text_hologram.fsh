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

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float scan = 0.7 + 0.3 * sin(uv.y * scale * 90.0 + t * 4.0);
    float sweepPos = fract(uv.y - t * 0.12);
    float sweep = smoothstep(0.0, 0.06, sweepPos) * smoothstep(0.14, 0.06, sweepPos);
    float flicker = 0.85 + 0.15 * sin(t * 23.0 + uv.y * 30.0);

    vec3 color = EffectColor.rgb * scan + EffectColor2.rgb * sweep * 0.5 + EffectColor3.rgb * 0.15;
    color *= clamp(EffectIntensity, 0.0, 4.0) * flicker;
    color *= clamp(0.55 + scan * 0.45 + sweep, 0.0, 1.4);

    float a = ink * clamp(0.55 + scan * 0.3 + sweep * 0.5, 0.0, 1.3);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a * flicker;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
