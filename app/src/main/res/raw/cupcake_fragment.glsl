#version 300 es
precision highp float;
in vec3 vPosition;
in vec3 vNormal;
in vec3 vColor;
in vec2 vMaterial;
uniform vec3 uEye;
uniform vec3 uTip;
uniform float uFlicker;
out vec4 fragColor;

const int CANDY = 0;
const int CREAM = 1;
const int CAKE = 2;
const int PAPER = 3;
const int STAND = 4;

vec3 hash(vec3 value) {
    vec3 mixed = fract(value * vec3(0.1031, 0.1030, 0.0973));
    mixed += dot(mixed, mixed.yxz + 33.33);
    return fract((mixed.xxy + mixed.yxx) * mixed.zyx);
}

float speckles(vec3 position) {
    vec3 scaled = position * 17.0 + 40.0;
    vec3 cell = floor(scaled);
    vec3 random = hash(cell);
    float radius = mix(0.05, 0.13, random.z);
    float distance = length(fract(scaled) - mix(vec3(0.2), vec3(0.8), random));
    float edge = fwidth(distance) + 0.01;
    float present = step(0.35, hash(cell + 7.0).x);
    return present * (1.0 - smoothstep(radius - edge, radius + edge, distance));
}

float cupcakeRadius(float height) {
    float wrapper = mix(0.62, 0.89, clamp((height + 1.1) / 1.12, 0.0, 1.0));
    float frosting = 0.92 * sqrt(clamp(1.0 - (height - 0.1) / 1.2, 0.0, 1.0));
    float radius = height < 0.1 ? wrapper : frosting;
    return height < 1.3 ? radius : (height < 1.86 ? 0.055 : -1.0);
}

float castShadow(vec3 position, vec3 light) {
    float openness = 1.0;
    float travelled = 0.03;
    for (int i = 0; i < 36; i++) {
        vec3 point = position + light * travelled;
        float clearance = length(point.xz) - cupcakeRadius(point.y);
        openness = min(openness, 0.5 + 0.5 * clearance / (0.05 + travelled * 0.12));
        travelled += 0.09;
    }
    return smoothstep(0.0, 1.0, clamp(openness, 0.0, 1.0));
}

float noise(vec3 position) {
    vec3 cell = floor(position);
    vec3 local = fract(position);
    vec3 blend = local * local * (3.0 - 2.0 * local);
    vec2 step01 = vec2(0.0, 1.0);
    cell += 100.0;
    float near = mix(
        mix(hash(cell).x, hash(cell + step01.yxx).x, blend.x),
        mix(hash(cell + step01.xyx).x, hash(cell + step01.yyx).x, blend.x),
        blend.y
    );
    float far = mix(
        mix(hash(cell + step01.xxy).x, hash(cell + step01.yxy).x, blend.x),
        mix(hash(cell + step01.xyy).x, hash(cell + step01.yyy).x, blend.x),
        blend.y
    );
    return mix(near, far, blend.z);
}

vec3 roughen(vec3 normal, float height, float strength) {
    vec3 alongX = dFdx(vPosition);
    vec3 alongY = dFdy(vPosition);
    vec3 first = cross(alongY, normal);
    vec3 second = cross(normal, alongX);
    float area = dot(alongX, first);
    vec3 slope = sign(area) * (dFdx(height) * first + dFdy(height) * second);
    return normalize(max(abs(area), 1e-9) * normal - strength * slope);
}

vec3 toneMap(vec3 color) {
    vec3 shoulder = 0.6 + 0.4 * (1.0 - exp(-(color - 0.6) / 0.4));
    return mix(color, shoulder, step(0.6, color));
}

