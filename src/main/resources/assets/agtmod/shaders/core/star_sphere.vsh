#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;

void main() {
    vec4 worldRel = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * worldRel;
    vertexDistance = fog_distance(ModelViewMat, Position, FogShape);
    vertexColor = Color;
}
