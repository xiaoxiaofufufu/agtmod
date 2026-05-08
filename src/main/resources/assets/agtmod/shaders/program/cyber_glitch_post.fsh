#version 150

uniform sampler2D DiffuseSampler;
uniform float Time;
uniform float Intensity;
uniform float Speed;

in vec2 texCoord;
out vec4 fragColor;

float random2d(vec2 n) {
    return fract(sin(dot(n, vec2(12.9898, 4.1414))) * 43758.5453);
}

float randomRange(in vec2 seed, in float minV, in float maxV) {
    return minV + random2d(seed) * (maxV - minV);
}

float insideRange(float v, float bottom, float top) {
    return step(bottom, v) - step(top, v);
}

void main() {
    float AMT = clamp(Intensity, 0.0, 1.0) * 0.85;
    float phase = floor(Time * Speed * 12.0);

    vec2 uv = texCoord;
    vec3 outCol = texture(DiffuseSampler, uv).rgb;

    float maxOffset = AMT * 0.5;
    float sliceCount = clamp(10.0 * AMT, 1.0, 10.0);
    for (int i = 0; i < 10; i++) {
        float fi = float(i);
        if (fi < sliceCount) {
            float sliceY = random2d(vec2(phase, 2345.0 + fi));
            float sliceH = random2d(vec2(phase, 9035.0 + fi)) * 0.25;
            float hOffset = randomRange(vec2(phase, 9625.0 + fi), -maxOffset, maxOffset);
            vec2 uvOff = uv + vec2(hOffset, 0.0);
            if (insideRange(uv.y, sliceY, fract(sliceY + sliceH)) > 0.5) {
                outCol = texture(DiffuseSampler, uvOff).rgb;
            }
        }
    }

    float maxColOffset = AMT / 6.0;
    float rnd = random2d(vec2(phase, 9545.0));
    vec2 colOffset = vec2(
        randomRange(vec2(phase, 9545.0), -maxColOffset, maxColOffset),
        randomRange(vec2(phase, 7205.0), -maxColOffset, maxColOffset)
    );
    if (rnd < 0.33) {
        outCol.r = texture(DiffuseSampler, uv + colOffset).r;
    } else if (rnd < 0.66) {
        outCol.g = texture(DiffuseSampler, uv + colOffset).g;
    } else {
        outCol.b = texture(DiffuseSampler, uv + colOffset).b;
    }

    fragColor = vec4(outCol, 1.0);
}
