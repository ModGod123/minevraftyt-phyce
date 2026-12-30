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
uniform sampler2D BeforeSampler;
uniform sampler2D SlowSampler;
uniform sampler2D E0Sampler;
uniform sampler2D E1Sampler;
uniform sampler2D E2Sampler;
uniform sampler2D E3Sampler;
#define prev BeforeSampler
#define slowTex SlowSampler
vec3 tex(sampler2D s, vec2 u) { return texture(s, clamp(u, .001, .999)).rgb; }
// The four echoes are a ring: TripTime.y says which one was filled last.
vec3 echo(int i, vec2 u) { int k = (int(TripTime.y) - 1 - i + 8) % 4; return k == 0 ? tex(E0Sampler, u) : k == 1 ? tex(E1Sampler, u) : k == 2 ? tex(E2Sampler, u) : tex(E3Sampler, u); }
void main() {
  vec2 uv = texCoord, asp = vec2(ScreenSize.x / ScreenSize.y, 1.); vec3 col = texture(InSampler, uv).rgb; float uFrontK = min(1., TripWorld.y / 250.), uDt = TripTime.x;

  if (Trip[34].x > .0005) { // Light trails
    vec4 A = Trip[34], B = TripMore[34], C = TripInkA[34], D = TripInkB[34];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    float k = pow(mix(.72, .982, min(I, 1.)), uDt * 60. / max(S, .2)); vec3 h = tex(prev, uv).rgb * k;
    vec3 tn = mix(h, lum(h) * pal(C, D, lum(h) * F + t * .1) * 1.5, .35); col = max(col, tn);
  }
  if (Trip[35].x > .0005) { // Ghosting
    vec4 A = Trip[35], B = TripMore[35], C = TripInkA[35], D = TripInkB[35];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 w = dir * .035 * S * (1. + .4 * sin(t * F)); col = mix(col, (echo(1, uv + w) + echo(2, uv - w)) * .5, .55 * min(I, 1.));
  }
  if (Trip[36].x > .0005) { // Afterimages
    vec4 A = Trip[36], B = TripMore[36], C = TripInkA[36], D = TripInkB[36];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 s = texture(slowTex, .5 + (uv - .5) / (1. + .05 * (S - 1.))).rgb; vec3 d = col - s; col = clamp(col + d * I * .9 * (1. + .25 * sin(t * F)), 0., 1.);
  }
  if (Trip[37].x > .0005) { // Motion echoes
    vec4 A = Trip[37], B = TripMore[37], C = TripInkA[37], D = TripInkB[37];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec3 s = vec3(0.); for (int i = 0; i < 4; i++) { float f = float(i); vec2 u2 = .5 + (uv - .5) * (1. - .018 * S * (f + 1.)); s = max(s, echo(i, u2) * pal(C, D, f * .23 * F + t * .1) * (1.3 - f * .22)); }
    col = lay(col, s, min(I, 1.) * .75, D.w);
  }
  if (Trip[38].x > .0005) { // Frame shards
    vec4 A = Trip[38], B = TripMore[38], C = TripInkA[38], D = TripInkB[38];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 g = floor(uv * vec2(8., 5.) * F / S); float h1 = hash21(g + floor(t * 1.2) + seed); if (h1 < I * .75) col = echo(int(h1 * 97.) % 4, uv);
  }
  if (Trip[39].x > .0005) { // Slow motion
    vec4 A = Trip[39], B = TripMore[39], C = TripInkA[39], D = TripInkB[39];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    col = mix(col, tex(prev, uv).rgb, pow(min(I, 1.) * .9, uDt * 60. / max(S, .2)));
  }
  if (Trip[42].x > .0005) { // Camera feedback
    vec4 A = Trip[42], B = TripMore[42], C = TripInkA[42], D = TripInkB[42];
    float I = A.x * uFrontK, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;
    vec2 q = (uv - .5) * asp; q *= rot(.018 * F * sin(t * .4) * 2.) * (1. - .022 * S); q -= dir * .004 * S; vec3 h = tex(prev, q / asp + .5).rgb;
    h = hueRot(h, .05 * F) * mix(vec3(1.), pal(C, D, t * .1 + length(q)) * 1.4, .18) * .985; float k = min(I, 1.) * .93 * smoothstep(.0, .25, length(q) + .12); col = mix(col, max(col * .55, h), k);
  }
  // The flash limiter: how much brighter or darker the picture may get in a second, no matter which effects do it.
  if (TripTime.w > .5 && TripTime.z > 2.5) {
    float was = 0., now = 0.; for (int i = 0; i < 25; i++) { vec2 u = (vec2(i % 5, i / 5) + .5) / 5.; was += lum(tex(prev, u)) / 25.; now += lum(tex(InSampler, u)) / 25.; }
    float most = 1.1 * uDt + .004, to = clamp(now, was - most, was + most); col *= clamp((to + .02) / (now + .02), .2, 1.8);
  }
  fragColor = vec4(clamp(col, 0., 1.), 1.);
}
