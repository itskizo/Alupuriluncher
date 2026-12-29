#version 120
#define SHADER_PRESET 0
#define WATER_WAVES 0

uniform float frameTimeCounter;
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying vec3 worldPos;

void main() {
    vec4 pos = gl_Vertex;
    #if WATER_WAVES == 1 || SHADER_PRESET >= 1
    float wave = sin(pos.x * 2.2 + frameTimeCounter * 2.4) * cos(pos.z * 2.0 + frameTimeCounter * 1.8);
    pos.y += wave * 0.035;
    #endif
    worldPos = pos.xyz;
    gl_Position = gl_ModelViewProjectionMatrix * pos;
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord  = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor  = gl_Color;
}
