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

float hash(float n) {
    return fract(sin(n) * 43758.5453);
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    float columns = max(4.0, 24.0 * scale);
    float col = floor(uv.x * columns);
    float colRand = hash(col);

    // Falling streaks per column, wrapping.
    float speed = 0.4 + colRand * 0.8;
    float fall = fract(uv.y - t * speed + colRand * 10.0);

    // Bright head + fading trail behind it.
    float head = smoothstep(0.04, 0.0, fall);
    float trail = smoothstep(0.45, 0.0, fall) * smoothstep(0.0, 0.05, fall) * 0.6;
    float glyphNoise = hash(col * 31.0 + floor(uv.y * columns) + floor(t * speed * columns * 0.2) * 0.0);
    float flicker = 0.75 + 0.25 * hash(col + floor(t * 8.0));

    float brightness = clamp((head * 1.4 + trail) * flicker * EffectIntensity, 0.0, 1.6);

    vec3 dim = EffectColor.rgb * 0.35;
    vec3 mid = EffectColor.rgb;
    vec3 hot = EffectColor2.rgb;

    vec3 color = mix(dim, mid, trail);
    color = mix(color, hot, head);
    color *= 0.85 + 0.15 * glyphNoise;

    // Background
    vec3 bg = EffectColor3.rgb * 0.1;

    float a = clamp(brightness, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4((color * clamp(brightness,0.0,1.0) + bg) * vertexColor.rgb * ColorModulator.rgb, clamp(a + 0.08, 0.0, 1.0));
}
