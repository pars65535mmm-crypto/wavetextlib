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

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
        mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;
    float scale = max(EffectScale, 0.001);

    // Domain warping; renders generated stripes when source texture is plain.
    vec2 warped = uv;
    warped.x += sin(uv.y * scale * 4.0 + t) * 0.1 * EffectIntensity;
    warped.y += cos(uv.x * scale * 4.0 + t * 0.8) * 0.1 * EffectIntensity;
    warped += (vec2(noise(uv * 4.0 + t * 0.2), noise(uv * 4.0 - t * 0.15)) - 0.5) * 0.1 * EffectIntensity;

    float stripes = pow(max(0.0, sin((warped.x + warped.y) * scale * 8.0 + t * 2.0)), 3.0);
    vec3 color = mix(EffectColor3.rgb, EffectColor.rgb, stripes);
    color += EffectColor2.rgb * (1.0 - stripes) * 0.25;

    float a = clamp(0.4 + stripes * 0.5, 0.0, 1.0) * EffectIntensity;
    a = clamp(a, 0.0, 1.0) * EffectAlpha * vertexColor.a * ColorModulator.a;
    fragColor = vec4(color * vertexColor.rgb * ColorModulator.rgb, a);
}
