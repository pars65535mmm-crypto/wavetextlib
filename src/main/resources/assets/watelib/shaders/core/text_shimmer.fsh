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

    float bandPos = fract(t * 0.25);
    float bandWidth = clamp(0.25 / scale, 0.03, 1.0);
    float diagonal = uv.x + uv.y * 0.3;
    float shine = smoothstep(bandPos - bandWidth, bandPos, diagonal) * smoothstep(bandPos + bandWidth, bandPos, diagonal);

    float micro = pow(max(0.0, sin((uv.x * 31.0 + uv.y * 17.0) + t * 6.0)), 12.0) * 0.4;

    vec3 color = EffectColor.rgb + EffectColor2.rgb * shine * 0.6 + EffectColor3.rgb * micro * 0.3;
    color *= clamp(EffectIntensity, 0.0, 4.0);
    color *= clamp(0.85 + shine * 0.3 + micro, 0.0, 1.3);

    float a = ink * clamp(0.8 + shine * 0.3 + micro * 0.3, 0.0, 1.2);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
