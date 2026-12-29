#version 300 es
precision highp float;
in vec2 vCorner;
in float vProgress;
in float vTwinkle;
out vec4 fragColor;

void main() {
    float across = 1.0 - abs(vCorner.x);
    float along = 1.0 - pow(abs(vCorner.y), 4.0);
    float body = pow(across, 1.6) * along;
    float core = pow(across, 5.0) * along;
    vec3 warm = mix(vec3(1.0, 0.80, 0.22), vec3(1.0, 0.36, 0.06), vProgress);
    float fade = (1.0 - vProgress * vProgress) * vTwinkle;
    float alpha = body * fade;
    vec3 color = warm * alpha + vec3(1.0, 0.95, 0.75) * core * fade * 0.6;
    fragColor = vec4(min(color, vec3(1.0)), alpha);
}
