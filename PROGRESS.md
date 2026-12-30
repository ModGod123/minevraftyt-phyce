# Progress

## Milestone 1, set-up: done
- [x] Modrinth instance `phyce`: Minecraft 26.4.1, Fabric loader 0.20.1, no mods.
- [x] The mod loads in the real client.
- [x] `tools/convert.mjs` turns Appendices A, B and D into data files.
- [x] `core` passes Appendix E. Data test: 21 guns, 74 items, 24 substances, 21 strains, 42 vehicles, 66 effects, 7 presets, 19 woods, 29 shop doors, 12 dealers. Script test: every line of 29 chapters and 20 acts.

## Milestone 2, Story chapter 1: done
- [x] PHYCE title page with a photosensitivity warning on first start; separate worlds and saves for each mode
- [x] The park, Mirrow, buying the tab, the walk home, your room, couch, eyes, company, the Host
- [x] Eleven effects: fractal, mandala, sacred, kaleido, breathe, wallpulse, vibrance, huecycle, aberration, trails, breathetex. N for normal vision
- [x] Dealer act 1, moved over from the earlier plan
- [x] Both played by `StoryPlaythrough` and `DealerPlaythrough` in a real client, each with a quit and reload halfway

## Milestone 3, art and items: in progress
- [x] One list, `core/Catalog`, feeds the registry, the tabs and the tests
- [x] Loader and renderer for the kit's 398 models, from the graphics card's memory, copies drawn together, three distances for vehicles, two for plants
- [x] First gun, car and trees compared with the kit's pictures
- [x] First-person hands with fingers, for everything the mod adds
- [x] Guns fire, run dry, reload, aim, take parts; food, smokes, carts and batteries, grenades, bottles; 42 vehicles that drive; furniture, street things and plants that stand, light up and can be sat on
- [ ] Creative test: every tab, every entry, every use
- [ ] Art sheets looked at: guns in hand and aimed, other items in hand, vehicles outside and from the driver's seat, furniture, plants
- [ ] Hands in the player's own skin and sleeve
- [ ] The ninth tab: people
- [ ] Bottles of the woods' air, grass, ferns, glowing caps
- [ ] The laptop's tools and upgrades as items
- [ ] Shop counters, shelves, fridges, signs and the city's own building blocks
- [ ] The rooms of milestone 2 refurnished with the new models
- [ ] Frame time of 20 vehicles and 400 plants

## Unfinished in what is already there
- Company in the room only comes when the chapter calls for it; section 13 wants it whenever you are high.
- Smoke past 30% doesn't get you high by itself yet. Smoking has no animation. Sway, eyelids and the other body effects are not applied.
- People and plants in pots don't bend with the walls: only the terrain shader does.
- Editor, presets, flash limiter, comfort settings and sound effects (milestones 4 and 5).
- The trimming minigame has no test for a bad run.
- Dealer Mode's shop door doesn't open onto the street yet.
- Not measured: frame rate on a real graphics card. Not heard: any sound. The test machine has neither.
- Not tried with Sodium or Iris. They replace the terrain shader, so walls would not bend there.

## Running the tests
- `./gradlew build`: unit tests and the jar. Needs Java 25.
- `./gradlew runClientGameTest`: both playthroughs, about 6 minutes without a graphics card. Pictures land in `build/run/clientGameTest/screenshots`. Without a screen, put `xvfb-run -a -s "-screen 0 1280x960x24"` in front and install `mesa-vulkan-drivers`.
- `tools/test-core.sh`: only `core`, without a network. Needs a Gradle install (`GRADLE_HOME`, default `/opt/gradle`).
