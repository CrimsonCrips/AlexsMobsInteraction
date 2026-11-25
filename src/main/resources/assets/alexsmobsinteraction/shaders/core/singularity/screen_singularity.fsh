#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 ScreenSize;
uniform float GameTime;
uniform float Progress;

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec2 pixel = gl_FragCoord.xy;
    vec2 center = ScreenSize * 0.5;
    vec2 rel = pixel - center;
    float unit = max(length(ScreenSize) * 0.5, 1.0);
    float r = length(rel) / unit;
    float t = clamp(Progress, 0.0, 1.0);

    float holeSize = smoothstep(0.0, 0.25, t) * (1.0 - smoothstep(0.85, 1.0, t));
    float horizon = max(0.06 * holeSize, 0.0001);
    vec2 dir = r > 0.0001 ? rel / length(rel) : vec2(0.0);

    float bend = holeSize * 0.004 * unit / max(r - horizon * 0.5, 0.01) * (1.0 - smoothstep(0.15, 0.5, r));
    vec3 color = texture(Sampler1, (pixel + dir * bend) / ScreenSize).rgb;

    float shrink = pow(1.0 - smoothstep(0.1, 0.95, t), 1.5);
    if (shrink > 0.0001) {
        float twist = t * t * 12.0 / (0.25 + r * 3.0);
        float c = cos(twist);
        float s = sin(twist);
        vec2 source = center + mat2(c, s, -s, c) * rel / shrink;
        if (source.x >= 0.0 && source.y >= 0.0 && source.x <= ScreenSize.x && source.y <= ScreenSize.y) {
            vec3 consumed = texture(Sampler0, source / ScreenSize).rgb;
            color = mix(consumed, consumed * vec3(0.55, 0.3, 1.0), t);
        }
    }

    float time = GameTime * 1200.0;
    float angle = atan(rel.y, rel.x);
    float swirl = 0.5 + 0.5 * sin(angle * 3.0 + 1.0 / max(r, 0.02) - time * 6.0);
    float disk = smoothstep(horizon, horizon * 1.6, r) * (1.0 - smoothstep(horizon * 1.6, horizon * 4.0, r));
    vec3 diskColor = mix(vec3(0.35, 0.05, 0.75), vec3(0.95, 0.75, 1.0), swirl);
    color += diskColor * disk * (0.25 + 0.75 * swirl) * holeSize;

    float ring = exp(-pow((r - horizon * 1.08) / (0.003 + 0.006 * holeSize), 2.0));
    color += vec3(1.0, 0.85, 1.0) * ring * holeSize * 1.5;

    float shadow = (1.0 - smoothstep(horizon * 0.92, horizon * 1.02, r)) * step(0.001, holeSize);
    color = mix(color, vec3(0.0), shadow);

    fragColor = vec4(color, 1.0);
}
