#version 300 es
layout(location = 0) in vec2 aCorner;
layout(location = 1) in vec4 aSeed;
uniform mat4 uViewProjection;
uniform vec3 uTip;
uniform float uTime;
uniform float uAspect;
out vec2 vCorner;
out float vProgress;
out float vTwinkle;

vec3 hash(vec3 value) {
    vec3 mixed = fract(value * vec3(0.1031, 0.1030, 0.0973));
    mixed += dot(mixed, mixed.yxz + 33.33);
    return fract((mixed.xxy + mixed.yxx) * mixed.zyx);
}

vec3 travel(vec3 velocity, float age) {
    float drag = (1.0 - exp(-1.1 * age)) / 1.1;
    return uTip + velocity * drag + vec3(0.0, -1.5, 0.0) * age * age;
}

void main() {
    float life = mix(0.35, 1.25, aSeed.x);
    float phase = uTime / life + aSeed.y;
    float progress = fract(phase);
    vec3 random = hash(vec3(aSeed.z * 811.0, aSeed.w * 677.0, mod(floor(phase), 509.0)));
    float azimuth = random.x * 6.2831853;
    float spread = 0.72 * pow(random.y, 0.8);
    float speed = mix(1.3, 3.7, random.z);
    vec3 velocity = vec3(cos(azimuth) * sin(spread), cos(spread), sin(azimuth) * sin(spread)) * speed;

    float age = progress * life;
    vec4 head = uViewProjection * vec4(travel(velocity, age), 1.0);
    vec4 tail = uViewProjection * vec4(travel(velocity, max(age - 0.045, 0.0)), 1.0);
    vec2 direction = (head.xy / head.w - tail.xy / tail.w) * vec2(uAspect, 1.0);
    direction = length(direction) < 0.00001 ? vec2(0.0, 1.0) : normalize(direction);
    float size = 0.027 * mix(1.0, 0.35, progress);
    vec2 offset = vec2(-direction.y, direction.x) * aCorner.x + direction * (aCorner.y * 2.0 - 1.0);

    vec4 center = mix(tail, head, aCorner.y);
    center.xy += offset * size * vec2(1.0 / uAspect, 1.0) * 2.4;
    gl_Position = center;
    vCorner = vec2(aCorner.x, aCorner.y * 2.0 - 1.0);
    vProgress = progress;
    vTwinkle = 0.65 + 0.35 * sin(uTime * 40.0 + aSeed.w * 90.0);
}
