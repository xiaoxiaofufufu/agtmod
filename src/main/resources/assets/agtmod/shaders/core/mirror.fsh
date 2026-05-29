#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 ScreenSize;
uniform mat4 ProjViewMat;
uniform mat4 InvProjViewMat;
uniform vec3 CameraPos;

in vec3 fragNormal;

out vec4 fragColor;

const int MAX_STEPS = 150;
const float STEP_SIZE = 0.02;
const int REFINE_STEPS = 4;
const float DEPTH_BIAS = 0.001;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

void main() {
    vec2 screenUV = gl_FragCoord.xy / ScreenSize;

    vec4 clipPos = vec4(screenUV * 2.0 - 1.0, gl_FragCoord.z * 2.0 - 1.0, 1.0);
    vec4 worldPosH = InvProjViewMat * clipPos;
    vec3 worldPos = worldPosH.xyz / worldPosH.w;

    vec3 viewDir = normalize(worldPos - CameraPos);
    vec3 normal = normalize(fragNormal);
    vec3 reflectDir = reflect(viewDir, normal);

    float NdotR = dot(normal, reflectDir);
    if (NdotR < 0.01) {
        fragColor = vec4(0.0);
        return;
    }

    float jitter = hash(gl_FragCoord.xy) * STEP_SIZE;

    float hitT = -1.0;

    for (int i = 0; i < MAX_STEPS; i++) {
        float t = jitter + STEP_SIZE * float(i);
        vec3 rayPos = worldPos + reflectDir * t;

        vec4 rayClipH = ProjViewMat * vec4(rayPos, 1.0);
        if (rayClipH.w <= 0.0) break;
        vec3 rayNDC = rayClipH.xyz / rayClipH.w;
        vec2 rayUV = rayNDC.xy * 0.5 + 0.5;

        if (rayUV.x < 0.0 || rayUV.x > 1.0 || rayUV.y < 0.0 || rayUV.y > 1.0) {
            break;
        }

        float sampledDepth = texture(Sampler1, rayUV).r;
        float rayDepth = rayNDC.z * 0.5 + 0.5;

        if (rayDepth > sampledDepth + DEPTH_BIAS) {
            hitT = t;
            break;
        }
    }

    if (hitT > 0.0) {
        float tMin = hitT - STEP_SIZE;
        float tMax = hitT;
        for (int i = 0; i < REFINE_STEPS; i++) {
            float tMid = (tMin + tMax) * 0.5;
            vec3 rayPos = worldPos + reflectDir * tMid;
            vec4 rayClipH = ProjViewMat * vec4(rayPos, 1.0);
            vec3 rayNDC = rayClipH.xyz / rayClipH.w;
            vec2 rayUV = rayNDC.xy * 0.5 + 0.5;
            float sampledDepth = texture(Sampler1, rayUV).r;
            float rayDepth = rayNDC.z * 0.5 + 0.5;

            if (rayDepth > sampledDepth + DEPTH_BIAS) {
                tMax = tMid;
            } else {
                tMin = tMid;
            }
        }

        float tFinal = (tMin + tMax) * 0.5;
        vec3 finalPos = worldPos + reflectDir * tFinal;
        vec4 finalClipH = ProjViewMat * vec4(finalPos, 1.0);
        vec3 finalNDC = finalClipH.xyz / finalClipH.w;
        vec2 finalUV = clamp(finalNDC.xy * 0.5 + 0.5, 0.0, 1.0);

        fragColor = texture(Sampler0, finalUV);
        fragColor.a = 0.75;
    } else {
        fragColor = vec4(0.0);
    }
}
