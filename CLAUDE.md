# PHYCE

The whole plan, both scripts and every number are in `docs/PHYCE.md`. Read its sections 1 to 6, this file and `PROGRESS.md` first, and other parts when their milestone comes. The appendices win over the sections.

- Minecraft 26.4.1, Fabric loader 0.20.1, Fabric API, Java 25, Mojang names (no mappings).
- `core` has no Minecraft imports. Write its tests first.
- Never retype data. `npm install --prefix tools && node tools/convert.mjs` turns the appendices into `src/main/resources/data/phyce/*.json`. In `story.json` and `dealer.json` each step lists every visible string in source order, with `{}` where the script inserts a value; `s.t(n)` reads the n-th.
- Acts and chapters run on their own thread, in turns with the server (`core/Script`). In `Stage` code, anything that touches the world goes through `host`.
- The hallucination engine's values travel at the end of Minecraft's `Globals` block: `client/Trip` writes them, `assets/minecraft/shaders/include/globals.glsl` declares them, in the same order.
- Log every departure from the original in `DIFFERENCES.md`, and everything unfinished in `PROGRESS.md`.
