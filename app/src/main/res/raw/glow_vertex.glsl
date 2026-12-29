#version 300 es
uniform mat4 uViewProjection;
uniform vec3 uCenter;
uniform vec2 uSize;
uniform float uAspect;
out vec2 vCorner;

void main() {
    vCorner = vec2(float(gl_VertexID % 2), float(gl_VertexID / 2)) * 2.0 - 1.0;
    vec4 center = uViewProjection * vec4(uCenter, 1.0);
    center.xy += vCorner * uSize * vec2(1.0 / uAspect, 1.0);
    gl_Position = center;
}
