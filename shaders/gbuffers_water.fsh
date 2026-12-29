#version 120
#define SHADER_PRESET 0

uniform sampler2D texture;
uniform sampler2D lightmap;
uniform float frameTimeCounter;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying vec3 worldPos;

void main() {
    vec4 color = texture2D(texture, texcoord) * glcolor;
    vec3 light = texture2D(lightmap, lmcoord).rgb;

    // Clean translucent mobile-friendly water tint
    vec3 waterTint = vec3(0.72, 0.90, 1.05);
    #if SHADER_PRESET >= 2
    float shimmer = 0.04 * sin(worldPos.x * 4.0 + frameTimeCounter * 3.0) * cos(worldPos.z * 4.0 - frameTimeCounter * 2.5);
    waterTint += vec3(shimmer);
    #endif

    color.rgb *= light * waterTint;
    color.a = clamp(color.a * 0.85, 0.45, 0.92);
    gl_FragData[0] = color;
}
