// Made by tools/effects.mjs from the original's effect list. Change it there, not here.
#include <phyce:effects.glsl>
#ifndef PHYCE_BEND
#define PHYCE_BEND
#ifndef TAU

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

#endif

// World bending: moves the picture of the world, never the world. pos is measured from the camera, org is where a loose thing stands.
vec3 phyce_bend(vec3 pos, vec3 from, float uLoose) {
  if (TripWorld.w < .5) return pos;
  vec3 cam = vec3(CameraBlockPos) - CameraOffset, lift = vec3(0., TripFocus.y, 0.), o = pos + cam - lift, org = from + cam - lift, uFocus = vec3(TripFocus.x, 0., TripFocus.z);
  vec3 p = o; vec2 fq = o.xz - uFocus.xz; float dist = length(fq), uSafe = TripFocus.w, uFront = TripWorld.y;
  float far = smoothstep(uSafe, uSafe * 4. + 14., dist), mask = smoothstep(uFront, uFront - 40., dist);
  if (Trip[10].x > .0005) { // Breathing buildings
    float I = Trip[10].x * mask, t = Trip[10].y, S = Trip[10].z, F = Trip[10].w, seed = TripMore[10].z; vec2 dir = TripMore[10].xy;
    vec2 c = o.xz - 100. * floor(o.xz / 100. + .5); float hh = smoothstep(0., 14., o.y);
    p.xz += sin(c * TAU / 100.) * I * 5.5 * S * sin(t * 1.1 + o.y * .045 * F) * (.2 + hh) * far;
  }
  if (Trip[11].x > .0005) { // Bulging walls
    float I = Trip[11].x * mask, t = Trip[11].y, S = Trip[11].z, F = Trip[11].w, seed = TripMore[11].z; vec2 dir = TripMore[11].xy;
    p.xz += I * 1.1 * S * far * smoothstep(.2, 5., o.y) * vec2(sin(o.z * .33 * F + o.y * .45 * F + t * 1.5), sin(o.x * .33 * F + o.y * .4 * F - t * 1.3));
  }
  if (Trip[12].x > .0005) { // Rippling roads
    float I = Trip[12].x * mask, t = Trip[12].y, S = Trip[12].z, F = Trip[12].w, seed = TripMore[12].z; vec2 dir = TripMore[12].xy;
    p.y += I * 1.2 * S * far * sin(dist * .28 * F - t * 2.6) * exp(-dist * .005);
  }
  if (Trip[13].x > .0005) { // Liquid ground
    float I = Trip[13].x * mask, t = Trip[13].y, S = Trip[13].z, F = Trip[13].w, seed = TripMore[13].z; vec2 dir = TripMore[13].xy;
    vec2 q = o.xz * F; float d1 = dot(q, dir), d2 = dot(q, vec2(-dir.y, dir.x));
    p.y += I * 1.5 * S * far * (sin(d1 * .13 - t * 1.4) + .6 * sin(d2 * .17 + t) + .5 * sin((d1 + d2) * .08 - t * .7));
    p.xz += dir * I * .8 * S * far * cos(d1 * .13 - t * 1.4);
  }
  if (Trip[14].x > .0005) { // Stretching
    float I = Trip[14].x * mask, t = Trip[14].y, S = Trip[14].z, F = Trip[14].w, seed = TripMore[14].z; vec2 dir = TripMore[14].xy;
    p.y += o.y * I * S * .75 * far * sin(t * .8 + (o.x + o.z) * .035 * F);
  }
  if (Trip[15].x > .0005) { // Twisted towers
    float I = Trip[15].x * mask, t = Trip[15].y, S = Trip[15].z, F = Trip[15].w, seed = TripMore[15].z; vec2 dir = TripMore[15].xy;
    vec2 c0 = 100. * floor(o.xz / 100. + .5), c = o.xz - c0; float in1 = smoothstep(49., 40., max(abs(c.x), abs(c.y)));
    float a = I * S * 1.3 * sin(o.y * .03 * F + t * .6) * smoothstep(1., 26., o.y) * far * in1;
    p.xz += rot(a) * c - c;
  }
  if (Trip[16].x > .0005) { // Melting
    float I = Trip[16].x * mask, t = Trip[16].y, S = Trip[16].z, F = Trip[16].w, seed = TripMore[16].z; vec2 dir = TripMore[16].xy;
    float nz = vnoise2(o.xz * .09 * F + seed), h = max(o.y, 0.), m = I * S * far * (.55 + .45 * sin(t * .4 + nz * 6.));
    p.y -= h * m * .5 * (.35 + nz);
    p.xz += m * 2.2 * smoothstep(0., 7., h) * vec2(sin(h * .28 * F + nz * 9. + t * .8), cos(h * .25 * F + nz * 7. - t * .7));
  }
  if (Trip[17].x > .0005) { // Folding city
    float I = Trip[17].x * mask, t = Trip[17].y, S = Trip[17].z, F = Trip[17].w, seed = TripMore[17].z; vec2 dir = TripMore[17].xy;
    vec2 q = p.xz - uFocus.xz, ax = rot(t * .06) * dir; float d = dot(q, ax), s = sign(d), fl = 26.;
    float R = mix(1500., 130., pow(clamp(I, 0., 1.), .5)) * S, y = p.y - uFocus.y, th = min(max(abs(d) - fl, 0.) / R, 3.05);
    if (th > 0.) { float r = R - y; p.xz += ax * (s * (fl + r * sin(th)) - d); p.y = uFocus.y + R - r * cos(th); }
  }
  if (Trip[18].x > .0005) { // Morphing matter
    float I = Trip[18].x * mask, t = Trip[18].y, S = Trip[18].z, F = Trip[18].w, seed = TripMore[18].z; vec2 dir = TripMore[18].xy;
    vec3 q = o * .06 * F; p += I * 9. * S * far * (vec3(vnoise(q + t * .25), vnoise(q + 17. - t * .2), vnoise(q + 41. + t * .22)) - .5) * vec3(1., smoothstep(0., 6., o.y) + .35, 1.);
  }
  if (Trip[19].x > .0005) { // Leaning streets
    float I = Trip[19].x * mask, t = Trip[19].y, S = Trip[19].z, F = Trip[19].w, seed = TripMore[19].z; vec2 dir = TripMore[19].xy;
    p.xz += dir * o.y * I * S * .55 * far * sin(t * .5 + dist * .022 * F);
  }
  if (Trip[50].x > .0005) { // Morphing objects
    float I = Trip[50].x * mask, t = Trip[50].y, S = Trip[50].z, F = Trip[50].w, seed = TripMore[50].z; vec2 dir = TripMore[50].xy;
    if (uLoose > 0.) { vec3 l = p - org; float h1 = hash21(floor(org.xz)); l *= 1. + I * S * .55 * far * vec3(sin(t * 1.3 + h1 * 30. + l.y * F), sin(t + h1 * 50.), cos(t * 1.1 + h1 * 20. + l.y * F)); p = org + l; }
  }
  if (Trip[53].x > .0005) { // Floating objects
    float I = Trip[53].x * mask, t = Trip[53].y, S = Trip[53].z, F = Trip[53].w, seed = TripMore[53].z; vec2 dir = TripMore[53].xy;
    if (uLoose > 0.) { float h1 = hash21(floor(org.xz) + seed), up = I * S * (2. + 9. * h1) * smoothstep(5., 30., dist) * (.75 + .25 * sin(t + h1 * 20.)); vec3 l = p - org; float a = min(up * .12, 1.) * sin(t * .5 * F + h1 * 30.);
      l.xy = rot(a) * l.xy; l.zy = rot(a * .7) * l.zy; p = org + l; p.y += up; }
  }
  if (Trip[54].x > .0005) { // Warped horizon
    float I = Trip[54].x * mask, t = Trip[54].y, S = Trip[54].z, F = Trip[54].w, seed = TripMore[54].z; vec2 dir = TripMore[54].xy;
    float r = min(dist, 520.); p.y += I * S * .0009 * r * r * sin(atan(p.z - uFocus.z, p.x - uFocus.x) * floor(1. + F) + t * .5);
  }
  if (Trip[55].x > .0005) { // Giant and tiny
    float I = Trip[55].x * mask, t = Trip[55].y, S = Trip[55].z, F = Trip[55].w, seed = TripMore[55].z; vec2 dir = TripMore[55].xy;
    float k = exp(sin(t * .35 * F) * I * 1.1 * S); p = uFocus + (p - uFocus) * k;
  }
  return p - cam + lift;
}
vec3 phyce_bend(vec3 pos) { return phyce_bend(pos, pos, 0.); }
#endif
