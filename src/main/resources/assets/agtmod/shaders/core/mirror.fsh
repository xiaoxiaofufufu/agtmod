#version 150

uniform sampler2D Sampler0;
uniform vec2 ScreenSize;

in vec4 vertexColor;

out vec4 fragColor;

const int NUM_SAMPLES = 80;
const float BLUR_RADIUS = 9.0;
const float GOLDEN_ANGLE = 2.399963;

void main() {
    vec2 uv = gl_FragCoord.xy / ScreenSize;
    vec2 texelSize = 1.0 / ScreenSize;

    vec3 blurred = vec3(0.0);
    float totalWeight = 0.0;

    for (int i = 0; i < NUM_SAMPLES; i++) {
        float t = (float(i) + 0.5) / float(NUM_SAMPLES);
        float r = BLUR_RADIUS * sqrt(t);
        float theta = float(i) * GOLDEN_ANGLE;
        vec2 offset = vec2(cos(theta), sin(theta)) * r * texelSize;

        vec2 sampleUV = uv + offset;
        sampleUV = clamp(sampleUV, texelSize * 0.5, 1.0 - texelSize * 0.5);

        float lod = log2(max(r, 1.0) / 3.0);
        lod = max(lod, 0.0);

        float w = 1.0 - t * t;
        blurred += textureLod(Sampler0, sampleUV, lod).rgb * w;
        totalWeight += w;
    }

    blurred /= totalWeight;

    vec3 glassTint = vec3(0.72, 0.80, 0.88);
    vec3 color = mix(blurred, glassTint, 0.25);

    fragColor = vec4(color, 0.65);
}
