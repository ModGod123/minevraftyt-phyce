# Progress

## Done
- Pack found: Modrinth App instance `phyce`, Minecraft 26.4.1, Fabric loader 0.20.1, no mods installed.
- `core`: goods, formulas, growth, haggling, orders, street, sellers, heat, sleep, supply, minigame scoring, save format. 41 tests, including all of Appendix C.
- `story.json`: every visible string of Appendix A, checked in order and to the character.
- Project shell from the official Fabric template.

## Not verified
- The mod itself has never been compiled or started. The workspace could not reach the Fabric, Mojang or Maven servers.

## Next
1. `./gradlew build` with network access, then start the client once. That finishes milestone 1.
2. Milestone 2: act 1 from beginning to end.

## Running the tests
- `tools/test-core.sh`: core and script tests. Needs a JDK 21 or newer and a Gradle install (`GRADLE_HOME`, default `/opt/gradle`), no network.
- `./gradlew build`: everything. Needs Java 25 and network access.
