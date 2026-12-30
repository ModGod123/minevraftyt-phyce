#version 330
#define DISPLAY_SPACE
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

#define tColor InSampler
vec2 mirror(vec2 u) { return abs(mod(u + 1., 2.) - 1.); }
void main() {
  vec2 uv = texCoord, split = vec2(0.), asp = vec2(ScreenSize.x / ScreenSize.y, 1.); vec3 uMove = TripMove.xyz; float uFrontK = min(1., TripWorld.y / 250.);

  if (Trip[9].x > .0005) { // Kaleidoscope
    vec4 A = Trip[9], B = TripMore[9], C = TripInkA[9], D = TripInkB[9];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = (uv - .5) * asp; float r = length(q), a = atan(q.y, q.x) + t * .12, n = 3. + floor(F * 3.);
    a = abs(mod(a, TAU / n) - PI / n) - t * .05; vec2 k = vec2(cos(a), sin(a)) * r / S / asp + .5;
    uv = mix(uv, mirror(k), smoothstep(0., 1., I));
  }
  if (Trip[20].x > .0005) { // Infinite corridor
    vec4 A = Trip[20], B = TripMore[20], C = TripInkA[20], D = TripInkB[20];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = (uv - .5) * vec2(1., 1.) ; float m = max(abs(q.x), abs(q.y)) + 1e-3, z = .25 * F / m + t * .25;
    vec2 w = abs(q.x) > abs(q.y) ? vec2(z, q.y / m * .5 * S + .5) : vec2(q.x / m * .5 * S + .5, z);
    float k = smoothstep(0., 1., I * smoothstep(.02, .16, m)); uv = mix(uv, mirror(w), k);
  }
  if (Trip[23].x > .0005) { // RGB split
    vec4 A = Trip[23], B = TripMore[23], C = TripInkA[23], D = TripInkB[23];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    split += dir * I * .022 * S * (.7 + .3 * sin(t * 1.3 + uv.y * 8. * F));
  }
  if (Trip[24].x > .0005) { // Chromatic aberration
    vec4 A = Trip[24], B = TripMore[24], C = TripInkA[24], D = TripInkB[24];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = uv - .5; split += q * dot(q, q) * I * .22 * S * (.8 + .2 * sin(t + dot(q, q) * 20. * F));
  }
  if (Trip[40].x > .0005) { // Motion warp
    vec4 A = Trip[40], B = TripMore[40], C = TripInkA[40], D = TripInkB[40];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = uv - .5; float r2 = dot(q, q); q *= 1. - I * S * r2 * 2.4 * uMove.z; q += uMove.xy * I * S * r2 * 1.6 * (1. + .3 * sin(atan(q.y, q.x) * 6. * F + t)); uv = q + .5;
  }
  if (Trip[41].x > .0005) { // Radial distortion
    vec4 A = Trip[41], B = TripMore[41], C = TripInkA[41], D = TripInkB[41];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = (uv - .5) * asp; float r = length(q); q *= 1. + I * S * .55 * sin(t * .9 + r * 5. * F) * r; uv = q / asp + .5;
  }
  if (Trip[49].x > .0005) { // Liquid lens
    vec4 A = Trip[49], B = TripMore[49], C = TripInkA[49], D = TripInkB[49];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = uv * asp * 3. * F; uv += I * .035 * S * vec2(sin(q.y * 2.1 + t * 1.2) + .5 * sin(q.y * 4.7 - q.x * 2. + t), cos(q.x * 1.9 - t) + .5 * cos(q.x * 4.3 + q.y * 2. - t * 1.3));
  }
  if (Trip[56].x > .0005) { // Infinite repetition
    vec4 A = Trip[56], B = TripMore[56], C = TripInkA[56], D = TripInkB[56];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float n = 1. + (1. + floor(F * 1.5)) * smoothstep(0., 1., I); uv = mirror((uv - .5) * n / S + .5 + dir * t * .04 * min(I, 1.));
  }
  if (Trip[57].x > .0005) { // World inside world
    vec4 A = Trip[57], B = TripMore[57], C = TripInkA[57], D = TripInkB[57];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = uv - .5; float a = I * .0; float m = max(abs(q.x), abs(q.y)) * 2. + 1e-4, k = log(2.6 * S + .4), s = -log(m) / k + t * .16;
    vec2 e = q / m * exp(-fract(s) * k * min(I, 1.)); q = mix(q, e, smoothstep(0., .8, I)); uv = q * rot(.12 * F * floor(s) * 0.) + .5;
  }
  if (Trip[58].x > .0005) { // Swirl
    vec4 A = Trip[58], B = TripMore[58], C = TripInkA[58], D = TripInkB[58];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = (uv - .5) * asp; float r = length(q); q = rot(I * 2.2 * sin(t * .5) * exp(-r * 3.2 * F / S)) * q; uv = q / asp + .5;
  }
  if (Trip[60].x > .0005) { // Pixel art
    vec4 A = Trip[60], B = TripMore[60], C = TripInkA[60], D = TripInkB[60];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 n = asp * mix(420., 60., min(I, 1.)) / S; uv = (floor(uv * n) + .5) / n;
  }
  uv = mirror(uv); float zb = texture(DepthSampler, uv).r, depth = zb <= 0. ? 300. : min(length(back(uv, zb)), 300.);
  vec3 col = texture(tColor, uv).rgb;
  if (dot(split, split) > 1e-9) { col.r = texture(tColor, mirror(uv + split)).r; col.b = texture(tColor, mirror(uv - split)).b; }

  if (Trip[21].x > .0005) { // Vivid color
    vec4 A = Trip[21], B = TripMore[21], C = TripInkA[21], D = TripInkB[21];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float l = lum(col); vec3 v = l + (col - l) * (1. + I * 2.6 * S); float mx = max(max(v.r, v.g), v.b); v = v / max(1., mx);
    col = mix(max(v, 0.), pow(max(v, 0.), vec3(1. / (1. + .14 * I))), .6 + .4 * sin(t));
  }
  if (Trip[22].x > .0005) { // Color cycling
    vec4 A = Trip[22], B = TripMore[22], C = TripInkA[22], D = TripInkB[22];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    col = mix(col, hueRot(col, t * .5 + depth * .012 * F + length(uv - .5) * 2. * (S - .5)), min(I * 1.4, 1.));
  }
  if (Trip[26].x > .0005) { // Palette remap
    vec4 A = Trip[26], B = TripMore[26], C = TripInkA[26], D = TripInkB[26];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float l = lum(col); vec3 g = pal(C, D, l * .8 * F * S + t * .06); col = mix(col, g * (.25 + l * 1.1), I);
  }
  if (Trip[27].x > .0005) { // Inversion
    vec4 A = Trip[27], B = TripMore[27], C = TripInkA[27], D = TripInkB[27];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float k = smoothstep(.0, .35, I * 1.35 - .35 + .35 * sin(length((uv - .5) * asp) * 9. * F / S - t)); col = mix(col, 1. - col, k * min(I * 2., 1.));
  }
  if (Trip[28].x > .0005) { // Saturation tide
    vec4 A = Trip[28], B = TripMore[28], C = TripInkA[28], D = TripInkB[28];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float w = sin(t * .8 + depth * .03 * F / S); float l = lum(col); col = clamp(mix(vec3(l), col, 1. + I * w * (w > 0. ? 1.8 : 1.)), 0., 1.);
  }
  if (Trip[31].x > .0005) { // Poster bands
    vec4 A = Trip[31], B = TripMore[31], C = TripInkA[31], D = TripInkB[31];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float n = max(2., mix(16., 3., min(I, 1.)) / S); vec3 q = floor(col * n + .5 + .3 * sin(t + uv.y * 20. * F)) / n; col = mix(col, q, min(I * 2., 1.));
  }
  if (Trip[32].x > .0005) { // Dream haze
    vec4 A = Trip[32], B = TripMore[32], C = TripInkA[32], D = TripInkB[32];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 g = vec3(0.); for (int i = 0; i < 18; i++) { float a = float(i) * 2.399963, r = sqrt(float(i) + .5) * .016 * S; vec3 q = texture(tColor, mirror(uv + vec2(cos(a), sin(a)) * r / asp)).rgb; g += q * q; }
    g /= 18.; vec3 tn = mix(vec3(1.), pal(C, D, length(uv - .5) * F + t * .06) * 1.5, .6); col = lay(col, clamp(g * tn * 2.2, 0., 1.), min(I, 1.) * .8, D.w);
  }
  if (Trip[33].x > .0005) { // Solarize
    vec4 A = Trip[33], B = TripMore[33], C = TripInkA[33], D = TripInkB[33];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 q = .5 - .5 * cos(col * PI * (1. + F * 1.5) * S + vec3(0., .7, 1.4) * sin(t * .5) + .0); col = mix(col, q, I * .85);
  }
  if (Trip[61].x > .0005) { // VHS tape
    vec4 A = Trip[61], B = TripMore[61], C = TripInkA[61], D = TripInkB[61];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float ln2 = floor(uv.y * 240. / S), tr = smoothstep(.985, 1., sin(uv.y * 3. * F - t * .9)), jt = (hash21(vec2(ln2, floor(t * 8.))) - .5) * (.0025 + .03 * tr) * I; vec3 a = texture(tColor, mirror(uv + vec2(jt, 0.))).rgb; float y = lum(a); vec3 ch = texture(tColor, mirror(uv + vec2(jt + .006 * I, 0.))).rgb; vec3 v = y + (ch - lum(ch)) * 1.25; v = mix(v, vec3(y), tr * .6) + (hash21(uv * 700. + fract(t)) - .5) * .12 + tr * .1; v *= .92 + .08 * sin(uv.y * 900.); col = mix(col, clamp(v * vec3(1.04, 1., .95) + .02, 0., 1.), min(I, 1.));
  }
  if (Trip[62].x > .0005) { // Night vision
    vec4 A = Trip[62], B = TripMore[62], C = TripInkA[62], D = TripInkB[62];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float l = pow(lum(col), .5) * 1.25 * S; l += (hash21(uv * 900. + fract(t * .7)) - .5) * .13; l *= .94 + .06 * sin(uv.y * 700. * F); vec2 q = (uv - .5) * asp; l *= smoothstep(.95, .45, length(q)); col = mix(col, clamp(vec3(.18, 1., .32) * l, 0., 1.), min(I * 1.5, 1.));
  }
  if (Trip[63].x > .0005) { // Thermal
    vec4 A = Trip[63], B = TripMore[63], C = TripInkA[63], D = TripInkB[63];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float l = clamp(pow(lum(col), .8) * 1.15 * S - depth * .0006, 0., 1.); vec3 h = l < .25 ? mix(vec3(.02, 0., .12), vec3(.25, 0., .55), l * 4.) : l < .5 ? mix(vec3(.25, 0., .55), vec3(.85, .12, .3), l * 4. - 1.) : l < .75 ? mix(vec3(.85, .12, .3), vec3(1., .7, .1), l * 4. - 2.) : mix(vec3(1., .7, .1), vec3(1., 1., .92), l * 4. - 3.); col = mix(col, h, min(I * 1.5, 1.));
  }
  if (Trip[64].x > .0005) { // Comic ink
    vec4 A = Trip[64], B = TripMore[64], C = TripInkA[64], D = TripInkB[64];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 e = 1.4 * S / (900. * asp); float gx = lum(texture(tColor, uv + vec2(e.x, 0.)).rgb) - lum(texture(tColor, uv - vec2(e.x, 0.)).rgb), gy = lum(texture(tColor, uv + vec2(0., e.y)).rgb) - lum(texture(tColor, uv - vec2(0., e.y)).rgb); float ink = smoothstep(.07, .2, length(vec2(gx, gy))), l = lum(col); vec3 f = floor(col * 5. + .5) / 5.; f = mix(vec3(lum(f)), f, 1.5); vec2 dq = fract(rot(.6) * uv * asp * 130. * F) - .5; f *= mix(1., .72, smoothstep(.62, .3, l) * step(length(dq), .5 * sqrt(1. - l) * .8)); col = mix(col, clamp(f, 0., 1.) * (1. - ink), min(I * 1.4, 1.));
  }
  if (Trip[65].x > .0005) { // Film noir
    vec4 A = Trip[65], B = TripMore[65], C = TripInkA[65], D = TripInkB[65];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float l = lum(col); l = smoothstep(.04, .82, l); l += (hash21(uv * 800. + fract(t)) - .5) * .11 * S; l *= 1. - .55 * smoothstep(.3, .9, length((uv - .5) * asp)); col = mix(col, vec3(l), min(I * 1.5, 1.));
  }
  fragColor = vec4(clamp(col, 0., 1.), 1.);
}
