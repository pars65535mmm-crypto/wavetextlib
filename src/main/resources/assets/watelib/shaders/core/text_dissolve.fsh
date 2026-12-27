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

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float n = hash(floor(uv * scale * 8.0) + floor(uv * 4.0));
    float threshold = clamp(0.5 + 0.5 * sin(t * 0.8), 0.0, 1.0);
    float edgeWidth = 0.15;

    float keep = step(threshold, n);
    float edge = smoothstep(threshold - edgeWidth, threshold, n) * (1.0 - smoothstep(threshold, threshold + edgeWidth * 0.5, n));

    vec3 color = EffectColor2.rgb * keep * 0.5 + EffectColor3.rgb * 0.15;
    color += EffectColor.rgb * edge * 1.4;
    color *= clamp(EffectIntensity, 0.0, 4.0);
    color *= clamp(0.5 + keep * 0.3 + edge * 0.6, 0.0, 1.4);

    float a = ink * clamp(keep * 0.6 + edge * 0.9 + 0.1, 0.0, 1.2);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
