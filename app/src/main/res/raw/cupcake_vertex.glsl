#version 300 es
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec3 aColor;
layout(location = 3) in vec2 aMaterial;
uniform mat4 uViewProjection;
out vec3 vPosition;
out vec3 vNormal;
out vec3 vColor;
out vec2 vMaterial;

void main() {
    vPosition = aPosition;
    vNormal = aNormal;
    vColor = aColor;
    vMaterial = aMaterial;
    gl_Position = uViewProjection * vec4(aPosition, 1.0);
}
