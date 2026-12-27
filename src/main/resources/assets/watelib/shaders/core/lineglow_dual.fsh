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

    // Two scanline fields moving in opposite directions.
    float linesA = pow(max(0.0, sin((uv.y + t * 0.09) * scale * 20.0)), 7.0);
    float linesB = pow(max(0.0, sin((uv.y - t * 0.07 + 0.35) * scale * 20.0 + 1.5707)), 7.0);

    // Counter-scrolling diagonals.
    float diagA = pow(max(0.0, sin((uv.x + uv.y - t * 0.15) * scale * 10.0)), 5.0);
    float diagB = pow(max(0.0, sin((uv.x - uv.y + t * 0.12) * scale * 10.0 + 0.8)), 5.0);

    float glow = (linesA + linesB) * 0.5 + (diagA + diagB) * 0.3;
    glow *= EffectIntensity;
    glow = clamp(glow, 0.0, 1.8);

    float mixer = clamp(0.5 + 0.5 * sin(t * 0.6 + uv.x * 3.0), 0.0, 1.0);
    vec3 color = mix(EffectColor.rgb, EffectColor2.rgb, mixer);
    color += EffectColor3.rgb * (diagA + diagB) * 0.2;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
