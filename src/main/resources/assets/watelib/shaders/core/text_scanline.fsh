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

    float lines = 0.65 + 0.35 * sin(uv.y * scale * 60.0 + t * 4.0);
    float rollPos = fract(uv.y - t * 0.15);
    float roll = smoothstep(0.0, 0.12, rollPos) * smoothstep(0.24, 0.12, rollPos);
    float flicker = 0.92 + 0.08 * sin(t * 17.0);

    vec3 color = mix(EffectColor2.rgb * 0.4, EffectColor.rgb, lines);
    color += EffectColor3.rgb * roll * 0.4;
    color *= clamp(EffectIntensity, 0.0, 4.0) * flicker;
    color *= clamp(0.55 + lines * 0.4 + roll * 0.3, 0.0, 1.3);

    float a = ink * clamp(0.55 + lines * 0.3 + roll * 0.4, 0.0, 1.2);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
