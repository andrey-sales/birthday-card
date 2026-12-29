#version 300 es
precision highp float;
in vec2 vCorner;
uniform vec4 uColor;
out vec4 fragColor;

void main() {
    float strength = pow(max(1.0 - length(vCorner), 0.0), 1.8);
    fragColor = uColor * strength;
}
