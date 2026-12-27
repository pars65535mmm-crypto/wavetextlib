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

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    vec2 uv = texCoord0;
    float ink = sampleInk(uv);
    if (ink < 0.05) discard;

    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float iridescence = sin(uv.y * scale * 8.0 + uv.x * 3.0 - t * 1.2) * 0.5 + 0.5;
    float hue = fract(uv.x * 0.3 + uv.y * 0.15 - t * 0.08 + iridescence * 0.15);
    vec3 prism = hsv2rgb(vec3(hue, 0.55, 1.0));

    vec3 palette = mix(EffectColor.rgb, EffectColor2.rgb, iridescence);
    palette = mix(palette, EffectColor3.rgb, clamp(sin(t + uv.x * 4.0) * 0.5 + 0.5, 0.0, 1.0) * 0.4);

    float paletteMix = clamp(EffectIntensity - 1.0, 0.0, 1.0);
    vec3 color = mix(prism, palette, paletteMix);
    color *= clamp(EffectIntensity, 0.0, 4.0);
    color *= clamp(0.75 + iridescence * 0.4, 0.0, 1.3);

    float a = ink * clamp(0.7 + iridescence * 0.3, 0.0, 1.1);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;
    a = clamp(a, 0.0, 1.0);

    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
