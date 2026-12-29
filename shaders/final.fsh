#version 120
#define SHADER_PRESET 0

uniform sampler2D colortex0;
varying vec2 texcoord;

// Fast ACES-like mobile tone-mapping (single ALU curve, zero extra texture reads)
vec3 fastFilmic(vec3 x) {
    return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
}

void main() {
    vec3 color = texture2D(colortex0, texcoord).rgb;

    #if SHADER_PRESET >= 1
    // Gentle saturation and contrast boost
    float luma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(luma), color, 1.12);
    color = fastFilmic(color * 1.06);
    #else
    // Low preset: ultra-fast subtle warmth + vibrancy
    float luma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(luma), color, 1.08);
    #endif

    gl_FragColor = vec4(color, 1.0);
}
