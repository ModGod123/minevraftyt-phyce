#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:light.glsl>
#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:sample_lightmap.glsl>
#include <phyce:bend.glsl>
#include <phyce:woods.glsl>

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
layout(location = 11) in vec4 Dents;
layout(location = 12) in vec4 Middle;

uniform sampler2D Sampler2;

layout(location = 0) out vec3 toEye;
layout(location = 1) out vec4 color;
layout(location = 2) out vec3 normal;
layout(location = 3) out vec4 material;
layout(location = 4) out vec2 uv;
layout(location = 5) out vec4 light;
layout(location = 6) out vec3 world;
layout(location = 7) out vec3 second;

void main() {
    vec4 p = vec4(Position, 1.0); vec3 crushed = vec3(0.0);
    if (Dents.x + Dents.y > 0.0) {
        // A car that has hit something: its ends, sides and roof are pushed in, and the metal creases.
        vec3 m = Position + Middle.xyz; float L = Dents.w, W = Middle.w, H = floor(Dents.z / 8.0) / 16.0, crease = mod(Dents.z, 8.0);
        float front = mod(Dents.x, 32.0) / 31.0, rear = floor(Dents.x / 32.0) / 31.0, left = mod(Dents.y, 32.0) / 31.0, right = mod(floor(Dents.y / 32.0), 32.0) / 31.0, roof = floor(Dents.y / 1024.0) / 31.0;
        vec3 fold = vec3(sin(m.y * 13.0 + m.z * 7.0) + sin(m.z * 23.0 + m.x * 5.0) * 0.6, sin(m.x * 11.0 + m.z * 9.0) + sin(m.x * 27.0 - m.z * 6.0) * 0.6, sin(m.x * 9.0 + m.y * 14.0) + sin(m.x * 21.0 + m.y * 8.0) * 0.6);
        float f = front * smoothstep(L * 0.3, L, -m.z), r = rear * smoothstep(L * 0.3, L, m.z), along = exp(-m.z * m.z / (L * L) * 3.0), a = left * smoothstep(W * 0.35, W, -m.x) * along, b = right * smoothstep(W * 0.35, W, m.x) * along, t = roof * smoothstep(0.55, 1.0, m.y / H);
        float all = f + r + a + b + t; crushed = fold * all;
        p.xyz += vec3((a - b) * W * 0.62, -(f + r) * 0.12 * smoothstep(0.3, 1.0, m.y) - t * H * 0.34, (f - r) * L * 0.46) + fold * all * crease * 0.055;
    }
    vec3 pos = vec3(dot(PlaceX, p), dot(PlaceY, p), dot(PlaceZ, p));
    // Dividing by the squared scale keeps normals right on wheels, which are stretched.
    vec3 size = vec3(PlaceX.x * PlaceX.x + PlaceY.x * PlaceY.x + PlaceZ.x * PlaceZ.x, PlaceX.y * PlaceX.y + PlaceY.y * PlaceY.y + PlaceZ.y * PlaceZ.y, PlaceX.z * PlaceX.z + PlaceY.z * PlaceY.z + PlaceZ.z * PlaceZ.z);
    vec3 n = normalize(Normal.xyz + crushed * 0.45) / max(size, vec3(1e-8));
    normal = vec3(dot(PlaceX.xyz, n), dot(PlaceY.xyz, n), dot(PlaceZ.xyz, n));
    vec3 cam = vec3(CameraBlockPos) - CameraOffset; int glow2 = int(Extra.y + 0.5);
    second = vec3(float(glow2 >> 16 & 255), float(glow2 >> 8 & 255), float(glow2 & 255)) / 255.0;
#ifdef LOOK_LAND
    // One sheet that slides along under the player in whole steps and takes its shape here.
    vec2 g = pos.xz + cam.xz; pos.y = woods_hill(g) + WOODS_BASE - cam.y;
    normal = normalize(vec3(woods_hill(g - vec2(0.4, 0.0)) - woods_hill(g + vec2(0.4, 0.0)), 0.8, woods_hill(g - vec2(0.0, 0.4)) - woods_hill(g + vec2(0.0, 0.4))));
#endif
#ifdef LOOK_FLOOR
    float span = Material.r * 255.0; vec2 c0 = UV0 * span; c0 += floor((TripFocus.xz - c0) / span + 0.5) * span;
    float off = abs(c0.x - woods_path(c0.y)), sc = smoothstep(span * 0.5, span * 0.36, distance(c0, TripFocus.xz)) * smoothstep(1.0, 2.0, off), ft = GameTime * 1200.0;
    pos = Position * sc; pos.xz += (sin(ft * 1.4 + c0.x * 0.4 + c0.y * 0.3) * 0.16 + sin(ft * 3.1 + c0.y) * 0.05) * pos.y * 0.8;
    pos += vec3(c0.x, woods_hill(c0) - 0.03 + WOODS_BASE, c0.y) - cam; normal = vec3(0.0, 1.0, 0.0);
#endif
#ifdef LOOK_LEAVES
    float t = GameTime * 1200.0;
    vec3 w = pos + vec3(CameraBlockPos) - CameraOffset;
    pos += vec3(sin(t * 1.3 + w.x * 0.7 + w.y), 0.4 * sin(t * 1.9 + w.z), cos(t * 1.1 + w.z * 0.8 + w.y)) * 0.025;
#endif
    #if defined(LOOK_LAND) || defined(LOOK_FLOOR)
    pos = phyce_bend(pos);
#else
    if (ProjMat[3][3] < 0.5) pos = phyce_bend(pos, vec3(PlaceX.w, PlaceY.w, PlaceZ.w), 1.0);
#endif
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);
    toEye = -pos;
    color = vec4(mix(Color.rgb, Color.rgb * Paint.rgb, Material.a), Color.a);
    material = vec4(Material.rgb * vec3(1.0, 1.0, Extra.x), 0.0);
#ifdef LOOK_FLOOR
    color.rgb = Material.a > 0.5 ? Color.rgb * mix(Paint.rgb, vec3(1.0), 0.25) * (0.85 + 0.5 * Color.a) : mix(Color.rgb, second, Material.g);
    material = vec4(0.8, 0.0, Material.b, 0.0);
#endif
    world = pos + cam;
    uv = UV0;
    light = sample_lightmap(Sampler2, UV2);
}
