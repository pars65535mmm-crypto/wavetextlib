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

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    vec2 p = (uv - 0.5) * 2.0;
    float r = length(p);
    float angle = atan(p.y, p.x);

    // Prismatic iridescence + thin-film interference style shifting.
    float iridescence = sin(r * scale * 4.0 - t * 1.2 + angle * 1.5) * 0.5 + 0.5;
    float hue = fract(angle / 6.2831853 + r * 0.3 - t * 0.08 + iridescence * 0.15);
    vec3 prism = hsv2rgb(vec3(hue, 0.65, 1.0));

    // Blend preset palette with generated prism.
    float paletteMix = clamp(EffectIntensity - 1.0, 0.0, 1.0);
    vec3 palette = mix(EffectColor.rgb, EffectColor2.rgb, iridescence);
    palette = mix(palette, EffectColor3.rgb, clamp(sin(t + r * 3.0) * 0.5 + 0.5, 0.0, 1.0) * 0.4);
    vec3 color = mix(prism, palette, paletteMix);

    float sheen = pow(max(0.0, sin((uv.x + uv.y * 0.4 + t * 0.3) * scale * 3.0)), 3.0);
    color += vec3(1.0) * sheen * 0.25;

    float a = clamp(0.55 + 0.45 * iridescence, 0.0, 1.0) * EffectIntensity;
    a = clamp(a, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
