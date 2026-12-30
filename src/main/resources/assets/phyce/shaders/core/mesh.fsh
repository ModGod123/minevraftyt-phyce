#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:light.glsl>
#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <phyce:woods.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec3 toEye;
layout(location = 1) in vec4 color;
layout(location = 2) in vec3 normal;
layout(location = 3) in vec4 material;
layout(location = 4) in vec2 uv;
layout(location = 5) in vec4 light;
layout(location = 6) in vec3 world;
layout(location = 7) in vec3 second;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 c = color;
#ifdef LOOK_LEAVES
    vec4 leaf = texture(Sampler0, uv);
    if (leaf.a < 0.45) discard;
    c.rgb *= leaf.rgb;
#endif
    float lamp = 0.0;
#ifdef LOOK_LAND
    // Moss and leaf litter in the wood's color, a trodden path, and here and there a soft edge that glows.
    vec2 q = world.xz; float n1 = woods_noise(q * 0.9), n2 = woods_noise(q * 5.0), n3 = woods_noise(q * 23.0), n4 = woods_noise(q * 61.0), d = abs(q.x - woods_path(q.y)) + (n1 - 0.5) * 0.9 + (n2 - 0.5) * 0.3, on = smoothstep(1.7, 0.9, d);
    vec3 moss = mix(vec3(0.44, 0.56, 0.27), vec3(0.66, 0.76, 0.42), n2 * 0.6 + n3 * 0.4) * c.rgb * (0.62 + 0.7 * woods_noise(q * 0.23)) * (0.72 + 0.5 * n4) * 1.25;
    vec3 dirt = mix(vec3(0.27, 0.20, 0.14), vec3(0.52, 0.42, 0.31), n3 * 0.55 + n4 * 0.45) * (0.8 + 0.4 * n2); dirt = mix(dirt, vec3(0.60, 0.56, 0.50), smoothstep(0.80, 0.86, woods_noise(q * 9.0)) * 0.6);
    c.rgb = mix(moss, dirt, on);
    lamp = smoothstep(0.55, 0.8, woods_noise(q * 2.3 + GameTime * 60.0)) * smoothstep(3.4, 1.5, d) * smoothstep(0.8, 1.6, d) * (0.08 + 0.75 * TripWorld.z) * (0.6 + 0.4 * sin(GameTime * 1560.0 + q.y * 0.8));
#endif
    vec3 n = normalize(normal), eye = normalize(toEye);
#ifndef LOOK_SOLID
    if (dot(n, eye) < 0.0) n = -n;
#endif
    float rough = material.r, metal = material.g, glow = clamp(material.b, 0.0, 1.0);
    vec3 lit = minecraft_mix_light(Light0_Direction, Light1_Direction, n, vec4(c.rgb, 1.0)).rgb;
    // A highlight from the brighter light, and a soft picture of sky over ground, so that chrome and lacquer read as such.
    float gloss = 1.0 - rough;
    float shine = pow(max(dot(n, normalize(Light0_Direction + eye)), 0.0), mix(6.0, 160.0, gloss * gloss)) * gloss * gloss;
    vec3 back = reflect(-eye, n);
    vec3 sky = mix(vec3(0.24, 0.23, 0.22), vec3(0.78, 0.86, 0.95), smoothstep(-0.15, 0.35, back.y));
    float edge = mix(0.04, 1.0, pow(1.0 - max(dot(n, eye), 0.0), 5.0));
    vec3 tint = mix(vec3(1.0), c.rgb, metal);
    lit = mix(lit, sky * tint, gloss * mix(edge, 0.55, metal)) + shine * tint * 0.9;
    vec3 seen = mix(lit * light.rgb, c.rgb, glow) + second * lamp;
    float a = 1.0;
#ifdef LOOK_GLASS
    a = clamp(c.a + edge * gloss * 0.6 + shine, 0.0, 1.0);
#endif
    fragColor = apply_fog(vec4(seen, a), fog_spherical_distance(toEye), fog_cylindrical_distance(toEye), FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
