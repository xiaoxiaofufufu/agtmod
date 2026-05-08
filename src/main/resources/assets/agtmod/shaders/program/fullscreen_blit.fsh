#version 150

uniform sampler2D DiffuseSampler;
uniform vec4 ColorModulate;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 outColor = texture(DiffuseSampler, texCoord);
    fragColor = outColor * ColorModulate;
}
