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

    float pulse = 0.7 + 0.3 * sin(t * 3.0);
    float flicker = 0.92 + 0.08 * sin(t * 23.0 + uv.x * 30.0 + uv.y * 17.0);
    float scan = 0.9 + 0.1 * sin(uv.y * 60.0 + t * 4.0);

    // Fake outer glow: sample neighboring ink around the glyph.
    float glowRadius = 0.03 * clamp(EffectScale, 0.1, 4.0);
    float neighbor = 0.0;
    neighbor += sampleInk(uv + vec2(glowRadius, 0.0));
    neighbor += sampleInk(uv - vec2(glowRadius, 0.0));
    neighbor += sampleInk(uv + vec2(0.0, glowRadius));
    neighbor += sampleInk(uv - vec2(0.0, glowRadius));
    neighbor *= 0.25;

    float core = ink;
    float halo = max(neighbor - ink * 0.5, 0.0);

    vec3 color = EffectColor.rgb * core + EffectColor2.rgb * halo * 0.6;
    color = mix(color, EffectColor3.rgb, clamp(1.0 - ink, 0.0, 1.0) * halo * 0.3);
    color *= pulse * flicker * scan * clamp(EffectIntensity, 0.0, 4.0);

    float a = clamp(core + halo * 0.4, 0.0, 1.0) * pulse;
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
