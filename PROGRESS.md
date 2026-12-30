# Progress

## Done
- Pack found: Modrinth App instance `phyce`, Minecraft 26.4.1, Fabric loader 0.20.1, no mods installed.
- `core`: goods, formulas, growth, haggling, orders, street, sellers, heat, sleep, supply, minigame scoring, save format. 41 of the unit tests, including all of Appendix C.
- `story.json`: every visible string of Appendix A, checked in order and to the character.
- Project shell from the official Fabric template.

- Milestone 1: the mod loads in the real 26.4.1 client with Fabric API.
- Milestone 2, act 1 from beginning to end: Dealer button, list of acts, the back room, telephone, dialogue, planting, watering, cutting, the trimming minigame, saving at each step.
- `Playthrough` plays all of that in a real client with keyboard and mouse. It leaves the minigame halfway, and quits and reloads in the middle of the act.

## Known gaps
- Sound has not been heard: the test machine has no sound device.
- Frame rate has not been measured on a real graphics card.
- The trimming minigame has an automatic test for a careful run and for leaving halfway, not yet for a bad run.
- Plain art. Milestone 8 is for looks.

## Next
Milestone 3: the city.

## Where things are
- `core/Script`: runs a story step on its own thread, in turns with the game. Use `host` for anything that touches the world.
- `story/Stage`: the script's `s`. `story/Acts`: the steps. `story/Game`: the open world, prompts and messages.
- `client/Hud`, `TalkScreen`, `TrimScreen`, `ActsScreen`. One message type, `Msg`, carries everything.

## Running the tests
- `tools/test-core.sh`: core and script tests. Needs a JDK 21 or newer and a Gradle install (`GRADLE_HOME`, default `/opt/gradle`), no network.
- `./gradlew build`: all unit tests and the jar. Needs Java 25 and network access.
- `./gradlew runClientGameTest`: the playthrough. Pictures land in `build/run/clientGameTest/screenshots`. Without a screen, put `xvfb-run -a -s "-screen 0 1280x960x24"` in front and install `mesa-vulkan-drivers`.
