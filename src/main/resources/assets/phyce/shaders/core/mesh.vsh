#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:light.glsl>
#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:sample_lightmap.glsl>
#include <phyce:bend.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec4 Normal;
layout(location = 3) in vec4 Material;
layout(location = 4) in vec2 UV0;
layout(location = 5) in vec4 PlaceX;
layout(location = 6) in vec4 PlaceY;
layout(location = 7) in vec4 PlaceZ;
layout(location = 8) in vec4 Paint;
layout(location = 9) in ivec2 UV2;
layout(location = 10) in vec2 Extra;

uniform sampler2D Sampler2;

layout(location = 0) out vec3 toEye;
layout(location = 1) out vec4 color;
layout(location = 2) out vec3 normal;
layout(location = 3) out vec4 material;
layout(location = 4) out vec2 uv;
layout(location = 5) out vec4 light;

void main() {
    vec4 p = vec4(Position, 1.0);
    vec3 pos = vec3(dot(PlaceX, p), dot(PlaceY, p), dot(PlaceZ, p));
    // Dividing by the squared scale keeps normals right on wheels, which are stretched.
    vec3 size = vec3(PlaceX.x * PlaceX.x + PlaceY.x * PlaceY.x + PlaceZ.x * PlaceZ.x, PlaceX.y * PlaceX.y + PlaceY.y * PlaceY.y + PlaceZ.y * PlaceZ.y, PlaceX.z * PlaceX.z + PlaceY.z * PlaceY.z + PlaceZ.z * PlaceZ.z);
    vec3 n = Normal.xyz / max(size, vec3(1e-8));
    normal = vec3(dot(PlaceX.xyz, n), dot(PlaceY.xyz, n), dot(PlaceZ.xyz, n));
#ifdef LOOK_LEAVES
    float t = GameTime * 1200.0;
    vec3 w = pos + vec3(CameraBlockPos) - CameraOffset;
    pos += vec3(sin(t * 1.3 + w.x * 0.7 + w.y), 0.4 * sin(t * 1.9 + w.z), cos(t * 1.1 + w.z * 0.8 + w.y)) * 0.025;
#endif
    if (ProjMat[3][3] < 0.5) pos = phyce_bend(pos, vec3(PlaceX.w, PlaceY.w, PlaceZ.w), 1.0);
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);
    toEye = -pos;
    color = vec4(mix(Color.rgb, Color.rgb * Paint.rgb, Material.a), Color.a);
    material = vec4(Material.rgb * vec3(1.0, 1.0, Extra.x), 0.0);
    uv = UV0;
    light = sample_lightmap(Sampler2, UV2);
}
