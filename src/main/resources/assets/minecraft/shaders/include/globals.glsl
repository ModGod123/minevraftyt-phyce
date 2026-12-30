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
    vec4 TripWorld;
    vec4 Trip[66];
    vec4 TripMore[66];
    vec4 TripColor[330];
};

#endif
