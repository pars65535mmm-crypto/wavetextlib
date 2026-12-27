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

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    float eventHorizon = 0.22;

    // Gravitational lensing: twist angle by proximity.
    float twist = eventHorizon / max(r, eventHorizon) * 2.5;
    float lensedAngle = angle + twist + t * 0.5;
    vec2 lensed = vec2(cos(lensedAngle), sin(lensedAngle)) * r;

    // Accretion disk ring.
    float disk = exp(-pow((r - eventHorizon * 1.8) * 8.0, 2.0));
    float diskTwist = sin(lensedAngle * 3.0 - t * 3.0 + r * 10.0 * scale) * 0.5 + 0.5;
    disk *= diskTwist;

    // Photon ring at event horizon.
    float photonRing = exp(-pow((r - eventHorizon) * 40.0, 2.0)) * 1.3;

    float glow = clamp((disk * 1.2 + photonRing) * EffectIntensity, 0.0, 1.8);

    vec3 color = EffectColor.rgb * disk + EffectColor2.rgb * photonRing * 0.8;
    // Pure black core.
    float coreMask = smoothstep(eventHorizon * 0.95, eventHorizon, r);
    color *= coreMask;
    color += EffectColor3.rgb * 0.02 * (1.0 - coreMask);

    // Black hole core remains black; alpha shows disk outside.
    float a = clamp(glow, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    a = max(a, (1.0 - coreMask) * EffectAlpha * vertexColor.a * ColorModulator.a * 0.5);
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, clamp(a, 0.0, 1.0));
}
