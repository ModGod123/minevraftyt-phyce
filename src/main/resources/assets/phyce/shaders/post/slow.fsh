#version 330
#extension GL_ARB_separate_shader_objects : require
// Made by tools/effects.mjs from the original's effect list. Change it there, not here.
#include <minecraft:globals.glsl>
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
uniform sampler2D InSampler;
uniform sampler2D SlowSampler;
void main() { fragColor = vec4(mix(texture(SlowSampler, texCoord).rgb, texture(InSampler, texCoord).rgb, max(1. - exp(-TripTime.x * .9), .004)), 1.); }
