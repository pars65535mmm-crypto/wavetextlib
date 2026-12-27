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

void main() {
    vec2 uv = texCoord0;
    float t = EffectTime * EffectSpeed + EffectPhase;

    // Pixelate source texture; pixel grid animates when intensity > 1.
    float pixels = max(EffectScale, 1.0) * 16.0;
    vec2 grid = floor(uv * pixels) / pixels + vec2(0.5) / pixels;

    vec4 texColor = texture(Sampler0, grid);
    // If source is plain white, generate animated checker pixels.
    vec2 checkerCell = floor(uv * pixels + t * 2.0);
    float checker = mod(checkerCell.x + checkerCell.y, 2.0);
    vec3 generated = mix(EffectColor.rgb, EffectColor2.rgb, checker);

    bool sourceIsPlain = abs(texColor.r - 1.0) < 0.02 && abs(texColor.g - 1.0) < 0.02 && abs(texColor.b - 1.0) < 0.02;
    vec3 base = sourceIsPlain ? generated : texColor.rgb;

    float a = (sourceIsPlain ? 0.8 : texColor.a) * clamp(EffectIntensity, 0.0, 1.0);
    a *= EffectAlpha * vertexColor.a * ColorModulator.a;

    fragColor = vec4(base * vertexColor.rgb * ColorModulator.rgb + EffectColor3.rgb * 0.0, clamp(a, 0.0, 1.0));
}
