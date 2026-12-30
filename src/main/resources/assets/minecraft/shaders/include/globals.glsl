#ifndef MINECRAFT_GLOBALS_GLSL
#define MINECRAFT_GLOBALS_GLSL

layout(std140) uniform Globals {
    ivec3 CameraBlockPos;
    float GlintAlpha;
    vec3 CameraOffset;
    float GameTime;
    vec2 ScreenSize;
    int MenuBlurRadius;
    int UseRgss;
    // PHYCE adds everything from here on. Trip.java writes it, in this order.
    mat4 TripBack;
    mat4 TripForward;
    vec4 TripWorld;         // smoke in the room, how far the wave has come, night, anything on
    vec4 TripFocus;         // the player's feet, and how near them nothing bends
    vec4 TripMove;          // how the view turns and walks, 2 tan(fov / 2)
    vec4 TripTime;          // seconds since the last frame, which echo is filled now, pictures before this one, flash limiter
    vec4 Trip[66];          // strength, running time, scale, frequency
    vec4 TripMore[66];      // direction, seed
    vec4 TripInkA[66];      // first own color, palette (0: the two own colors)
    vec4 TripInkB[66];      // second own color, blend
    vec4 TripPalette[75];   // five stops for each palette
};

#endif
