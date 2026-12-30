# PHYCE: Dealer

The whole plan, story script and numbers are in `docs/DEALER.md`. Read that, this file and `PROGRESS.md` before doing anything.

- Minecraft 26.4.1, Fabric loader 0.20.1, Java 25, Mojang names (no mappings).
- `core` has no Minecraft imports. `tools/test-core.sh` tests it offline; `./gradlew build` tests and builds everything.
- Story words live in `src/main/resources/data/phyce_dealer/story.json`: per step, every visible string in source order, with `{}` where the script inserts a value. `ScriptTest` compares it with Appendix A. Never reword it.
- Write the test first. Log every departure from the original in `DIFFERENCES.md`.
