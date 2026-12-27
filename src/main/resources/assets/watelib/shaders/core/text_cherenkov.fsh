#version 150

in vec4 vertexColor;
in vec2 texCoord0;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

uniform float EffectTime;
uniform float EffectSpeed;
uniform float EffectIntensity;
uniform float EffectPhase;
uniform float EffectAlpha;

uniform vec4 EffectColor;
uniform vec4 EffectColor2;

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

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    float pulse = 0.75 + 0.25 * sin(t * 3.0);
    float ring = exp(-pow((r - 0.55) * 6.0, 2.0));
    float sweep = sin(angle + t * 1.5 + r * 4.0) * 0.5 + 0.5;

    vec3 color = EffectColor.rgb;
    color = mix(color, vec3(1.0), clamp(ring * 0.6 + pulse * 0.1, 0.0, 1.0));
    color += EffectColor2.rgb * ring * 0.2;
    color *= clamp(EffectIntensity, 0.0, 4.0) * pulse;
    color *= clamp(0.6 + ring * 0.4 + sweep * 0.2, 0.0, 1.3);

    float a = ink * clamp(0.7 + ring * 0.3, 0.0, 1.1) * pulse;
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
