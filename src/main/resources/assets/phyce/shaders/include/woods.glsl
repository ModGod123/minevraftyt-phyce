#ifndef PHYCE_WOODS
#define PHYCE_WOODS
// The same sums as core/Woods.java.
#define WOODS_BASE 64.0
float woods_hill(vec2 p) { return 1.7 * sin(p.x * 0.031 + 1.7) * cos(p.y * 0.027) + 0.55 * sin(p.x * 0.083 + p.y * 0.061) + 0.18 * sin(p.x * 0.31) * sin(p.y * 0.27); }
float woods_path(float z) { return 15.0 * sin(z * 0.021) + 8.0 * sin(z * 0.047 + 1.3); }
float woods_hash(vec2 p) { vec3 q = fract(vec3(p.xyx) * 0.1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
float woods_noise(vec2 p) { vec2 i = floor(p), f = fract(p); f = f * f * (3.0 - 2.0 * f); return mix(mix(woods_hash(i), woods_hash(i + vec2(1, 0)), f.x), mix(woods_hash(i + vec2(0, 1)), woods_hash(i + vec2(1, 1)), f.x), f.y); }
#endif
