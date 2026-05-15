#version 150

// 星空：stars + bg（Auroras / nimitz，CC BY-NC-SA 3.0）
// 极光体积：triNoise2d + aurora（同上）

#moj_import <fog.glsl>

uniform mat4 InvViewProjMat;
uniform vec3 CameraPos;
uniform vec2 ScreenSize;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float StarTime;
uniform float StarResolution;

#define time StarTime

in float vertexDistance;
in vec4 vertexColor;

out vec4 fragColor;

const int AURORA_STEPS_I = 50;

mat2 mm2(in float a) {
    float c = cos(a), s = sin(a);
    return mat2(c, s, -s, c);
}

const mat2 m2 = mat2(0.95534, 0.29552, -0.29552, 0.95534);

float tri(in float x) {
    return clamp(abs(fract(x) - 0.5), 0.01, 0.49);
}

vec2 tri2(in vec2 p) {
    return vec2(tri(p.x) + tri(p.y), tri(p.y + tri(p.x)));
}

float triNoise2d(in vec2 p, float spd) {
    float z = 1.8;
    float z2 = 2.5;
    float rz = 0.0;
    p *= mm2(p.x * 0.06);
    vec2 bp = p;
    for (float i = 0.0; i < 5.0; i++) {
        vec2 dg = tri2(bp * 1.85) * 0.75;
        dg *= mm2(time * spd);
        p -= dg / z2;

        bp *= 1.3;
        z2 *= 0.45;
        z *= 0.42;
        p *= 1.21 + (rz - 1.0) * 0.02;

        rz += tri(p.x + tri(p.y)) * z;
        p *= -m2;
    }
    return clamp(1.0 / pow(rz * 29.0, 1.3), 0.0, 0.55);
}

float hash21(in vec2 n) {
    return fract(sin(dot(n, vec2(12.9898, 4.1414))) * 43758.5453);
}

vec3 hash33(vec3 p3) {
    p3 = fract(p3 * vec3(0.1031, 0.11369, 0.13787));
    p3 += dot(p3, p3.yxz + 19.19);
    return fract(vec3(
        (p3.x + p3.y) * p3.z,
        (p3.x + p3.z) * p3.y,
        (p3.y + p3.z) * p3.x
    ));
}

vec4 aurora(vec3 ro, vec3 rd, vec2 ditherSeed) {
    vec4 col = vec4(0.0);
    vec4 avgCol = vec4(0.0);

    float rdDenom = max(rd.y * 2.0 + 0.4, 0.18);

    for (int ii = 0; ii < AURORA_STEPS_I; ii++) {
        float i = float(ii);
        float of = 0.006 * hash21(ditherSeed + vec2(i * 0.37, i * 0.13)) * smoothstep(0.0, 15.0, i);
        float pt = ((0.8 + pow(i, 1.4) * 0.002) - ro.y) / rdDenom;
        pt -= of;
        vec3 bpos = ro + pt * rd;
        vec2 p = bpos.zx;
        float rzt = triNoise2d(p, 0.06);
        vec4 col2 = vec4(0.0, 0.0, 0.0, rzt);
        col2.rgb = (sin(1.0 - vec3(2.15, -0.5, 1.2) + i * 0.043) * 0.5 + 0.5) * rzt;
        avgCol = mix(avgCol, col2, 0.5);
        col += avgCol * exp2(-i * 0.065 - 2.5) * smoothstep(0.0, 5.0, i);
    }

    col *= clamp(rd.y * 15.0 + 0.4, 0.0, 1.0);
    return col * 1.8;
}

vec3 stars(in vec3 p) {
    vec3 c = vec3(0.0);
    float res = StarResolution * 1.0;

    for (float i = 0.0; i < 4.0; i++) {
        vec3 q = fract(p * (0.15 * res)) - 0.5;
        vec3 id = floor(p * (0.15 * res));
        vec2 rn = hash33(id).xy;
        float c2 = 1.0 - smoothstep(0.0, 0.6, length(q));
        c2 *= step(rn.x, 0.0005 + i * i * 0.001);
        c += c2 * (mix(vec3(1.0, 0.49, 0.1), vec3(0.75, 0.9, 1.0), rn.y) * 0.1 + 0.9);
        p *= 1.3;
    }
    return c * c * 0.8;
}

vec3 bg(in vec3 rd) {
    float sd = dot(normalize(vec3(-0.5, -0.6, 0.9)), rd) * 0.5 + 0.5;
    sd = pow(sd, 5.0);
    vec3 col = mix(vec3(0.05, 0.1, 0.2), vec3(0.1, 0.05, 0.2), sd);
    return col * 0.63;
}

/** 每像素世界视线：inverse(Proj*View) 反投影，偏航/俯仰均与原版相机一致并钉在世界 */
vec3 worldRayDirFromFragCoord() {
    vec2 ndc;
    ndc.x = 2.0 * gl_FragCoord.x / max(ScreenSize.x, 1.0) - 1.0;
    ndc.y = 1.0 - 2.0 * gl_FragCoord.y / max(ScreenSize.y, 1.0);

    vec4 worldH = InvViewProjMat * vec4(ndc, 1.0, 1.0);
    vec3 worldFar = worldH.xyz / max(worldH.w, 1e-6);
    return normalize(worldFar - CameraPos);
}

void main() {
    vec3 rd = worldRayDirFromFragCoord();
    vec2 ditherSeed = rd.xy * 1833.0 + rd.z * 577.0;

    vec3 col = bg(rd);

    // aurora() 假定视线 Y 与体积「天顶」一致；反投影与原版 Shadertoy 轴向相反时会把极光压到球底
    vec3 rdAur = vec3(rd.x, -rd.y, rd.z);
    vec3 ro = vec3(0.0, 0.0, -6.7);
    vec4 aurRaw = max(aurora(ro, rdAur, ditherSeed), vec4(0.0));
    vec4 aur = smoothstep(vec4(0.0), vec4(1.5), aurRaw);

    col += stars(rd);

    col = col * (1.0 - aur.a) + aur.rgb;

    float tw = 0.94 + 0.06 * sin(StarTime * 0.07 + dot(rd, vec3(12.9898, 78.233, 45.164)));
    col *= tw;

    vec4 texel = vec4(col, 1.0);
    texel *= ColorModulator;
    vec4 fogged = linear_fog(texel, vertexDistance, FogStart, FogEnd, FogColor);
    fragColor = vec4(fogged.rgb, 1.0);
}
