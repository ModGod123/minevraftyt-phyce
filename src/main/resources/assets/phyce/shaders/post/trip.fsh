#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>
#include <phyce:effects.glsl>

// The picture bent, painted on and recolored. Trip[i] is strength, time, scale, frequency; TripMore[i] is direction, wander, style, seed; TripColor has 5 colors for each effect.

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

const float TAU = 6.2831853;

vec3 palette(int fx, float t) {
    t = fract(t) * 5.0;
    int i = int(t);
    return mix(TripColor[fx * 5 + i].rgb, TripColor[fx * 5 + (i + 1) % 5].rgb, smoothstep(0.0, 1.0, fract(t)));
}

vec2 turn(vec2 p, float a) { float s = sin(a), c = cos(a); return vec2(p.x * c - p.y * s, p.x * s + p.y * c); }

float depthAt(vec2 uv) { return texture(DepthSampler, uv).r; }

/** From the eye to what is seen here. */
vec3 seen(vec2 uv, float depth) {
    #ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
    float z = depth;
    #else
    float z = depth * 2.0 - 1.0;
    #endif
    vec4 p = TripBack * vec4(uv * 2.0 - 1.0, z, 1.0);
    return p.xyz / p.w;
}

vec2 project(vec3 rel) { vec4 p = TripForward * vec4(rel, 1.0); return p.xy / p.w * 0.5 + 0.5; }

// Geometry, each on a flat piece of wall or road

vec3 fractal(vec2 p) {
    vec4 f = Trip[FX_FRACTAL]; vec2 q = p * 0.32 * f.z; vec2 start = q; vec3 glow = vec3(0.0);
    for (float i = 0.0; i < 5.0; i++) {
        q = fract(q * 1.52) - 0.5;
        float d = length(q) * exp(-length(start) * 0.12);
        d = abs(sin(d * 8.0 * f.w + f.y * 0.55) / 8.0);
        glow += palette(FX_FRACTAL, length(start) * 0.1 + i * 0.21 + f.y * 0.04) * pow(0.011 / max(d, 0.002), 1.25);
    }
    return min(glow, vec3(1.4)) * f.x;
}

vec3 mandala(vec2 p) {
    vec4 f = Trip[FX_MANDALA]; vec2 cell = p * 0.27 * f.z, q = fract(cell) - 0.5; float odd = mod(floor(cell.x) + floor(cell.y), 2.0) * 2.0 - 1.0;
    float r = length(q) * 2.0, a = atan(q.y, q.x) + odd * f.y * 0.22, petals = 0.5 + 0.5 * cos(a * 12.0 * f.w), rings = sin((r - petals * 0.16) * 26.0 - f.y * 1.1);
    float line = smoothstep(0.55, 0.95, rings) * smoothstep(1.0, 0.82, r) + smoothstep(0.03, 0.0, abs(r - 0.3 - petals * 0.35));
    return palette(FX_MANDALA, r * 0.7 - f.y * 0.05) * line * 0.75 * f.x;
}

vec3 sacred(vec2 p) {
    vec4 f = Trip[FX_SACRED]; vec2 q = p * 0.75 * f.z; const vec2 s = vec2(1.0, 1.7320508); float line = 0.0;
    for (int i = 0; i < 2; i++) {
        vec2 o = i == 0 ? vec2(0.0) : s * 0.5, c = mod(q + o, s) - s * 0.5;
        for (int k = 0; k < 7; k++) { vec2 n = k == 6 ? vec2(0.0) : vec2(cos(TAU * float(k) / 6.0), sin(TAU * float(k) / 6.0)); line += smoothstep(0.035, 0.0, abs(length(c - n) - 1.0)); }
    }
    return palette(FX_SACRED, length(p) * 0.05 - f.y * 0.06) * min(line, 1.0) * (0.45 + 0.25 * sin(f.y + length(p) * 0.6)) * f.x;
}

vec3 hue(vec3 c, float a) { const vec3 k = vec3(0.57735); return c * cos(a) + cross(k, c) * sin(a) + k * dot(k, c) * (1.0 - cos(a)); }

void main() {
    vec2 uv = texCoord, mid = uv - 0.5; float wide = ScreenSize.x / ScreenSize.y;

    vec4 k = Trip[FX_KALEIDO];
    if (k.x > 0.001) {
        vec2 q = vec2(mid.x * wide, mid.y); float r = length(q), wedge = TAU / 8.0, a = atan(q.y, q.x) + k.y * 0.1;
        a = abs(mod(a, wedge) - wedge * 0.5) - k.y * 0.1;
        vec2 folded = vec2(cos(a) * r / wide, sin(a) * r) + 0.5;
        // The middle stays honest, so that you can still see where you are going.
        uv = mix(uv, clamp(folded, 0.002, 0.998), clamp(k.x * 1.6, 0.0, 1.0) * smoothstep(0.24, 0.62, r));
    }

    float depth = depthAt(uv); bool sky = depth <= 0.0;
    vec3 rel = seen(uv, max(depth, 1e-7)), world = rel + vec3(CameraBlockPos) - CameraOffset;
    vec3 n = normalize(cross(dFdx(rel), dFdy(rel))), side = abs(n);
    vec2 flat_ = side.y > side.x && side.y > side.z ? world.xz : side.x > side.z ? world.zy : world.xy;

    vec4 t = Trip[FX_BREATHETEX];
    if (t.x > 0.001 && !sky) {
        vec3 pull = 0.055 * t.x * sin(world.yzx * 2.1 * t.w + t.y * 1.1) * cos(world.zxy * 1.3 - t.y * 0.7);
        vec2 to = project(rel + pull - n * dot(n, pull));
        if (abs(depthAt(to) - depth) < depth * 0.08) uv = to;
    }

    vec3 c; vec4 ab = Trip[FX_ABERRATION];
    if (ab.x > 0.001) { vec2 off = (uv - 0.5) * dot(mid, mid) * 0.05 * ab.x; c = vec3(texture(InSampler, uv + off).r, texture(InSampler, uv).g, texture(InSampler, uv - off).b); }
    else c = texture(InSampler, uv).rgb;

    if (!sky) {
        float near = 1.0 - smoothstep(35.0, 110.0, length(rel)); vec3 glow = vec3(0.0);
        if (Trip[FX_FRACTAL].x > 0.001) glow += fractal(flat_) * 0.5;
        if (Trip[FX_MANDALA].x > 0.001) glow += mandala(flat_);
        if (Trip[FX_SACRED].x > 0.001) glow += sacred(flat_);
        glow *= near * (0.35 + 0.65 * dot(c, vec3(0.299, 0.587, 0.114)) * 1.6);
        c = 1.0 - (1.0 - min(c, 1.0)) * (1.0 - min(glow, vec3(0.92)));
    }

    vec4 h = Trip[FX_HUECYCLE];
    if (h.x > 0.001) c = clamp(mix(c, hue(c, h.y * 0.7 + (sky ? 0.0 : length(world.xz) * 0.03) + texCoord.y * 0.8), min(h.x * 1.3, 1.0)), 0.0, 1.0);
    vec4 v = Trip[FX_VIBRANCE];
    if (v.x > 0.001) { float g = dot(c, vec3(0.299, 0.587, 0.114)), most = max(c.r, max(c.g, c.b)), least = min(c.r, min(c.g, c.b)); c = clamp(mix(vec3(g), c, 1.0 + v.x * (1.3 - (most - least))), 0.0, 1.0); }

    fragColor = vec4(c, 1.0);
}