void main() {
    vec3 normal = normalize(vNormal);
    vec3 view = normalize(uEye - vPosition);
    vec3 key = normalize(vec3(-0.65, 0.8, 0.6));
    vec3 albedo = pow(vColor, vec3(2.2));
    float gloss = vMaterial.x;
    int material = int(vMaterial.y + 0.5);
    float softness = 0.2;
    float sharpness = 40.0;
    float occlusion = 1.0;
    float shadow = 1.0;
    vec3 scatter = vec3(0.0);

    if (material == CREAM) {
        float whipped = noise(vPosition * vec3(9.0, 16.0, 9.0)) * 0.012;
        float bubbles = noise(vPosition * 75.0) * 0.0022;
        normal = roughen(normal, whipped + bubbles, 1.0);
        albedo *= 0.96 + 0.06 * noise(vPosition * 6.0);
        albedo = mix(albedo, vec3(0.10, 0.055, 0.03), speckles(vPosition) * 0.75);
        softness = 0.55;
        sharpness = 9.0;
        scatter = vec3(0.16, 0.085, 0.03);
    } else if (material == CAKE) {
        float crumbs = noise(vPosition * 26.0) * 0.6 + noise(vPosition * 60.0) * 0.4;
        float pores = smoothstep(0.66, 0.92, noise(vPosition * 52.0 + 9.0));
        normal = roughen(normal, crumbs * 0.013 - pores * 0.007, 1.0);
        albedo *= mix(vec3(0.86, 0.79, 0.68), vec3(1.10, 1.09, 1.05), crumbs);
        albedo *= 1.0 - pores * 0.22;
        softness = 0.35;
        scatter = vec3(0.09, 0.045, 0.01);
    } else if (material == PAPER) {
        normal = dot(normal, view) < 0.0 ? -normal : normal;
        float fibers = noise(vPosition * vec3(70.0, 24.0, 70.0));
        float crinkle = noise(vPosition * vec3(14.0, 5.0, 14.0));
        normal = roughen(normal, fibers * 0.0016 + crinkle * 0.010, 1.0);
        float crumbs = noise(vPosition * 30.0) * 0.6 + noise(vPosition * 64.0) * 0.4;
        float baked = clamp((vColor.r - vColor.b) * 2.2, 0.0, 1.0);
        albedo *= mix(1.0, 0.78 + 0.40 * crumbs, baked);
        softness = 0.6;
        sharpness = 14.0;
        scatter = vec3(0.10, 0.06, 0.03);
    } else if (material == STAND) {
        normal = roughen(normal, noise(vPosition * 85.0) * 0.0016, 1.0);
        float top = smoothstep(0.7, 0.95, vNormal.y);
        shadow = mix(1.0, castShadow(vPosition, key), top);
        occlusion = mix(1.0, mix(0.4, 1.0, smoothstep(0.56, 0.86, length(vPosition.xz))), top);
        sharpness = 12.0;
    } else if (material == CANDY) {
        normal = roughen(normal, noise(vPosition * 60.0) * 0.0018, 1.0);
        softness = 0.35;
        sharpness = 26.0;
    }

    float facing = dot(normal, key);
    float diffuse = max((facing + softness) / (1.0 + softness), 0.0) * shadow;
    vec3 ambient = mix(vec3(0.33, 0.26, 0.27), vec3(0.50, 0.50, 0.52), normal.y * 0.5 + 0.5) * occlusion;
    vec3 light = ambient + vec3(0.78, 0.74, 0.67) * diffuse;
    light += scatter * (1.0 - smoothstep(0.0, 0.6, abs(facing)));

    vec3 toTip = uTip - vPosition;
    float falloff = 1.0 / (0.35 + dot(toTip, toTip) * 1.6);
    float sparkDiffuse = max(dot(normal, normalize(toTip)), 0.0);
    light += vec3(1.0, 0.55, 0.18) * sparkDiffuse * falloff * uFlicker * 0.4;

    float highlight = pow(max(dot(normal, normalize(key + view)), 0.0), sharpness) * shadow;
    vec3 color = albedo * light + vec3(highlight * gloss * 0.6);
    fragColor = vec4(pow(toneMap(color), vec3(1.0 / 2.2)), 1.0);
}
