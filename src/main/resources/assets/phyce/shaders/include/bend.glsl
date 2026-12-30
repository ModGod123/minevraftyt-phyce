#include <phyce:effects.glsl>
#ifndef PHYCE_BEND
#define PHYCE_BEND

// World bending: moves the picture of the world, never the world. pos is measured from the camera.
// Every push depends only on where a corner is, so neighbors move together and no gaps open.
vec3 phyce_bend(vec3 pos) {
    if (TripWorld.w < 0.5) return pos;
    vec3 world = pos + vec3(CameraBlockPos) - CameraOffset;
    vec3 push = vec3(0.0);
    vec4 b = Trip[FX_BREATHE], w = Trip[FX_WALLPULSE];
    if (b.x > 0.001) push += b.x * 0.16 * sin(b.y * 0.9 + world.yzx * 0.55 * b.w + world.zxy * 0.31) * (0.65 + 0.35 * sin(b.y * 0.5));
    if (w.x > 0.001) push.xz += w.x * 0.2 * vec2(sin(w.y * 1.4 + world.y * 0.9 + world.z * 0.35), sin(w.y * 1.2 + world.y * 0.8 + world.x * 0.35));
    // Whatever is right at the eye stays put, and the far city moves more, so that it can be seen.
    float away = length(pos);
    return pos + push * smoothstep(0.7, 3.5, away) * (1.0 + min(away, 120.0) * 0.012);
}
#endif
