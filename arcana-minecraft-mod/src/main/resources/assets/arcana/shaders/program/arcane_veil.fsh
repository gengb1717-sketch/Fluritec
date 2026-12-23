#version 150

uniform sampler2D DiffuseSampler;
uniform vec4 ColorModulate;
in vec2 texCoord;
out vec4 fragColor;

float ringBand(float radius, float target, float width) {
    float d = abs(radius - target);
    return 1.0 - smoothstep(width * 0.35, width, d);
}

float glyphArc(float angle, float radius) {
    float spokes = abs(sin(angle * 9.0 + radius * 18.0));
    float teeth = smoothstep(0.82, 0.98, spokes);
    float gate = smoothstep(0.30, 0.34, radius) * (1.0 - smoothstep(0.66, 0.70, radius));
    return teeth * gate;
}

void main() {
    vec4 scene = texture(DiffuseSampler, texCoord) * ColorModulate;
    vec2 p = (texCoord - vec2(0.5)) * vec2(1.72, 1.0);
    float radius = length(p);
    float angle = atan(p.y, p.x);

    float outer = ringBand(radius, 0.58, 0.018);
    float inner = ringBand(radius, 0.34, 0.010);
    float glyph = glyphArc(angle, radius);
    float orbit = ringBand(radius, 0.48 + 0.018 * sin(angle * 5.0), 0.006);
    float mask = clamp(outer * 0.65 + inner * 0.42 + glyph * 0.12 + orbit * 0.22, 0.0, 1.0);

    vec3 cyan = vec3(0.28, 0.78, 1.0);
    vec3 violet = vec3(0.66, 0.42, 1.0);
    vec3 rune = mix(cyan, violet, 0.5 + 0.5 * sin(angle * 3.0));
    float vignette = 1.0 - smoothstep(0.62, 1.02, radius);
    scene.rgb += rune * mask * vignette * 0.19;
    fragColor = scene;
}
