#version 120
#define SHADER_PRESET 0
#define TORCH_GLOW 1
#define FOG_SOFT 1

uniform sampler2D texture;
uniform sampler2D lightmap;
uniform float far;
uniform vec3 fogColor;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float vDist;

void main() {
    vec4 color = texture2D(texture, texcoord) * glcolor;
    if (color.a < 0.1) discard;

    vec3 light = texture2D(lightmap, lmcoord).rgb;

    #if TORCH_GLOW == 1
    // Warm torchlight boost without extra render passes
    float torchMask = clamp(lmcoord.x * 1.15 - 0.15, 0.0, 1.0);
    light += vec3(0.18, 0.09, 0.02) * torchMask * torchMask;
    #endif

    // Subtle warm sunlight tint
    vec3 sunTint = vec3(1.04, 1.01, 0.96);
    color.rgb *= light * sunTint;

    #if FOG_SOFT == 1
    float fogFactor = clamp((vDist - far * 0.65) / max(far * 0.35, 1.0), 0.0, 1.0);
    color.rgb = mix(color.rgb, fogColor, fogFactor * fogFactor);
    #endif

    gl_FragData[0] = color;
}
