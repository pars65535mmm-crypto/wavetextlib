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
    // Intensity-format glyph pages store coverage in .r with a=1;
    // color pages multiply by real alpha and brightness.
    float mask = max(max(s.r, s.g), s.b) * s.a;
    return clamp(mask, 0.0, 1.0);
}

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float scan = pow(max(0.0, sin(uv.y * scale * 24.0 - t * 5.0)), 5.0);
    float scan2 = pow(max(0.0, sin(uv.y * scale * 12.0 + t * 3.0 + 1.57)), 7.0);
    float sweepPos = fract(uv.x - t * 0.3);
    float sweep = smoothstep(0.1, 0.0, sweepPos) * 0.6;

    float shade = clamp((0.55 + scan * 0.45 + scan2 * 0.25 + sweep * 0.4) * EffectIntensity, 0.0, 1.5);

    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, clamp(uv.y + scan * 0.3, 0.0, 1.0));
    color += EffectColor3.rgb * sweep * 0.3;

    float a = ink * clamp(shade, 0.0, 1.0);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a *= clamp(1.0 + EffectIntensity * 0.2, 0.0, 2.0);
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
