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

## Milestone 3, art and items: done
- [x] One list, `core/Catalog`, feeds the registry, the nine tabs, the dev menu and the tests
- [x] Every entry of every tab placed, used, shot, driven or worn by `CreativeTest` in an ordinary creative world
- [x] Art test (`ArtScene`): every item in the hand covers 1% to 60% of the picture; every gun's sights are within 2 pixels of the middle; 42 vehicles outside and from the driver's seat; every person and creature; all furniture and plants
- [x] PHYCE's own typeface, panels, buttons and title page

## Milestone 4, hallucinations: done
- [x] All 66 effects, checked one by one to change the picture, and N to clear all of it; editor, presets, flash limiter (on by default)
- [x] Sway, heavy eyelids, slowed time, and smoke that fills your room

## Milestone 5, Trippy walks: done
- [x] All 19 woods, five voices, all nine events, 1,200 blocks walked without a gap, the same trees every time

## Milestone 6, Sandbox: done
- [x] The city with its districts, 29 shop doors, 12 dealers, home, people, traffic that keeps to the lights, four gangs, wizards, police up to five stars with a helicopter
- [x] Vehicles that bend, lose parts, burn and explode; garage, tuning, nitro, wheelies
- [x] The dev menu's twelve pages: 350 buttons and 106 sliders pressed and moved by `SandboxTest`, each one seen to change something
- [x] The dev menu on the title page; Sandbox, Continue sandbox, Settings

## Not finished
- **Story chapters 2 to 29 and Dealer acts 2 to 20.** Only the first of each can be played.
- **Frame rate is not known.** The test machine has no graphics card. There, drawing 20 vehicles and 400 plants takes the processor half again as long as an empty view (77 ms against 52). Somebody has to look at the frame counter on a real computer.
- **No sound has been heard.** The test machine has no sound card. All sounds are Minecraft's own, standing in for engines, sirens and guns; there is no generated music, no playlist, and none of the sound effects tied to hallucinations.
- Not tried with Sodium or Iris. They replace the terrain shader, so walls would not bend there.
- Graphics presets, look smoothing apart from Minecraft's own, and the choice of which messages to show.
- Weather is Minecraft's: clear, cloudy, fog and rain change the sky, but streets don't get wet and there are no puddles.
- Company in your room only comes when the chapter calls for it; section 13 wants it whenever you are high.
- People and plants in pots don't bend with the walls: only the terrain shader does.
- The stag's sparks are square. Dancers and the one who peeks from behind a tree are small in the picture.
- Smoking and eating have Minecraft's gestures, not their own.
- The trimming minigame has no test for a bad run. Dealer Mode's shop door doesn't open onto the street yet.
- Playing with others has not been tried.

## Running the tests
- `./gradlew build`: unit tests and the jar. Needs Java 25.
- `./gradlew runClientGameTest -Ponly=NAME`: one test in a real client: `story`, `dealer`, `art` (with `-Ppart=1` to `5`), `tabs`, `effects`, `walk`, `sandbox`, `sandbox2`, `city` (`-Ppart=1` to `3`), or `title`, which takes the pictures for the title page. Without `-Ponly` all of them, most of an hour without a graphics card. Pictures land in `build/run/clientGameTest/screenshots`. Without a screen, put `xvfb-run -a -s "-screen 0 1280x960x24"` in front and install `mesa-vulkan-drivers`.
- `tools/test-core.sh`: only `core`, without a network. Needs a Gradle install (`GRADLE_HOME`, default `/opt/gradle`).
