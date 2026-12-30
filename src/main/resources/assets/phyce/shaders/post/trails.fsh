#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>
#include <phyce:effects.glsl>

// Bright things stay where they were for a moment. Before is the last picture this made.

uniform sampler2D InSampler;
uniform sampler2D BeforeSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec3 now = texture(InSampler, texCoord).rgb; float k = Trip[FX_TRAILS].x;
    if (k > 0.001) { vec3 before = texture(BeforeSampler, texCoord).rgb * (0.86 + 0.08 * min(k, 1.0)) - 0.004; now = mix(now, max(now, before), min(k * 1.3, 0.92)); }
    fragColor = vec4(now, 1.0);
}
