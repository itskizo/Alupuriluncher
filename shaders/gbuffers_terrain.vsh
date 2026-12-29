#version 120
#define SHADER_PRESET 0
varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 glcolor;
varying float vDist;

void main() {
    vec4 viewPos = gl_ModelViewMatrix * gl_Vertex;
    vDist = length(viewPos.xyz);
    gl_Position = gl_ProjectionMatrix * viewPos;
    texcoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lmcoord  = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    glcolor  = gl_Color;
}
