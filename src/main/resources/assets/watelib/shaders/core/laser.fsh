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

    // Horizontal laser beam across center + pulsing core.
    float beamY = 0.5 + sin(t * 2.0) * 0.03;
    float distY = abs(uv.y - beamY);
    float core = exp(-distY * distY * (800.0 / scale));
    float halo = exp(-distY * (24.0 / scale));
    float pulse = 0.7 + 0.3 * sin(t * 12.0 + uv.x * 20.0);

    // Scan packets traveling along the beam.
    float packetPos = fract(uv.x - t * 0.5);
    float packet = smoothstep(0.1, 0.0, packetPos) * halo;

    float glow = clamp((core * 1.4 + halo * 0.35 + packet * 0.8) * pulse * EffectIntensity, 0.0, 1.8);

    vec3 color = EffectColor.rgb;
    color = mix(color, EffectColor2.rgb, clamp(core, 0.0, 1.0));
    color += EffectColor3.rgb * packet * 0.3;

    float a = clamp(glow * 0.75, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
