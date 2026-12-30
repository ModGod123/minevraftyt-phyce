// Turns the original's own effect list into Minecraft shaders and the presets' data.
// Usage: node tools/effects.mjs <folder with the original's source>
import { mkdirSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const from = (f) => import(pathToFileURL(resolve(process.argv[2], f)));
const { EFFECTS } = await from('trip/effects.js'), { BUILTIN } = await from('trip/presets.js'), { COMMON, INKS } = await from('core/glsl.js');
const out = new URL('../src/main/resources/', import.meta.url).pathname, shaders = out + 'assets/phyce/shaders/';
const at = Object.fromEntries(EFFECTS.map((e, i) => [e.id, i])), made = '// Made by tools/effects.mjs from the original\'s effect list. Change it there, not here.\n';
mkdirSync(shaders + 'post', { recursive: true });

// Old GLSL to new.
const modern = (s) => s.replace(/texture2D\(/g, 'texture(').replace(/varying .*\n/g, '').replace(/uniform sampler2D uPal;\n#define PAL_ROWS __ROWS__\n/, '')
	.replace(/vec3 c = texture\(uPal.*?\n#ifdef DISPLAY_SPACE\n  return c;.*?\n#else\n  return c \* c;\n#endif/s, `x = fract(x) * 5.; int i = int(x), row = int(C.w + .5) * 5; vec3 c = mix(TripPalette[row + i].rgb, TripPalette[row + (i + 1) % 5].rgb, smoothstep(0., 1., fract(x)));\n#ifdef DISPLAY_SPACE\n  return c;\n#else\n  return c * c;\n#endif`);
const block = (e, amount) => `
  if (Trip[${at[e.id]}].x > .0005) { // ${e.name}
    vec4 A = Trip[${at[e.id]}], B = TripMore[${at[e.id]}], C = TripInkA[${at[e.id]}], D = TripInkB[${at[e.id]}];
    float I = A.x * ${amount}, t = A.y, S = A.z, F = A.w, seed = B.z; vec2 dir = B.xy;${modern(e.glsl)}
  }`;
const run = (stage, pick, amount) => EFFECTS.filter((e) => e.stage === stage && pick(e)).map((e) => block(e, amount)).join('');
const head = `#version 330
#extension GL_ARB_separate_shader_objects : require
${made}#include <minecraft:globals.glsl>
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
`;
const helpers = modern(COMMON) + modern(INKS);
const seen = `
uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
vec3 back(vec2 u, float d) {
#ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
  float z = d;
#else
  float z = d * 2. - 1.;
#endif
  vec4 q = TripBack * vec4(u * 2. - 1., z, 1.); return q.xyz / q.w; }
`;

writeFileSync(shaders + 'include/bend.glsl', `${made}#include <phyce:effects.glsl>
#ifndef PHYCE_BEND
#define PHYCE_BEND
#ifndef TAU
${modern(COMMON)}
#endif

// World bending: moves the picture of the world, never the world. pos is measured from the camera, org is where a loose thing stands.
vec3 phyce_bend(vec3 pos, vec3 from, float uLoose) {
  if (TripWorld.w < .5) return pos;
  vec3 cam = vec3(CameraBlockPos) - CameraOffset, lift = vec3(0., TripFocus.y, 0.), o = pos + cam - lift, org = from + cam - lift, uFocus = vec3(TripFocus.x, 0., TripFocus.z);
  vec3 p = o; vec2 fq = o.xz - uFocus.xz; float dist = length(fq), uSafe = TripFocus.w, uFront = TripWorld.y;
  float far = smoothstep(uSafe, uSafe * 4. + 14., dist), mask = smoothstep(uFront, uFront - 40., dist);
${EFFECTS.filter((e) => e.stage === 'world' && !e.shadow).map((e) => `  if (Trip[${at[e.id]}].x > .0005) { // ${e.name}
    float I = Trip[${at[e.id]}].x * mask, t = Trip[${at[e.id]}].y, S = Trip[${at[e.id]}].z, F = Trip[${at[e.id]}].w, seed = TripMore[${at[e.id]}].z; vec2 dir = TripMore[${at[e.id]}].xy;${modern(e.glsl)}
  }`).join('\n')}
  return p - cam + lift;
}
vec3 phyce_bend(vec3 pos) { return phyce_bend(pos, pos, 0.); }
#endif
`);

writeFileSync(shaders + 'post/surface.fsh', `${head}${helpers}${seen}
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
${run('surface', (e) => e.warp, 'mask')}
  vec3 col = tex(suv); float lum0 = lum(col);
  // By day patterns are painted on and lit by the sun; at night they carry their own light.
  float inkLight = mix(lum0 * 1.7 + .05, .5, mix(.3, .88, night));
  #define detail(size) smoothstep((size) * .95, (size) * .25, px)
  #define INK(c, a) col = lay(col, (c) * inkLight, clamp((a) * I, 0., 1.), D.w)
${run('surface', (e) => !e.warp, 'mask')}
  if (Trip[${at.impshadow}].x > .0005 && !sky) { // Impossible shadows. Minecraft has no moving shadows to bend, so these are cast here, by a light that wanders.
    vec4 A = Trip[${at.impshadow}]; float I = A.x * mask, t = A.y, S = A.z, F = A.w; vec2 dir = TripMore[${at.impshadow}].xy;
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
`);

writeFileSync(shaders + 'post/screen.fsh', `${head.replace('#extension', '#define DISPLAY_SPACE\n#extension')}${helpers}${seen}
#define tColor InSampler
vec2 mirror(vec2 u) { return abs(mod(u + 1., 2.) - 1.); }
void main() {
  vec2 uv = texCoord, split = vec2(0.), asp = vec2(ScreenSize.x / ScreenSize.y, 1.); vec3 uMove = TripMove.xyz; float uFrontK = min(1., TripWorld.y / 250.);
${run('screen', (e) => !e.color, 'uFrontK')}
  uv = mirror(uv); float zb = texture(DepthSampler, uv).r, depth = zb <= 0. ? 300. : min(length(back(uv, zb)), 300.);
  vec3 col = texture(tColor, uv).rgb;
  if (dot(split, split) > 1e-9) { col.r = texture(tColor, mirror(uv + split)).r; col.b = texture(tColor, mirror(uv - split)).b; }
${run('screen', (e) => e.color, 'uFrontK')}
  fragColor = vec4(clamp(col, 0., 1.), 1.);
}
`);

writeFileSync(shaders + 'post/time.fsh', `${head.replace('#extension', '#define DISPLAY_SPACE\n#extension')}${helpers}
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
${run('time', () => true, 'uFrontK')}
  // The flash limiter: how much brighter or darker the picture may get in a second, no matter which effects do it.
  if (TripTime.w > .5 && TripTime.z > 2.5) {
    float was = 0., now = 0.; for (int i = 0; i < 25; i++) { vec2 u = (vec2(i % 5, i / 5) + .5) / 5.; was += lum(tex(prev, u)) / 25.; now += lum(tex(InSampler, u)) / 25.; }
    float most = 1.1 * uDt + .004, to = clamp(now, was - most, was + most); col *= clamp((to + .02) / (now + .02), .2, 1.8);
  }
  fragColor = vec4(clamp(col, 0., 1.), 1.);
}
`);

for (let i = 0; i < 4; i++) writeFileSync(shaders + `post/echo${i}.fsh`, `${head}uniform sampler2D InSampler;\nvoid main() { if (int(TripTime.y) != ${i}) discard; fragColor = vec4(texture(InSampler, texCoord).rgb, 1.); }\n`);
writeFileSync(shaders + 'post/slow.fsh', `${head}uniform sampler2D InSampler;\nuniform sampler2D SlowSampler;\nvoid main() { fragColor = vec4(mix(texture(SlowSampler, texCoord).rgb, texture(InSampler, texCoord).rgb, max(1. - exp(-TripTime.x * .9), .004)), 1.); }\n`);

const target = (sampler_name, t, more = {}) => ({ sampler_name, target: t, ...more }), pass = (name, inputs, output) => ({ vertex_shader: 'minecraft:core/screentriangle', fragment_shader: `phyce:post/${name}`, inputs, output });
const main = target('In', 'minecraft:main', { bilinear: true }), depth = target('Depth', 'minecraft:main', { use_depth_buffer: true });
writeFileSync(out + 'assets/phyce/post_effect/trip.json', JSON.stringify({
	targets: { painted: {}, bent: {}, out: {}, slower: {}, before: { persistent: true }, slow: { persistent: true }, e0: { persistent: true }, e1: { persistent: true }, e2: { persistent: true }, e3: { persistent: true } },
	passes: [
		pass('surface', [main, depth], 'painted'), pass('screen', [target('In', 'painted', { bilinear: true }), depth], 'bent'),
		pass('time', [target('In', 'bent'), target('Before', 'before', { bilinear: true }), target('Slow', 'slow', { bilinear: true }), ...[0, 1, 2, 3].map((i) => target('E' + i, 'e' + i, { bilinear: true }))], 'out'),
		pass('copy', [target('In', 'out')], 'before'), ...[0, 1, 2, 3].map((i) => pass('echo' + i, [target('In', 'bent')], 'e' + i)),
		pass('slow', [target('In', 'bent'), target('Slow', 'slow')], 'slower'), pass('copy', [target('In', 'slower')], 'slow'), pass('copy', [target('In', 'out')], 'minecraft:main'),
	],
}, null, '\t') + '\n');

const keep = ({ on, intensity, colorA, colorB, ...p }) => ({ strength: intensity, a: colorA, b: colorB, ...p });
writeFileSync(out + 'data/phyce/presets.json', JSON.stringify(BUILTIN.map((p) => ({ id: p.id, name: p.name, text: p.about, fx: Object.fromEntries(Object.entries(p.effects).filter(([, e]) => e.on).map(([id, e]) => [id, keep(e)])) })), null, '\t') + '\n');
console.log(EFFECTS.length, 'effects,', BUILTIN.length, 'presets');
