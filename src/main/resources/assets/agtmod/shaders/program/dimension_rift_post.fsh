#version 150

uniform sampler2D DiffuseSampler;
uniform float Progress;
uniform float Time;
uniform vec2 OutSize;

in vec2 texCoord;
out vec4 fragColor;

float hash21(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float easeInCubic(float t) {
    return t * t * t;
}

/** 慢→骤快→在峰值维持穿梭感（末段不坍缩回原位） */
float riftEnvelope(float p) {
    if (p < 0.10) {
        return easeInCubic(p / 0.10) * 0.28;
    }
    if (p < 0.45) {
        float t = (p - 0.10) / 0.35;
        return mix(0.28, 1.0, easeInCubic(t));
    }
    return 1.0;
}

vec2 aspectCorrect(vec2 uv) {
    float aspect = OutSize.x / max(OutSize.y, 1.0);
    vec2 c = uv - 0.5;
    c.x *= aspect;
    return c;
}

vec3 sampleScene(vec2 uv) {
    return texture(DiffuseSampler, clamp(uv, 0.0, 1.0)).rgb;
}

vec3 sampleBlocky(vec2 uv, float pixelScale, float jitterAmt) {
    vec2 px = max(OutSize, vec2(1.0));
    float cells = pixelScale;
    vec2 q = floor(uv * px / cells) * cells / px;
    vec2 jitter = vec2(
        hash21(q * 97.0 + Time) - 0.5,
        hash21(q * 53.0 - Time) - 0.5
    ) * 0.35 / cells;
    return sampleScene(q + jitter * jitterAmt);
}

void main() {
    float p = clamp(Progress, 0.0, 1.0);
    float env = riftEnvelope(p);

    float phase1 = smoothstep(0.0, 0.10, p) * (1.0 - smoothstep(0.08, 0.16, p));
    float phase2 = smoothstep(0.08, 0.28, p);
    float holdTunnel = smoothstep(0.38, 0.48, p);
    float riftDrive = max(phase2, holdTunnel);

    vec2 uv = texCoord;
    vec2 ac = aspectCorrect(uv);
    float dist = length(ac);
    vec2 dir = dist > 1e-5 ? ac / dist : vec2(0.0, 1.0);
    vec2 riftDir = normalize(vec2(dir.x * 2.35, dir.y * 0.38));

    float edgeW = pow(clamp(dist * 1.55, 0.0, 1.0), 1.28);
    float centerKeep = 1.0 - smoothstep(0.0, 0.2, dist);
    float disp = env * edgeW * (1.0 - centerKeep * 0.88);

    float pinch = phase1 * (1.0 - dist * 1.8) * 0.018;
    vec2 work = uv - riftDir * pinch;

    float barrel = 1.0 + env * 0.42 * dist * dist * riftDrive;
    vec2 centered = work - 0.5;
    work = 0.5 + centered / barrel;

    float gridStr = phase1 * 0.55 + riftDrive * 0.4;
    vec2 gridOff = vec2(
        (step(0.5, fract(work.x * 48.0 + Time * 0.2)) - 0.5) * 0.004,
        (step(0.5, fract(work.y * 48.0 - Time * 0.15)) - 0.5) * 0.004
    ) * gridStr;
    work += gridOff;

    float stretch = riftDrive * edgeW * 0.12;
    work += riftDir * disp * 0.38;
    work += vec2(riftDir.x * stretch, riftDir.y * stretch * 0.25);

    work += vec2(
        sin(Time * 38.0 + p * 17.0),
        cos(Time * 41.0 - p * 13.0)
    ) * 0.0009 * env;

    float pixelCells = mix(2.0, 5.5, env);
    vec3 col = sampleBlocky(work, pixelCells, env);

    vec2 flow = riftDir * (0.02 + riftDrive * 0.05) * env;
    col = mix(col, sampleBlocky(work + flow, pixelCells + 1.0, env), riftDrive * 0.45);
    col = mix(col, sampleBlocky(work - flow * 0.6, pixelCells + 1.5, env), riftDrive * 0.3);

    col += sampleScene(work + riftDir * 0.014 * env) * 0.28;
    col += sampleScene(work + riftDir * 0.028 * env) * 0.18;
    col /= 1.46;

    float gray = dot(col, vec3(0.299, 0.587, 0.114));
    float tunnelBright = 1.0 + (1.0 - smoothstep(0.05, 0.45, dist)) * 0.75;
    col = mix(col, vec3(gray) * tunnelBright, env * 0.92);

    float line = (1.0 - smoothstep(0.0, 0.004 + riftDrive * 0.006, abs(uv.x - 0.5)));
    line *= (1.0 - smoothstep(0.35, 0.5, dist));
    col = mix(col, vec3(1.15, 1.18, 1.22), line * riftDrive * 0.95);

    if (dist > 0.72 && riftDrive > 0.2) {
        float frag = hash21(floor(uv * vec2(OutSize) / 6.0) + floor(Time * 12.0));
        if (frag > 0.92) {
            float tri = step(0.5, fract(uv.x * 40.0 + uv.y * 30.0));
            col = mix(col, vec3(0.85), tri * 0.35 * riftDrive);
        }
    }

    col *= 1.0 - edgeW * env * 0.65;

    float gridVis = phase1 * 0.22 + holdTunnel * 0.08;
    float gx = smoothstep(0.96, 1.0, fract(uv.x * 64.0));
    float gy = smoothstep(0.96, 1.0, fract(uv.y * 64.0));
    col = mix(col, vec3(0.7), (gx + gy) * gridVis);

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
