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

    vec2 grid = uv * scale * 10.0;
    // Scrolling grid.
    grid.y += t * 0.5;

    vec2 cell = fract(grid);
    vec2 id = floor(grid);

    // Grid lines.
    float lineX = smoothstep(0.04, 0.0, cell.x) + smoothstep(0.96, 1.0, cell.x);
    float lineY = smoothstep(0.04, 0.0, cell.y) + smoothstep(0.96, 1.0, cell.y);
    float lines = clamp(lineX + lineY, 0.0, 1.0);

    // Glowing pulses on random cells.
    float cellPulse = pow(max(0.0, sin(t * 3.0 + id.x * 1.7 + id.y * 2.3)), 4.0) * 0.3;

    // Horizon fade.
    float horizon = smoothstep(1.0, 0.3, uv.y);

    float glow = clamp((lines * 0.8 + cellPulse) * horizon * EffectIntensity, 0.0, 1.6);

    vec3 color = mix(EffectColor2.rgb, EffectColor.rgb, lines);
    color += EffectColor3.rgb * cellPulse;

    float a = clamp(glow * 0.7, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
