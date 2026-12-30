#version 330
#extension GL_ARB_separate_shader_objects : require
// Made by tools/effects.mjs from the original's effect list. Change it there, not here.
#include <minecraft:globals.glsl>
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

#ifndef PI
#define PI 3.141592653589793
#endif
#define TAU 6.283185307179586
float hash21(vec2 p){ vec3 q = fract(vec3(p.xyx) * .1031); q += dot(q, q.yzx + 33.33); return fract((q.x + q.y) * q.z); }
float hash31(vec3 p){ p = fract(p * .1031); p += dot(p, p.zyx + 31.32); return fract((p.x + p.y) * p.z); }
vec2 hash22(vec2 p){ vec3 q = fract(vec3(p.xyx) * vec3(.1031,.1030,.0973)); q += dot(q, q.yzx + 33.33); return fract((q.xx + q.yz) * q.zy); }
float vnoise2(vec2 p){ vec2 i = floor(p), f = fract(p); f = f*f*(3.-2.*f); return mix(mix(hash21(i), hash21(i+vec2(1,0)), f.x), mix(hash21(i+vec2(0,1)), hash21(i+vec2(1,1)), f.x), f.y); }
float vnoise(vec3 p){ vec3 i = floor(p), f = fract(p); f = f*f*(3.-2.*f);
  return mix(mix(mix(hash31(i), hash31(i+vec3(1,0,0)), f.x), mix(hash31(i+vec3(0,1,0)), hash31(i+vec3(1,1,0)), f.x), f.y),
             mix(mix(hash31(i+vec3(0,0,1)), hash31(i+vec3(1,0,1)), f.x), mix(hash31(i+vec3(0,1,1)), hash31(i+vec3(1,1,1)), f.x), f.y), f.z); }
float fbm2(vec2 p){ float a = .5, s = 0.; for (int i = 0; i < 5; i++) { s += a * vnoise2(p); p = mat2(1.6,1.2,-1.2,1.6) * p; a *= .5; } return s; }
mat2 rot(float a){ float c = cos(a), s = sin(a); return mat2(c, -s, s, c); }
float lum(vec3 c){ return dot(c, vec3(.2126, .7152, .0722)); }

vec3 pal(vec4 C, vec4 D, float x){
  if (C.w < .5) { float k = .5 - .5 * cos(TAU * x); return mix(C.rgb, D.rgb, k); }
  x = fract(x) * 5.; int i = int(x), row = int(C.w + .5) * 5; vec3 c = mix(TripPalette[row + i].rgb, TripPalette[row + (i + 1) % 5].rgb, smoothstep(0., 1., fract(x)));
#ifdef DISPLAY_SPACE
  return c;
#else
  return c * c;
#endif
}
vec3 hueRot(vec3 c, float a){ const vec3 k = vec3(.57735); float ca = cos(a); return max(c * ca + cross(k, c) * sin(a) + k * dot(k, c) * (1. - ca), 0.); }
vec3 lay(vec3 b, vec3 k, float a, float mode){
  vec3 r;
  if (mode < .5) r = k;
  else if (mode < 1.5) r = b + k;
  else if (mode < 2.5) r = b + k - min(b, 1.) * min(k, 1.);
  else if (mode < 3.5) r = b * k * 1.6;
  else if (mode < 4.5) r = mix(2. * b * k, 1. - 2. * (1. - min(b, 1.)) * (1. - min(k, 1.)), step(.5, b));
  else if (mode < 5.5) r = abs(b - k);
  else if (mode < 6.5) r = mix(b * (.4 + k), sqrt(max(b, 0.)) * k + b * (1. - k), k);
  else { float l = lum(b), kl = max(lum(k), .02); r = k * l / kl; }
  return mix(b, max(r, 0.), a);
}

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
vec3 back(vec2 u, float d) {
#ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
  float z = d;
#else
  float z = d * 2. - 1.;
#endif
  vec4 q = TripBack * vec4(u * 2. - 1., z, 1.); return q.xyz / q.w; }

