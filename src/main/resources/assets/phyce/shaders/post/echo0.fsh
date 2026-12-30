#version 330
#extension GL_ARB_separate_shader_objects : require
// Made by tools/effects.mjs from the original's effect list. Change it there, not here.
#include <minecraft:globals.glsl>
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
uniform sampler2D InSampler;
void main() { if (int(TripTime.y) != 0) discard; fragColor = vec4(texture(InSampler, texCoord).rgb, 1.); }