#define ITER 5
// Painted on the world: works in linear light, as the original does.
vec3 tex(vec2 u) { vec3 c = texture(InSampler, clamp(u, .0005, .9995)).rgb; return c * c; }
vec3 rel(vec2 u) { return back(u, max(texture(DepthSampler, u).r, 1e-7)); }
float ln(float d, float w, float aa) { aa = max(aa, 1e-4); return (1. - smoothstep(w, w + aa * 1.6, abs(d))) * clamp(w * 2.5 / aa, 0., 1.); }
void main() {
  vec2 suv = texCoord, uPx = 1. / ScreenSize; float zb = texture(DepthSampler, suv).r; bool sky = zb <= 0.;
  vec3 cam = vec3(CameraBlockPos) - CameraOffset, uFocus = vec3(TripFocus.x, TripFocus.y, TripFocus.z);
  vec3 at = rel(suv), rd = normalize(at); if (sky) at = rd * 420.; float dist = sky ? 900. : length(at);
  // Normal from depth: the closer neighbor on each axis, so edges stay clean.
  vec3 l = rel(suv - vec2(uPx.x, 0.)), r = rel(suv + vec2(uPx.x, 0.)), b = rel(suv - vec2(0., uPx.y)), u = rel(suv + vec2(0., uPx.y));
  vec3 dx = length(l - at) < length(r - at) ? at - l : r - at, dy = length(b - at) < length(u - at) ? at - b : u - at;
  vec3 n = normalize(cross(dx, dy) + 1e-9), an = abs(n), wp = at + cam;
  vec2 sp = an.y > .6 ? wp.xz : (an.x > an.z ? wp.zy : wp.xy);
  if (sky) { sp = rd.xz / (abs(rd.y) + .22) * 26. + 300.; n = -rd; }
  float uFront = TripWorld.y, night = TripWorld.z, px = dist * TripMove.w * uPx.y / max(.12, sky ? 1. : abs(dot(n, rd)));
  float near = mix(.3, 1., smoothstep(2., 11., dist)), mask = smoothstep(uFront, uFront - 60., sky ? 420. : dist);
  #define wposAt(u) (rel(u) + cam)

  if (Trip[43].x > .0005) { // Breathing textures
    vec4 A = Trip[43], B = TripMore[43], C = TripInkA[43], D = TripInkB[43];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float k = .55 * F / S; vec2 g = vec2(vnoise2(sp * k + t * .3), vnoise2(sp * k + 31. - t * .26)) - .5;
    suv += g * I * .05 * S * sin(t * .9 + vnoise2(sp * .1) * 6.) * min(1., 14. / dist) * near;
  }
  if (Trip[44].x > .0005) { // Flowing surfaces
    vec4 A = Trip[44], B = TripMore[44], C = TripInkA[44], D = TripInkB[44];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float a = vnoise2(sp * .12 * F / S + seed) * TAU; vec2 fl = mix(vec2(cos(a), sin(a)), dir, .45); float ph = fract(t * .22 + vnoise2(sp * .4) * .5);
    suv += fl * (ph - .5) * I * .07 * S * smoothstep(0., .18, ph) * smoothstep(1., .82, ph) * min(1., 16. / dist) * near;
  }
  vec3 col = tex(suv); float lum0 = lum(col);
  // By day patterns are painted on and lit by the sun; at night they carry their own light.
  float inkLight = mix(lum0 * 1.7 + .05, .5, mix(.3, .88, night));
  #define detail(size) smoothstep((size) * .95, (size) * .25, px)
  #define INK(c, a) col = lay(col, (c) * inkLight, clamp((a) * I, 0., 1.), D.w)

  if (Trip[0].x > .0005) { // Fractal bloom
    vec4 A = Trip[0], B = TripMore[0], C = TripInkA[0], D = TripInkB[0];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 p = sp * .16 / S, p0 = p; float a = 0.; vec3 k = vec3(0.);
    for (int i = 0; i < ITER; i++) {
      p = abs(fract(p * (1.25 + .35 * F)) - .5) * 1.3 * rot(.35 + .1 * sin(t * .2));
      float d = length(p) * exp(-length(fract(p0 * .25) - .5));
      d = abs(sin(d * 7. - t) / 7.); float g = pow(.012 / (d + .004 + px * .02), 1.15);
      k += pal(C, D, length(p0) * .15 + float(i) * .19 + t * .08) * g; a += g;
    }
    INK(k / max(a, .001), a * .55 * detail(.8 * S));
  }
  if (Trip[1].x > .0005) { // Mandalas
    vec4 A = Trip[1], B = TripMore[1], C = TripInkA[1], D = TripInkB[1];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float cell = 9. * S; vec2 q = sp / cell, id = floor(q); q = fract(q) - .5;
    float r = length(q) * 2., an = atan(q.y, q.x) + t * .12 * (mod(id.x + id.y, 2.) * 2. - 1.);
    float n = 6. + floor(F * 3.) * 2.; float pet = abs(fract(an / TAU * n) - .5) * 2.;
    float l = ln(fract(r * 5. * F - t * .25 + pet * .55) - .5, .09, px * 10. * F / cell)
            + ln(r - .55 - .22 * pet, .02, px * 2. / cell) + ln(r - .3 - .16 * (1. - pet), .02, px * 2. / cell);
    INK(pal(C, D, r * .8 + pet * .25 - t * .06), clamp(l, 0., 1.) * smoothstep(1.02, .92, r) * detail(1.2 * S));
  }
  if (Trip[2].x > .0005) { // Sacred geometry
    vec4 A = Trip[2], B = TripMore[2], C = TripInkA[2], D = TripInkB[2];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp / (2.2 * S); q *= rot(t * .03); float d = 9., R = 1.;
    vec2 g = vec2(1., 1.7320508); vec2 a = mod(q, g) - g * .5, b = mod(q + g * .5, g) - g * .5;
    for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
      vec2 o2 = vec2(i, j) * g; d = min(d, min(abs(length(a - o2) - R), abs(length(b - o2) - R)));
    }
    float w = .5 + .5 * sin(length(q) * .7 * F - t * 1.4);
    INK(pal(C, D, w * .6 + length(q) * .04 + t * .05), (ln(d, .025 + .03 * w, px / (2.2 * S)) * (.35 + .65 * w)) * detail(.7 * S));
  }
  if (Trip[3].x > .0005) { // Spirals
    vec4 A = Trip[3], B = TripMore[3], C = TripInkA[3], D = TripInkB[3];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float cell = 14. * S; vec2 q = fract(sp / cell) - .5; float r = length(q) + 1e-4, an = atan(q.y, q.x) / TAU;
    float s = fract(an * floor(1. + 2. * F) + log(r) * 1.6 * F - t * .25);
    float b = smoothstep(0., .08, s) * smoothstep(.55, .47, s);
    INK(pal(C, D, s + log(r) * .3 + t * .05), b * smoothstep(.5, .43, r) * smoothstep(px / cell * 2., px / cell * 12., r) * .85);
  }
  if (Trip[4].x > .0005) { // Tessellation
    vec4 A = Trip[4], B = TripMore[4], C = TripInkA[4], D = TripInkB[4];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp / (1.7 * S), g = vec2(1., 1.7320508); vec2 a = mod(q, g) - g * .5, b = mod(q - g * .5, g) - g * .5;
    vec2 h = dot(a, a) < dot(b, b) ? a : b, id = q - h; vec2 ah = abs(h);
    float e = .5 - max(ah.x, dot(ah, vec2(.5, .8660254))); float rn = hash21(id + seed);
    float wv = .5 + .5 * sin(t * 1.2 + rn * 6.3 * F + length(id) * .35 * F);
    float ring = ln(e - .22 * wv, .035, px / (1.7 * S)) + smoothstep(.03, .0, e);
    INK(pal(C, D, rn * .35 + wv * .5 + t * .04), (ring + .55 * wv * step(.22 * wv, e)) * detail(.6 * S));
  }
  if (Trip[5].x > .0005) { // Infinite squares
    vec4 A = Trip[5], B = TripMore[5], C = TripInkA[5], D = TripInkB[5];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float cell = 8. * S; vec2 q = fract(sp / cell) - .5; float tw = .25 * sin(t * .3);
    float m = max(abs(q.x), abs(q.y)) * 2.; q *= rot(tw * log(m + .01)); m = max(abs(q.x), abs(q.y)) * 2. + 1e-4;
    float z = -log(m) * 2.2 * F + t * .5, f = fract(z);
    float aa = clamp(px / cell * 5. * F / m, 0., .5);
    float b = smoothstep(.0, aa + .05, f) * smoothstep(.45 + aa, .4, f);
    INK(pal(C, D, floor(z) * .13 + f * .2), b * (1. - aa * 1.6) * .9);
  }
  if (Trip[6].x > .0005) { // Impossible cubes
    vec4 A = Trip[6], B = TripMore[6], C = TripInkA[6], D = TripInkB[6];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp / (2.4 * S), g = vec2(1., 1.7320508); vec2 a = mod(q, g) - g * .5, b = mod(q - g * .5, g) - g * .5;
    vec2 h = dot(a, a) < dot(b, b) ? a : b, id = q - h;
    float flip = floor(t * .35 + hash21(id + seed) * 2.) ; float an = atan(h.y, h.x) / TAU + 1. / 12. + mod(flip, 2.) * .5;
    float face = mod(floor(an * 3. + 3.), 3.); vec2 u2 = h * rot(TAU * (face + .5) / 3.);
    float inner = ln(fract(length(h) * 4. * F - t * .3) - .5, .1, px * 4. * F / (2.4 * S)) * .4;
    float edge = smoothstep(.04, .0, abs(fract(an * 3.) - .5) - .47 + .02);
    INK(pal(C, D, face * .21 + flip * .07 + hash21(id) * .1) * (.35 + face * .4), (.75 + inner) * detail(.8 * S));
  }
  if (Trip[7].x > .0005) { // Woven lines
    vec4 A = Trip[7], B = TripMore[7], C = TripInkA[7], D = TripInkB[7];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp / (2.8 * S) + dir * t * .15, id = floor(q); vec2 f = fract(q) - .5;
    if (hash21(id + seed) > .5) f.x = -f.x;
    float s = f.x > -f.y ? 1. : -1.; vec2 c = f - .5 * s; float d = length(c) - .5;
    float bands = .5 + .5 * cos(d * 22. * F - t * 2.); float an = atan(c.y, c.x);
    INK(pal(C, D, d * 1.4 + an * .16 * s + t * .07), smoothstep(.24, .2, abs(d)) * bands * detail(.7 * S));
  }
  if (Trip[8].x > .0005) { // Hyper lattice
    vec4 A = Trip[8], B = TripMore[8], C = TripInkA[8], D = TripInkB[8];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 q = wp / (6. * S) + vec3(0., t * .12, 0.); q.xz *= rot(t * .05); q.xy *= rot(.4 * sin(t * .07));
    vec3 g = abs(fract(q * F) - .5); float d = min(min(max(g.x, g.y), max(g.y, g.z)), max(g.x, g.z));
    float w = px * F / (6. * S);
    INK(pal(C, D, dot(floor(q * F), vec3(.13, .21, .17)) + t * .05), smoothstep(.07 + w, .02, d) + smoothstep(.47, .5, .5 - d) * .3);
  }
  if (Trip[25].x > .0005) { // Rainbow gradient
    vec4 A = Trip[25], B = TripMore[25], C = TripInkA[25], D = TripInkB[25];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float b = dot(wp.xz, dir) * .02 * F / S + wp.y * .03 * F / S - t * .25;
    INK(pal(C, D, b), .8);
  }
  if (Trip[29].x > .0005) { // Random color zones
    vec4 A = Trip[29], B = TripMore[29], C = TripInkA[29], D = TripInkB[29];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 q = wp / (11. * S); float bd = 9., hh = 0.; vec3 b = floor(q);
    for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
      vec3 c = b + vec3(x, y, z); float h1 = hash31(c + seed), d = length(q - c - .5 - .4 * sin(t * .4 + 6.3 * vec3(h1, fract(h1 * 7.3), fract(h1 * 13.7)))); if (d < bd) { bd = d; hh = h1; } }
    INK(pal(C, D, hh * F + t * .05), .7);
  }
  if (Trip[30].x > .0005) { // Neon outlines
    vec4 A = Trip[30], B = TripMore[30], C = TripInkA[30], D = TripInkB[30];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 e = uPx * (1. + S); vec3 a = wposAt(suv + vec2(e.x, 0.)), b = wposAt(suv - vec2(e.x, 0.)), c = wposAt(suv + vec2(0., e.y)), d = wposAt(suv - vec2(0., e.y));
    float th = dist * .012 + .03; float ed = abs(dot(a + b - 2. * wp, n)) + abs(dot(c + d - 2. * wp, n)); float g = smoothstep(th, th * 4., ed);
    float l1 = lum(tex(suv + vec2(e.x, 0.))) - lum(tex(suv - vec2(e.x, 0.))), l2 = lum(tex(suv + vec2(0., e.y))) - lum(tex(suv - vec2(0., e.y)));
    g = max(g, smoothstep(.18, .9, length(vec2(l1, l2)) / (lum0 + .12)) * .8) * (sky ? 0. : 1.);
    col *= 1. - .75 * min(I, 1.); col += pal(C, D, wp.y * .02 * F + dist * .01 * F - t * .2) * g * I * 2.6;
  }
  if (Trip[45].x > .0005) { // Living cells
    vec4 A = Trip[45], B = TripMore[45], C = TripInkA[45], D = TripInkB[45];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp / (1.6 * S), ip = floor(q), fp = fract(q); float d1 = 9., d2 = 9., id = 0.;
    for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) { vec2 g = vec2(i, j); float h1 = hash21(ip + g + seed); vec2 r = g + .5 + .42 * sin(t * .7 + TAU * vec2(h1, fract(h1 * 9.7))) - fp; float d = length(r);
      if (d < d1) { d2 = d1; d1 = d; id = h1; } else d2 = min(d2, d); }
    float mem = smoothstep(.14, .0, d2 - d1), nuc = smoothstep(.2, .1, d1) * .8, ring = .35 * (.5 + .5 * sin(d1 * 26. * F - t * 2.));
    INK(pal(C, D, id * .4 + d1 * .5 + t * .04), (mem + nuc + ring * (1. - mem)) * detail(.6 * S));
  }
  if (Trip[46].x > .0005) { // Growing veins
    vec4 A = Trip[46], B = TripMore[46], C = TripInkA[46], D = TripInkB[46];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = sp * .22 / S; q += .9 * vec2(vnoise2(q * 1.3 + 5.), vnoise2(q * 1.3 + 19.)); float v = 0., am = 1.;
    for (int i = 0; i < 4; i++) { float n1 = abs(vnoise2(q + seed) * 2. - 1.); v = max(v, smoothstep(.13, .0, n1) * am); q = q * (1.7 + .3 * F) * rot(.7) + 3.; am *= .72; }
    float pu = .45 + .55 * pow(.5 + .5 * sin(length(sp) * .35 * F - t * 2.2), 2.);
    INK(pal(C, D, v * .4 + pu * .3 + t * .03), v * pu * detail(.5 * S));
  }
  if (Trip[47].x > .0005) { // Pulse waves
    vec4 A = Trip[47], B = TripMore[47], C = TripInkA[47], D = TripInkB[47];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float r = length(wp - uFocus) + vnoise2(wp.xz * .2) * 3., w = fract(r * .022 * F / S - t * .28); float b = smoothstep(.72, .98, w) * smoothstep(1., .985, w);
    if (!sky) INK(pal(C, D, r * .008 + t * .06), b * 1.1);
  }
  if (Trip[48].x > .0005) { // Bioluminescence
    vec4 A = Trip[48], B = TripMore[48], C = TripInkA[48], D = TripInkB[48];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float m = 0., ho = 0.; vec2 q = sp / (.9 * S); for (int k = 0; k < 2; k++) { vec2 ip = floor(q), fp = fract(q) - .5; float h1 = hash21(ip + seed + float(k) * 7.); vec2 of = .3 * vec2(sin(h1 * 40.), cos(h1 * 71.));
      float tw = .5 + .5 * sin(t * 1.8 + h1 * 50.); float g = .012 / (dot(fp - of, fp - of) + .008) * tw * step(.45, h1) * smoothstep(.5, .25, length(fp)); m += g; ho += h1 * g; q = q * (1.6 + F * .4) + 11.; }
    float moss = smoothstep(.45, .8, vnoise2(sp * .35 * F / S + seed) * .6 + vnoise2(sp * 1.1 / S) * .4) * .5;
    if (!sky) { vec3 k = pal(C, D, ho / max(m, .01) * .6 + moss + t * .02); col = mix(col, col * .55, min(I, 1.) * .6); col += k * (m + moss) * I * mix(.35, 1.2, night) * detail(.4 * S); }
  }
  if (Trip[59].x > .0005) { // Depth contours
    vec4 A = Trip[59], B = TripMore[59], C = TripInkA[59], D = TripInkB[59];
    float I = A.x * mask, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float z = log(dist + 1.) * 5. * F / S - t * .5, l = ln(fract(z) - .5, .1, px * .5 * F); if (!sky) INK(pal(C, D, z * .12), l * .85 + .12);
  }
  if (Trip[52].x > .0005 && !sky) { // Impossible shadows. Minecraft has no moving shadows to bend, so these are cast here, by a light that wanders.
    vec4 A = Trip[52]; float I = A.x * mask, t = A.y, S = A.z, F = A.w; vec2 dir = TripMore[52].xy;
    vec2 w = dir * sin(t * .6) + .5 * vec2(sin(wp.z * .12 * F + t), cos(wp.x * .12 * F - t)); vec3 to = normalize(vec3(w.x * 1.5, .9, w.y * 1.5)); float dark = 0.;
    for (int i = 1; i <= 14; i++) {
      vec3 q = at + n * .06 + to * (float(i) * .28 * S); vec4 c = TripForward * vec4(q, 1.); vec2 u2 = c.xy / c.w * .5 + .5; if (c.w <= 0. || u2 != clamp(u2, 0., 1.)) break;
      float gap = length(q) - length(rel(u2)); if (gap > .08 && gap < 2.5) { dark = 1. - float(i) / 16.; break; }
    }
    col *= 1. - .72 * dark * min(I, 1.);
  }
  // Smoke in the room.
  if (TripWorld.x > .001) col = mix(col, vec3(.42, .40, .38) * (.35 + lum0), TripWorld.x * .55 * smoothstep(.4, 7., sky ? 9. : dist) * (.7 + .3 * vnoise(wp * .7 + vec3(0., GameTime * 60., 0.))));
  fragColor = vec4(sqrt(max(col, 0.)), 1.);
}
