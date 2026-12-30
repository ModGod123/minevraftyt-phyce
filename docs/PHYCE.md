# Build all of PHYCE in Minecraft

You are building one Minecraft mod that recreates my whole game PHYCE: Sandbox, Story Mode, Dealer Mode and Trippy Walks, complete.

## Contents

- 1. What I want (lines 57 to 68)
- 2. How to use this file (lines 69 to 78)
- 3. Where things are (lines 79 to 90)
- 4. What "1:1" means (lines 91 to 105)
- 5. Rules (lines 106 to 118)
- 6. Shape of the mod (lines 119 to 136)
- 7. The city (lines 137 to 187)
- 8. The player, screen, menus and saves (lines 188 to 212)
- 9. Items, guns and fighting (lines 213 to 233)
- 10. People, wizards, gangs and police (lines 234 to 253)
- 11. Vehicles (lines 254 to 265)
- 12. The hallucination engine (lines 266 to 290)
- 13. Home, rolling, the bong and yarts (lines 291 to 307)
- 14. Shops, money, jobs and food (lines 308 to 323)
- 15. Sandbox: the dev menu and garage (lines 324 to 371)
- 16. Trippy Walks (lines 372 to 410)
- 17. The story engine, for both stories (lines 411 to 457)
- 18. Story Mode: all 29 chapters (lines 458 to 501)
- 19. Dealer Mode: the back room and laptop (lines 502 to 520)
- 20. Dealer Mode: growing and making (lines 521 to 549)
- 21. Dealer Mode: selling, sellers and trouble (lines 550 to 575)
- 22. Dealer Mode: all 20 acts (lines 576 to 612)
- 23. Graphics, sound and settings (lines 613 to 621)
- 24. Order of work (lines 622 to 650)
- 25. Finish line (lines 651 to 672)
- 26. Creative mode: every item, in tabs (lines 673 to 700)
- 27. Models and art (lines 701 to 770)
- Appendix A. Story Mode: the complete script of all 29 chapters (lines 771 to 774)
  - A1. chapters.js: chapters 1 to 6, 18 and 29 (lines 775 to 1742)
  - A2. errands.js: chapters 7 to 12 (lines 1743 to 2771)
  - A3. nights.js: chapters 13 to 17 (lines 2772 to 4151)
  - A4. tickets.js: chapters 19 to 28 (lines 4152 to 5926)
- Appendix B. Dealer Mode: the complete script of all 20 acts (lines 5927 to 5928)
  - B1. acts.js (lines 5929 to 7594)
- Appendix C. Dealer Mode: the numbers (lines 7595 to 7596)
  - C1. goods.js (lines 7597 to 7989)
- Appendix D. Every item, gun, vehicle, effect and setting (lines 7990 to 7993)
  - D1. Guns (lines 7994 to 8042)
  - D2. Everything else you can carry (lines 8043 to 8101)
  - D3. Substances in the game (lines 8102 to 8133)
  - D4. Strains (lines 8134 to 8162)
  - D5. Yarts, papers (lines 8163 to 8175)
  - D6. Vehicles (lines 8176 to 8250)
  - D7. Shops (lines 8251 to 8273)
  - D8. Places (lines 8274 to 8283)
  - D9. The hallucination engine: 66 effects (lines 8284 to 8371)
  - D10. The 19 woods of Trippy Walks (lines 8372 to 8399)
  - D11. Settings (lines 8400 to 8413)
- Appendix E. Test values (lines 8414 to 8444)

## 1. What I want

Build my whole game PHYCE inside Minecraft: **every mode, every mission, every feature**. It is a first-person and third-person city you can walk and drive, with a hallucination engine that reshapes it live. It has five parts, all of which you must finish:

1. **Sandbox**: the city with everything switched on and a dev menu. The original also has a hack menu. **I don’t want that one in the mod.**
2. **Story Mode**: 29 chapters, two endings.
3. **Dealer Mode**: 20 acts, two endings, its own shop, money and save.
4. **Trippy Walks**: an endless forest of 19 woods.
5. **Everything they share**: the city, home, items, guns, vehicles, people, gangs, police, shops, minigames, menus, settings and saves.

Same story, same words, same order, same numbers, same map, told with Minecraft blocks, entities and screens. Work until the finish line in section 25 is met. "Too big" is not a reason to leave something out: it is a reason to do it in the order of section 24.

## 2. How to use this file

This file is long on purpose. It holds the complete scripts of all 49 missions and every number in the game. Don’t load it all at once.

1. Read sections 1 to 6 now.
2. Read the other sections and appendices when their milestone comes. The table of contents above gives line numbers, so you can read just that part.
3. **The appendices are the truth.** If a section and an appendix differ, the appendix wins. If both are silent, look in `reference/source/`, then choose what is most fun.
4. This file is `docs/PHYCE.md` in the repo. Keep the short `CLAUDE.md` that points to it, and keep `PROGRESS.md`: what is done, what is next, how to run the tests. After any break, or when your context is cleared, read those before doing anything.
5. If you also have an older file called "PHYCE Dealer Mode" or "PHYCE-Minecraft-Master-Prompt", ignore it. This file replaces it.

## 3. Where things are

- **GitHub repo:** https://github.com/ModGod123/minevraftyt-phyce (that spelling is correct). The mod’s source goes here. It holds what you have built so far: read `CLAUDE.md`, `PROGRESS.md` and `DIFFERENCES.md` there.
- **Modrinth modpack:** I have put the project in a Modrinth modpack. Find it before you write any code, in this order:
  1. In the repo: a `.mrpack` file (a zip with `modrinth.index.json` inside) or an unpacked `modrinth.index.json`. Its `dependencies` block names the Minecraft version and the loader.
  2. On this computer, in the Modrinth App’s instances: `%AppData%\ModrinthApp\profiles\` on Windows, `~/Library/Application Support/ModrinthApp/profiles/` on macOS, `~/.local/share/ModrinthApp/profiles/` on Linux. Look for a name like "phyce" or "minevraftyt". `logs/latest.log` states the exact Minecraft version and loader, and the jars in `mods/` confirm the loader (`fabric.mod.json` or `META-INF/neoforge.mods.toml`).
- **Reference folder (optional, but use it if it is there):** `reference/source/` is the full source code of the original game (version 2.4.0, without the hack menu), tidied so that it is readable. `reference/pictures/` has screenshots of the rooms, screens and modes. `reference/places.json` has exact positions. Read the code of a feature before you rebuild that feature. If the folder isn’t there, this file is enough. The original game’s own GitHub repo may be an old version without Dealer Mode, so don’t rely on it.

**Match the pack exactly:** its Minecraft version, its loader, its Java version. If you find neither a pack nor a version, ask me one question, "Which Minecraft version and loader?", and wait. If I say "you choose", use Fabric on the newest Minecraft version that has a stable Fabric API.

Minecraft modding changes quickly. Version 26.1 and later need Java 25 and use Mojang’s own names with no mappings; 1.21.x uses Java 21 and does need mappings. Read the loader’s current documentation and official template for the exact version you found. Don’t write version-specific code from memory.

## 4. What "1:1" means

| Must be identical | Made in Minecraft’s style |
|---|---|
| All 29 chapters and 20 acts, every step, their order, choices and endings | Buildings: blocks with 32× textures. People: Minecraft’s shape, richly drawn. Vehicles, items, plants and furniture: the original’s own models (section 27) |
| Every line of dialogue, caption, goal and message, character for character, curly quotes included | Animations: in Minecraft’s way, but each action has its own (section 27) |
| Every price, timer, count, damage, health value, formula, reward and unlock | Mouse minigames become custom screens with the same steps and scoring |
| Where everything stands in the city (1 metre = 1 block, same x and z) | Aiming, driving and movement, tuned to feel good in Minecraft |
| Every item, vehicle, strain, effect, dev menu switch and setting in Appendix D, by name | How each one is drawn |
| Boss tricks and phases | Sounds: vanilla ones, or ones you make |

Some things can’t be the same in this engine: soft metal, flowing blood, muscles in ragdolls. For those, section 9 and section 11 say what the player must be able to see and do. Reach that by the simplest way that works.

If you differ from the original, pick the closest thing that is fun and add one line to `DIFFERENCES.md`: what, and why. Never leave something out silently. Never shorten a script. Never write "simplified for now" and move on: put it in `PROGRESS.md` as unfinished.

## 5. Rules

1. **It stays a game.** Substances are game items with game effects, exactly as listed in Appendix D. Never add real doses, recipes, growing or making instructions. The names of real plants are only names, and their effects are invented. Dealer Mode sells only invented goods. Keep the parts that show harm as they are: overdoses, crashes, naloxone, and Juno’s chapter.
2. **No sexual content, no minors in fights, drugs or crime.** Everybody in the city is an adult. The only children are the lines in the script (the girl at the bus stop), and nobody can hurt them.
3. The models and pictures in the kit are mine: use them (section 27). All other art, models and sounds are made by you in code or drawn by you, or are CC0/MIT and listed in `CREDITS.md`. No real brands or logos, no characters from other games, nothing copied from other mods. Vehicle and shop names are invented: use the ones here.
4. **No hack menu.** Never build one: no seeing people through walls as a cheat, no aimbot, triggerbot, kill aura, bunny hop, radar cheats or anything like them, and no key for it. The dev menu’s cheats stay. They work only in this mod’s own worlds, and are off on any server.
5. A photosensitivity warning on first start, a key that returns to normal vision at any moment (N), a flash limiter that is on by default, and a camera-motion setting.
6. Don’t touch my playing instance until the end. Back it up first, never change my existing worlds, never remove my mods. Test in the development client or in a copy.
7. **Don’t publish anything to Modrinth.** Its content rules don’t allow projects made mostly by AI to be published publicly, and it has a rule about real-life drugs. This is for my own pack. Tell me if you think I’m about to break those rules.
8. Commit to the repo after every milestone with a clear message, and push. Never force-push. Never commit other people’s mod jars, secrets, `run/`, `build/` or `reference/`.
9. Add another mod as a dependency only if it is already in my pack or I say yes. If the pack already has a gun, vehicle, animation or shader mod, tell me and suggest whether to use it.
10. One generic system driven by data is better than fifty special cases. Items, guns, vehicles, effects, strains, shops, woods and settings are data files. Missions are scripts on one engine.

## 6. Shape of the mod

Mod id `phyce`, display name "PHYCE".

- `core`: plain Java with **no Minecraft imports**: formulas, items, money, haggling, growth, wanted level, substances, saves, story state. This is what the unit tests cover.
- `data`: JSON made from Appendix D and the scripts. Write a small script that converts the appendices, so nothing is retyped by hand.
- `story`: the script runner, 29 chapters and 20 acts.
- `trip`: the hallucination engine.
- `world`: the city generator, home, shops, the back room, the other place, the forest.
- `entity`: people, wizards, gangs, police, buyers, bosses, vehicles, projectiles.
- `client`: HUD, dialogue, menus, map, laptop, minigames, first-person hands and items.

The server owns all state: money, items, health, wanted level, prices, story progress. The client only sends what the player pressed, and the server checks it (distance, stock, money, cooldown). Make it single-player. On a shared world, a story belongs to the player who started it.

**The title screen** gets a PHYCE button that opens a full page: Story, Dealer, Sandbox, Trippy walk, Continue sandbox, Settings, Dev menu. Each mode opens its own world, made by the mod, called "PHYCE Story", "PHYCE Dealer", "PHYCE Sandbox" and "PHYCE Walk". **Money, items and progress are separate in each mode** and never cross over.

In these worlds: adventure mode, no block breaking by hand, no natural mobs, no hunger, no phantoms, no vanilla HUD. Health is 100 HP shown as a bar (5 HP = 1 vanilla health point). It refills at 14 HP a second after 5 seconds without being hurt. One full day takes 24 real minutes in Sandbox and Dealer Mode. In Story Mode the hour is fixed by the chapter.

## 7. The city

Use PHYCE’s coordinates as they are: x and z are the same in Minecraft (north is −z, east is +x) and 1 metre is 1 block. Streets are at one height; call it Y = 64.

- The island runs from −850 to 850 on both axes. Outside it is sea.
- Street centre lines are at every x and every z of the form 50 + 100k. Each street is 19 blocks from kerb to kerb with a yellow double line. City blocks between them are 81 × 81, with a pavement around the edge and buildings behind it. Their centres are at multiples of 100.
- **Central park** covers x −40 to 40, z −40 to 140. It swallows the piece of street at z = 50 between x −50 and 50. Trees, paths, benches, lamps, a fountain plaza at (0, −76).
- Districts by block index (i = x/100, j = z/100, rounded; far = the larger of |i| and |j|). Up to 4: downtown within 2.2 of (0, 0.5), "the yards" (warehouses, containers) where i ≤ −3 and j ≥ 1, midtown within 3.6, and "the rows" (brick terraces) for the rest. For 5 and 6: the neon strip where j ≤ −5, suburbs where j ≥ 5, harbor where i ≥ 5, and flats for the rest. Beyond 6: beach where j ≤ −7, farmland where j ≥ 7, harbor where i ≥ 7, airfield for the rest.

Write a chunk generator that builds this from code, the same every time, from a small set of building templates per district (8 or more each for downtown, midtown and the rows). Ground floors on the main streets are shopfronts with lit windows and awnings. Shops line the edge of each block, about 34 blocks from the block’s centre. Detail matters most between −300 and 340 on both axes, at the yards and at Sallow Farms. Everywhere else can be simpler but must not look broken. Street lamps light up at night, and windows glow.

**Places that must exist exactly here (x, z):**

| Place | Where |
|---|---|
| Marsh Flowers, the shop door | (−162.6, −74), on the west side of the street, facing east. Dark green front `#24483c`, sign "Marsh Flowers" in cream, shutter half down, five steel buckets of flowers |
| Wren / Mr. Pell / Tamsin | (−109, −66) / (−81, 64) / (−136, 71) |
| Ozzie Lune / Bea / Grist | (32, −162) / (36, 171) / (−219, −162) |
| The Larks / Hollis / Professor Dove | (176, −62) / (164, 81) / (36, 219) |
| Mina / Arlo / Mrs. Quist | (−36, −232) / (232, −62) / (−236, 19) |
| Moss Street’s corner (Bus) | (−237, 63) |
| Nine Lanterns' corner (Cricket) | (163, −137) |
| Harbor Kings' corner (Two-Coat) | (263, 163) |
| The Violets' corner (Miss Pilar) | (−137, −237) |
| Sleeping out: Ferris, Old Nell, The Captain, Jonah, Birdie | (−120, −67), (−64, −100), (163, −84), (120, 67), (−65, 109) |
| Sleeping out: Moth Eddie, Gus, Sal, Peg, Dov | (209, 65), (−209, 35), (37, −192), (165, 168), (−163, −208) |
| Porchlight patches in the park (14) | (2, 1) (20, 100) (−36, 37) (10, 38) (−5, 85) (−12, 6) (31, 72) (−36, 79) (5, 29) (6, 84) (−23, 25) (32, 37) (−23, 112) (−2, 27) |
| The lock-up, in the yards | (−337, 237) |
| The switch-house, in the yards | (−363, 163) |
| The glasshouse, Sallow Farms | (27, 712) |

Each buyer stands on the pavement in front of a shop. Each person sleeping out has a camp against a wall: cardboard, a sleeping bag, bags, a paper cup, and for Peg, Jonah and Sal a shopping cart.

**More places, used by the story and the sandbox.** Appendix D8 has every landmark, shop door and gang corner.

| Place | Where and what |
|---|---|
| Your house | red door with two plant pots at (63, 106), east side of the park. Section 13 |
| The tower | gold lift doors at (68, 0). The lift goes to a roof 188 blocks up, about 34 × 34, with a parapet. Bosses fight you there |
| Bandstand in the park | (−18, 75), floor 0.7 above the grass |
| Pond, benches, mushroom ring | in the park, near Mirrow |
| Car park | (58, −100), four levels, drivable |
| Gallery | (−100, 38), two floors with a mezzanine |
| Boardwalk, beach and big wheel | north. The wheel’s hub is at (0, 23, −705), radius 19, and it can turn |
| Neon Strip, Marrow Hills, harbor, Stunt Flats | (55, −545), (−45, 545), (545, 55), (−545, 155). Stunt Flats has ramps |
| Airfield | west: a runway along x = −800 from z = 440 to −400, with parked planes |
| Sallow Farms | south, round (45, 745): fields, barns, the glasshouse |
| Alleys | between buildings, with bins. 12 dealers stand there by barrel fires |

Entering a shop, home or the back room is a door, a short fade and a room built out of sight.

## 8. The player, screen, menus and saves

**Moving:** walk, sprint, walk slowly, jump, lean left and right (Q and E on foot), look behind (C), first or third person (V). Step up kerbs and stairs. Being hit by a car knocks you over (slow) or kills you (fast).

**Keys** are in Appendix D11, all rebindable. The important ones: F use, talk, enter; Tab inventory and dev menu; `` ` `` hallucination editor; M map; K laptop (Dealer Mode); B garage; 1 to 9 and the wheel for item slots, the same number again puts the item away; N normal vision; X random effects; T quick effect bar; `[` `]` weaker or stronger; `,` `.` previous and next preset; R reload; Y fire mode, next flower or cart heat; L lights; H horn or siren; G manual gears; P music; U hide the interface. While this mod’s world is open, its keys win over vanilla ones.

**On screen:**
- Top left: money, what you carry (Dealer Mode), the current goal with its marker in the world and on the map.
- Bottom left: a round map that turns with you, with the area’s name and the present effect ("Normal vision", "Blue Dream").
- Bottom middle: nine item slots. Bottom right: ammunition and fire mode, or speed and gear.
- Top right: up to five wanted stars, blinking while the police search. Top middle: only boss bars, countdowns and big events.
- Right: short messages that fade. Bottom: captions for things nobody is seen to say. Settings choose all messages, only important ones, or none.
- Dialogue: the speaker’s name, one line at a time, a key to go on, buttons and number keys for choices, Esc skips a line. The camera turns gently to the speaker.
- Chapter title card at the start of a chapter, ending card at the end.

**Inventory:** 81 cells, nine of them on screen. Drag to move, drag out of the window to drop. Click a gun to fit parts, a yart to change its cart and look. The Tab menu has two halves: Inventory and Dev menu.

**Map:** the whole city with names, shops, gangs' colored turf, dealers, buyers, home. Drag, zoom, click for a waypoint. The route follows the streets, shows on both maps with the next turn, and redraws as you move.

**Look of the menus:** night `#130a1a`, panel `#1d1227`, raised `#2d1e3a`, lines `#453253`, text `#f8f1fc`, quiet text `#b9a8c8`, yellow `#ffc629` for the main button, orange `#ff6a2b`, teal `#2fd3c2`, pink `#ff5597`, red `#ff4d55`. Wide bold headings, no clutter, short words. Usable with the keyboard, readable at GUI scales 2, 3 and 4.

**Dying:** the screen goes solid black at once, with no text and no transition, then fades in as you wake. In a story you are back at the start of the step.

**Saves:** autosave everywhere, several named saves for the sandbox, the story and Dealer Mode save at every step. Damaged saves must never crash the game: check every value when loading.

## 9. Items, guns and fighting

All items are in Appendix D1 and D2. Every one must exist, have its own model in the hand and on the ground, a picture in the inventory, and work.

**Guns (22).** First-person hands hold them properly, with a hip pose and an aimed pose that lines up the real sights. Scopes can be looked through. Each has recoil you can learn, settling, sway, muzzle flash, tracers, casings, a reload animation, its own sound, and fire modes (Y). Shots go through thin walls, car doors and bodies by the "Through" value. Special ones: rocket launcher, grenade launcher, stun gun, minigun (spins up), flamethrower, crossbow (silent), rail gun (goes through people and cars), and **Chow Chow Mein**: an open noodle box in one hand and chopsticks in the other. Hold left mouse to flick noodles that arc and stick to people, cars and walls. Hold right mouse to wind up one big ball (full after 1.1 seconds, damage 25 to 120, costs up to 9 of 60), then click to throw it: it bursts and knocks over whoever is close. Anyone who walks over noodles on the floor may slip. R throws the empty box over your shoulder and opens a new one. You can shoot out of cars.

**Parts** (Appendix D1): sights, muzzles, foregrip, lasers and lights, magazines, and for the pistol also a closed red dot, a compensator, a weapon light, a 50-round drum, a gold trigger and a switch that makes it fully automatic.

**Close combat:** punches, bat, knife, machete. Grenades and molotovs with a throwing arc. Fire burns the ground for a while and hurts whoever stands in it.

**How people react to being hit.** This matters more than how it looks:
- A leg shot trips them or leaves a limp. Two bad legs leave them crawling.
- An arm shot can make them drop the gun and spoils their aim.
- A gut shot doubles them over and may bleed out. A head shot usually ends it.
- Some stagger a few steps before they fall. They fall as jointed bodies: at least head, trunk, upper and lower arms and legs, moving with physics and lying where they land.
- Armor, bosses and the "Reactions to being shot" setting change all this. At 0 it is off.

**Blood and gore** has the settings and presets of Appendix D11, from None to Ridiculous, plus Paint. It covers amount, spray, stains on ground and walls, pools that spread and dry, drips down walls, footprints and tyre tracks, stained clothes, limbs that can come off, blood on the camera. Every part can be switched off. In the "None" preset nothing of it shows.

**Explosions:** fireball, smoke, rubble, shock wave and camera shake, each with a slider. They never destroy the city’s blocks.

## 10. People, wizards, gangs and police

**People in the street:** a crowd with different bodies, clothes and habits: walking, jogging, smoking, dancing along, waiting at crossings, sitting in cars. They step aside, run from gunfire, call the police, and wake up from being knocked over. Punch one and there is a 10% chance they fight back. Aim at one and most raise their hands or run, 8% rush you. With their hands up, F takes what they have. With empty hands, F talks to them.

**Wizards:** five robed people with staffs, on random corners, more than 85 blocks apart. F gets you a few free things to smoke or take. Then that wizard rests and drifts off to another corner. They can’t be hurt: they leave in a puff of smoke.

**Gangs (4)** hold a corner each (Appendix D8). They stand about, talk and smoke, and leave you alone until you hurt one or hold a gun on them. Then the whole crew comes. Fists are answered with fists, bats and knives. A gun, or enough time, brings out theirs. Beaten crews drop weapons and money, and come back later.

**Police.** Crimes count when an officer sees them, or when a passer-by gets a phone call through. Trouble adds up; the stars start at totals of 1, 3, 7, 14 and 26. Gunfire adds 0.4, assault 0.7, a shooting 1.4, a killing 2, running someone over 1.2, taking a car 0.8, dealing 0.4, an explosion 2.5, hurting an officer 2, killing one 4, shooting down the helicopter 9.

| Stars | What comes |
|---|---|
| 1 | One car. Officers try to arrest you, and shoot only if you hold a weapon |
| 2 | More cars, and they shoot |
| 3 | Shotguns, ramming and roadblocks |
| 4 | Response vans with armored officers, and a helicopter with a searchlight |
| 5 | Everything, with rifles |

Get out of sight and the stars blink while they search the blue circle on the map. Stay hidden (14, 20, 28, 38 or 50 seconds for one to five stars) and they give up. Stand still next to an officer and you are "Busted": you wake outside the station without your ammunition. Police cars really drive: they chase, box you in, and crash.

## 11. Vehicles

All 42 are in Appendix D6: cars, vans, trucks, a bus, emergency vehicles, two motorbikes and six hyper cars. Hyper cars never appear in traffic or the garage, only in the dev menu.

- **Driving:** engine, gears (automatic or manual), grip, weight and springs that make a bus feel like a bus and a buggy like a buggy. Handbrake, drifting, nitro if fitted, jumps, rolling over, R to flip upright. Let speeds feel fast: cap ordinary cars at about 35 blocks a second and hyper cars at about 60, in proportion to the table.
- **Inside:** the player sits in the driver’s seat with hands on the wheel or handlebars, in every vehicle, in first and third person. Every car has its own interior, with working dials, mirrors and a steering wheel that turns. They are in the models of section 27. **Getting in and out is instant, with no animation.**
- **Motorbikes** turn because they lean. Steer and the bike rolls into the corner, faster when slow than when fast; let go and it stands up. Braking in a corner stands it up and runs it wide, too much throttle lets the tail step out, Space slides it. Ctrl + W is a wheelie, Ctrl + S lifts the back wheel under braking, W and S tip the nose in the air. Hitting something throws you off.
- **Crash damage:** cars bend and break. Give each body at least front, rear, left, right and roof, with several stages of dents that depend on where and how hard it was hit. Hood, doors, bumpers, mirrors, glass and wheels can come off as loose pieces. The engine loses power, smokes, burns and explodes. All crash settings and presets of Appendix D6 change this for real.
- **Traffic** keeps to lanes and lights, has drivers and sometimes passengers, and stops, swerves or panics. Shoot the driver and the car rolls to a stop. Stop beside a car and press F to take it.
- **Garage (B):** 36 vehicles, any color. **Tuning:** the sliders and setups of Appendix D6.
- Load the city ahead of the car so that driving never outruns it. Vehicles must never get stuck on a kerb.

## 12. The hallucination engine

This is the heart of PHYCE. **66 effects**, all listed in Appendix D9, each adjustable (strength, speed, scale, frequency, direction, wander, style, blend, seed, two colors, palette) and all stackable. If `reference/source/trip/effects.js` is there, it has the original shader code of every effect: port it.

How to build it:
- One effect list as data, one shader builder, so adding an effect is adding one entry.
- `screen` effects: a post-processing chain.
- `surface` effects: painted on the world in the same chain, using depth to find the world position and normal, so patterns stick to walls and roads instead of sliding with the camera.
- `time` effects: keep the last few frames.
- `world` effects bend geometry: move vertices in the terrain and entity shaders. The player still walks on the real ground.
- If my pack has a renderer mod such as Sodium or Iris, make it work with that one. If bending the world is impossible there, do the nearest thing on screen and note it in `DIFFERENCES.md`.
- Only effects in use may cost frame time.

The present picture is the mix of three layers: what the player set in the editor, what substances are doing, and what the mode wants (story, Trippy Walks). Everything fades in and out smoothly.

**Editor (`` ` ``):** all effects in seven groups with sliders, search, on and off, presets, save your own preset, randomize, overall strength ("dose"), copy and paste a preset as text. It docks beside the running city.

**Presets** (Appendix D9), next and previous with `.` and `,`.

**Substances and strains** (Appendix D3 and D4) drive the same engine, plus the body: sway, heavy eyelids, slowed or quickened time, heartbeat, running speed, jump height, healing, damage taken, pay, quieter steps, seeing people through walls, and so on. The numbers are in the tables. Opioids add up; past the limit you stop breathing and die unless you use naloxone in time.

**Sound** follows it too: reverb, echo, pitch drift, filter, flanger and stereo swirl.

**N** ends everything at once, in every mode.

## 13. Home, rolling, the bong and yarts

**Home** is the same place in Story Mode and Sandbox: one room, 7.4 × 5.8 and 2.75 high (make it 8 × 6 × 3 in blocks), behind the red door at (63, 106). It has a couch facing a television on a crate, a coffee table with a rolling tray and a bong on it, a rug, speakers, a lava lamp, shelves, records, a window with half-shut blinds, and three posters that are simple pictures I can swap by changing a file. Measured from the middle of the room: entrance (−2.7, 0.9), couch (0.25, −1.62), the hidden door (−3.55, −1.5).

- F on the couch sits you down.
- **Smoke stays in the room** and builds up as haze. Past 30% it gets you high by itself.
- **Company:** the higher you are, the more people nobody else can see are in the room: standing in corners, floating, dancing, talking on the couch, robed or wearing your face, and eyes on the walls. They fade in and out and come closer with a stronger high.
- The television shows static, faces, and now and then a word.

**The rolling table.** Press F at the coffee table. A custom screen seen from above, everything done with the mouse, every step graded: Break it up → Grind → Roll the filter → Lay the paper → Set the filter → Fill → Shape it → Tuck → Lick → Seal → Pack → Twist. Choose the flower (18 strains) and the paper (Classic, King size, Blunt wrap). The scoring is in section 20. The result burns evenly or badly and lasts longer or shorter by its grade, and **keeps its strain**. Y with a joint in your hand chooses which flower to light next.

**The bong.** On the same table, to the right: Fill it → Ice → Grind → Load → Tamp → Seat the bowl → Light → Draw → Pull the bowl → Clear it → Hold → Breathe out. Strike the lighter (the second click lights it), then hold to pull **with the flame on the bowl until it glows. Then move the flame away: it keeps burning by itself while you pull.** Left on too long, the flame scorches it. Water, packing and the glow all change how fast it draws. Let go when the glass is milky, drag the bowl out by its handle and keep holding to clear the glass in one breath, because smoke left standing goes stale. The water bubbles, the glass turns milky, quick clicks at the end blow rings. Too much smoke, too little water, a scorched bowl or holding too long makes you cough. Bowl sizes; a party bowl is good for about three hits. Graded parts and their weight: water 1, ice 0.5, grind 0.9, load 0.8, packing 0.6, milk 1.6, clearing 1.4, flame 0.9, hold 1. Advice lines: "Fill it until the stem is covered, no higher." "Two or three cubes make it smoother." "Stop grinding while it is still fluffy." "Fill the bowl level with the rim." "Two to four light presses. It still has to breathe." "Let go when the glass turns white, before it goes stale." "Pull the bowl and clear it in one go. Smoke left standing goes stale." "Take the lighter away once the bowl glows. It keeps burning by itself." "Two to five seconds is enough."

**Yarts.** A yart is a cart of a strain screwed into a battery. Two batteries: a box with a screen and a slim pen. Click for a pull, **R** fits the next cart, **Y** changes the heat (Appendix D5). The screen shows volts, pulls and oil left. In the inventory you swap carts, move a cart between batteries, and pick the shell, mouthpiece and heat. A part-used cart keeps its oil. Hold a cart and press F on somebody to sell it: strains fetch different prices, part-used ones less, some people say no, and it is a crime if the police see.

**Smoking and eating** are shown in the hand: lighting, drawing, ash, smoke from the mouth, balloons, bottles, pills. Passers-by smoke too.

## 14. Shops, money, jobs and food

Money starts at $60 in the sandbox. All stock and prices are in Appendix D7.

- **Corner stores (green), liquor stores (red) and Chinese food places (orange)** can be walked into: one room each with shelves, a counter and a person behind it. Buy at the counter, or point a gun at the clerk and empty the till ($55 to $150, one star, and they remember you for four minutes).
- **Chinese food** comes in folded white paper cartons with a wire handle. Hold one, click to open the flaps, then click for each bite, with chopsticks. Five bites. The box you see empties as you eat.
- **Alley dealers:** 12, with names, by barrel fires, each with their own stock.
- **Deliveries** from a counter: a bag to a door 180 to 640 blocks away. It pays 12 + 0.055 a block and up to 80% more if you are quick.
- Robberies and gang fights pay too. Study pills double everything you earn, Acapulco Gold gives half as much again.

What people say:
Clerks: “Find everything all right?” / “That machine’s been broken since spring.” / “We’re out of the other kind.” / “You need a bag?” / “Read it, you buy it.” After a robbery: “Out. I remember you. Out!”
The cook: “Five minutes. It’s always five minutes.” / “Chopsticks are in the bag. Napkins too. Use them.” / “Eat it hot. It knows when you don’t.” / “The orange one? Good choice.”
Dealers: “You looking, or you lost?” / “Keep your voice down.” / “I got what the wizards won’t touch.” / “You police? You have to say if you’re police.” / “Nobody gets this stuff. Nobody.” / “Cash. I don’t do favors.”
Wizards with nothing left: “Patience. My sleeves are empty.” / “The moon must turn first. Find another of my kind.” / “You again? Go and look at something slowly.”

## 15. Sandbox: the dev menu and garage

Start on foot by the park with empty pockets and $60. No goals. Everything in the city works.

**Two ways to get things.** The dev menu below, and Minecraft’s own creative inventory with every item of the mod in it (section 26). Both must be complete.

**Dev menu** (Tab, then "Dev menu"), docked at the left side while the city keeps running, just under half the screen wide: a column of page names, then the page. `reference/pictures/51` to `62` show every page. The mouse works in the menu, and W A S D still move you. It has twelve pages. Every control below must exist, must do what it says at once, and starts at the value in Appendix D11 or D6. Numbers in brackets are the lowest and highest value of a slider.

**1. Items.** A picture of every one of the 75 items, in three groups: "Guns", "Close combat and thrown", "Smokes, substances and gear". Click to get one. Under each: "Click to add", then how many you have, or the spare rounds. Buttons: "Give me everything", "Open inventory".

**2. Cheats.**
- One tap: Bullet time (game speed 0.3), Low gravity (gravity 0.22, jump 1.6), Super speed (running 3, jump 2.5), Big heads (2.6), Kung fu (super punch, jump 2.4, game speed 0.75). Pressing one again switches it off.
- Buttons: Heal me, $500, Clear my wanted level, Turn off every cheat, and **Creative mode**, which is new: it switches Minecraft’s creative mode on and off in this world.
- You: Can’t be hurt. Fly through walls (jump goes up, walk slowly goes down). Heal on every kill. Running speed (0.25 to 8). Jump height (0.5 to 8).
- Fighting: One-hit kills. Super punch (sends people and cars flying). Rapid fire (every gun three times faster). Endless ammo. Never reload. Explosive bullets.
- In a vehicle: Hover drive (hold jump to lift off, then steer and accelerate as usual). Force field (throws traffic out of your way). Endless nitro. My car can’t be damaged.
- World: Reckless traffic. Gravity (−0.2 to 3). Game speed (0.05 to 3).

**3. Go to.** Every landmark of Appendix D8, "Top of the tower" (188 up), "My waypoint", "Open the map".

**4. Gun feel.** Realistic (all 1), Arcade (recoil 0.35, kick 0.6, spread 0.6, sway 0.2), Brutal (recoil 1.9, kick 1.5, spread 1.4, sway 1.8, recovery 0.6). Sliders: Recoil, Recovery, Kick, Bullet spread, Scope sway. The parts for the gun in your hand, fitted at once and seen on the gun.

**5. Spawn vehicles.** All 42, each with its picture. "Hyper cars, only from here" first, then "Everything else". Paint swatches and any color. Where: Drive it, In front of me, From the sky. How many (1 to 12). The vehicle you’re in: Repair, Flip upright, Launch it, Blow it up, Color-changing paint. Everyone else: Stop all traffic, Repair every car, Remove what I spawned.

**6. Tune my car.** Power, Gearing, Weight, Driven wheels (Standard, Front, Rear, All), Nitro, Grip, Downforce, Brakes, Brake balance, Driver aids, Spring stiffness, Dampers, Ride height, Steering lock, Paint, wheels (Standard, Multi-spoke, Five-spoke, Rugged steel, Forged mesh, Truck), underglow (none, pink, cyan, violet, green, orange), and the ready-made setups. Ranges and setups are in Appendix D6. With no car: "Sit in the vehicle you want to work on, or spawn one."

**7. Crashes.** "Cars bend and break", the presets, Softness, Strength, Springiness, Dent size, Fragility, Cabin weakness, Creasing, Shove, Injury, Sparks. What can break: Glass cracks and shatters; Doors, hood and bumpers tear off; Wheels break off; Engine loses power; Wrecks catch fire and explode. Explosions: Size (0.4 to 3), Rubble (0 to 3), Smoke (0 to 2), Camera shake (0 to 2), Shock wave, "Set one off ahead of me".

**8. People.** Chance they fight back (0 to 100%, starts at 10%, rolled each time you punch someone). Stand up to a gun (0 to 100%, starts at 8%). Everyone nearby attacks you. Reactions to being shot (0 is off, up to 2). Stay down. Head size (0.5 to 4). Freeze people. Bring 10 people here, Bring 30, Knock everyone over, Bring a wizard here, Go to a wizard, Calm everyone.

**9. Police and gangs.** Police on or off (off clears every officer, car and helicopter). Wanted level: none to five stars, set at once. Never wanted. Call a helicopter. Drive a patrol car. Gangs on or off. For each of the four: Bring here, Go there, Start a fight. Nobody shoots. Calm everyone.

**10. Blood and gore.** The presets, and every slider and switch of Appendix D11 under these names: Amount, Spray distance, Splat size, How much bodies bleed, How easily limbs come off, Stains last, a color of its own; Arms, legs and heads come off; Wounds and stained clothes; Chunks from explosions; Flowing liquid with Runniness and Time to dry; Footprints and tyre tracks; Pools under bodies; Splatter on walls and cars; Blood on the camera when you’re hurt. "Clean up the city".

**11. Substances.** For each one: Strength (0 to 200%), Length (0.1 to 4), "Feel it now" (full effect at once). "Clear my head".

**12. Visuals.** The six filters (pixel, VHS, night vision, thermal, comic, noir), Giant and tiny, Folding city, Floating objects, each with a strength slider. Wireframe. Time of day, the six kinds of weather, Field of view (40 to 120).

Crash, gore, gun feel and substance settings are saved. Cheats switch off when the game closes.

**Garage (B):** 36 vehicles in groups, in any color, seen from outside or from the driver’s seat. No hyper cars.

**Dev menu on the title page:** open or lock again every chapter of each story; skip the keypad; +$100, +$1,000 or empty the money of each mode; start a walk in any of the 19 woods, with "How strong it gets" (0.2 to 2); and ready-made sandbox starts: every weapon and $5,000; no way to be hurt; everyone against you; moon gravity; in any hyper car.

**In both stories** the dev menu, garage and hallucination editor are locked. Their keys bring up a keypad. The code is **7002**, and it stays open until you leave the story.

**Test it:** one test presses every button and moves every slider of all twelve pages in a running world, reads the result back from the game (health, stars, gravity, number of vehicles, head size and so on), and fails if nothing changed. A second test counts the controls against this section.

## 16. Trippy Walks

An endless forest at dusk, noon or midnight. A winding path, hills, and nothing to finish. It has its own world, "PHYCE Walk". You start on foot on the path, hands empty, in a random wood or the one chosen on the title page. The pockets hold 5 joints, 3 shrooms, 2 LSD tabs, 3 balloons and a bong. There is nothing dangerous here, no hunger, no end.

**The land.** Use these formulas, so that the ground, the plants, the creatures and the path agree. Distances are in blocks, and the path starts at z = 0 and runs towards −z:

- Height of the ground: `1.7·sin(0.031x + 1.7)·cos(0.027z) + 0.55·sin(0.083x + 0.061z) + 0.18·sin(0.31x)·sin(0.27z)`. Build it smooth, with slabs or a ground mesh, not in full-block steps.
- Middle of the path at z: `x = 15·sin(0.021z) + 8·sin(0.047z + 1.3)`. The path is trodden earth about 3.4 wide, with a soft edge that glows here and there in the wood’s glow color.

**19 woods** in Appendix D10, each 230 blocks long. The first is random, then every third one in the list, round and round, so all 19 come by before one repeats. At a border the two woods mix over about 50 blocks. Hour, sky tint, fog, ground color and glow slide from one to the next over some 10 to 20 seconds and never jump. The wood’s name appears when you enter it. Its own line comes about 9 seconds later. After that, one of the lines in Appendix D10 every 38 to 68 seconds.

**The plants.** The land is divided into cells of 22 × 22 blocks. "Plants a cell" says how many stand in each, and the numbers under "What grows" are the odds. Position, kind, size and turn come from a hash of the cell, so **the same place always grows the same trees**. Nothing grows within 2.7 blocks of the middle of the path (4.6 under the ribs). Plants reach 130 blocks in every direction, also behind you and off the path. Size factor: small ones are common, giants are rare, up to about 3 times. Doors, and the eyes on eye trees, turn towards the path. In The Ribs an arch of giant ribs stands over the path every 7 blocks. Everything you can bump into is solid: you slide round it.

Every kind has a finished model in `meshes/wood/` (section 27): oak, birch, pine, shroomA, shroomB, shroomC, crystal, curl, lamp, door, eye with its eyeball, moon, coral, book, hand, paper, clock, candle, hive, brolly, organ, lolly, cane, rib. Use them. What glows, glows at night.

**The forest floor:** thick swaying grass, ferns, and little glowing caps, all round you with no visible edge, in the wood’s ground color. 150 fireflies within 20 blocks, drifting and blinking.

**The hallucination never holds still.** Five voices, listed in Appendix D10. Each voice always plays one of its effects, never one that another voice is playing. It lasts 26 to 60 seconds, rises for 9 and fades for 9. Its top strength is 65% to 100% of the listed value. Speed 0.35 to 1.05, scale 0.7 to 2, frequency 0.7 to 1.6, any direction, wander up to 0.6, any palette but the first. So five effects are always blending, and no two minutes look the same. What you take from your pockets is added on top. World effects bend the plants, the creatures and the ground too, not only blocks.

**Something happens every 13 to 26 seconds**, never the same twice running:

| What | How |
|---|---|
| The stag | A stag made of light steps out of the trees, walks beside you a few blocks ahead for half a minute, shedding sparks, then runs off. `meshes/wood/stag`, four legs that swing |
| The whale | A whale 36 blocks long swims across, 19 blocks up, slowly rolling, with one low note. `meshes/wood/whale` |
| Jellyfish | 18 of them rise from the ground, pulse and drift upwards for 46 seconds. `meshes/wood/jelly` |
| The procession | Six robed walkers with staffs come down the path in two files and pass you without a word |
| The giant | A person 7 to 12 blocks tall crosses the path in the distance |
| The dance | Seven people dance in a ring beside the path for 26 seconds |
| The twin | Somebody who looks like you walks ahead on the path. After 22 seconds they slow down, turn round and look at you, and are gone |
| Peeking | Up to seven people lean out from behind trees and watch |
| Eyes | Eyes open on the trunks all around, look at you, blink, and close |

People fade in and out and are tinted. The other modes' "company" uses the same figures.

**Walking.** 2.9 blocks a second, 6.4 sprinting, 1.3 slowly. **F: "Let your legs do it"** walks you along the path at 2.1 and gently turns your view with it; touch any movement key, or F again ("Take over walking"), to stop. `[` and `]` make the whole hallucination weaker or stronger (0 to 1.5 in steps of 0.1), `` ` `` opens the editor, `X` throws in random effects, N is normal vision: then only the forest is left, until you press N again.

**Test it:** walk 1,200 blocks with the legs doing it, and check that five or more woods came by, their names appeared, at least 300 plants stood within sight all the way, all nine events can be started and end by themselves, five effects were always playing, N cleared the picture, and coming back to the start shows the same trees. Take a picture of every wood at its own hour, and of every event. Look at them.

## 17. The story engine, for both stories

Each chapter has a title, an "about" line, a start hour, weather, money, a kit, and steps. **A step is the save point:** progress, money and items are saved when a step starts, and dying, quitting or failing returns you to its start.

The original scripts in Appendix A and B are JavaScript. Read them as a screenplay with exact stage directions. Code that builds 3D models (`G.box`, `G.tube`, `new Geo()`) you replace with blocks, models and entities. The rest means:

| In the script | Meaning |
|---|---|
| `say(who, text, choices)` | One line of dialogue. With choices it gives back 0 or 1 |
| `lines(who, …)` | Several lines. `[name, text]` is spoken by somebody else |
| `call(who, …)` | The same, by phone. Waits until the player’s hands are free |
| `whisper(text, s)` / `emit('caption', …)` / `emit('toast', …)` | Caption nobody speaks / caption / short message |
| `goal(text, place)` | The goal and its marker. `null` clears it. A function means the text updates live |
| `until(test)`, `wait(s)` | Wait for something, or for seconds |
| `use(place, text, r)` | Wait until the player stands within r blocks and presses F on this prompt |
| `reach(count, n, text)` | Wait until a running count has gone up by n since the step began. Counts: `sold`, `earned`, `porch`, `picked`, `rolled`, `hush`, `taken`, `street` |
| `squad(place, n, {arms, hp, acc, r})` | n enemies in a ring of radius r (defaults: 95 HP, accuracy 0.32, radius 11) |
| `beat(s, list, text)` | Goal "text: N left" until they are all down |
| `corner(s, i, who, lines)` | Go to gang i’s corner, beat them, hire that person, talk to them, reputation +8 |
| `order(who, product, n, quiet, hold)` | A buyer wants n of something. `hold` means it never lapses |
| `person` / `visitor` | Somebody standing in the city / in the back room |
| `black(fn)` | Do something behind a quick fade |
| `clock = {left, over}` | Countdown on screen, and what happens at zero |
| `retry(text)` | Start this step again, with a message, at no cost |
| `quiet` | No random orders, moths or raids now |
| `locked` | You can’t leave the room; this is the reason shown |
| `lit` / `out` | Porchlights show by day too / the power is off |
| `arm([weapon, ammo], …)` | Make sure the player has at least this |
| `pay(n, why)` | Money in or out, with a message "+$60, from behind a photograph" |
| `police.raise(heat, stars)` | At least this many stars |
| `front(x, z)` | The nearest free shopfront pavement to this point |
| `flags`, `st.…`, `after` | Saved state |
| `meet(goal)` | Walk to Mirrow and press F |
| `couch(s, …)` | Wait until the player sits on the couch |
| `place(…)`, `go(at, …)` | Where a step starts: `'room'` home, `'door'` outside home, `'between'` the other place, `'forest'` the woods, `'roof'` the tower, `'sky'` falling from 2,350 up, `[x, z, yaw]` a street, `null` where you are |
| `pin = 'lsd'` | Holds this substance at full strength until cleared |
| `walls(s, n, t)` | n eyes open on the walls |
| `ghost`, `figure` | Somebody who isn’t there. `solid` is how see-through, `h` how tall (1 is a person, 145 is a giant) |
| `eye(…, {hp})`, `mark(…, r, hp)` | Something you can shoot: a floating eye, or an invisible target that follows a figure |
| `barrage` / `fire(from, {n, speed, r, spread, dmg, lead})` | n slow glowing shots fanned out, that hurt on touch and can be dodged |
| `boss = {name, hp}` | The bar at the top |
| `gore.force = 'paint'` | Paint instead of blood in this scene |
| `kit`, `need`, `gift`, `stock`, `more`, `topUp` | What the player is given, and ammunition that never runs dry for good |
| `card = {title, end}` | Ending card |

Goals are never vague: the marker always points somewhere useful. Finished chapters can be replayed. Locked ones can’t be started, except through the dev menu on the title page.

## 18. Story Mode: all 29 chapters

You have five dollars. A man in the park has one tab of LSD, and your couch is across the street. After chapter 2 his bag is open: everything in it costs $5, and gang members carry $5 each.

**People:** Mirrow, a wizard in the park at (2.5, 60), who is you, a long time from now; the Host, who has your face and sits on a throne in the other place; You, in the other coat; Juno, your neighbor; the Surveyor, the Night Clerk, the Archivist, the Landlord, the Conductor, Madame Violet, the Broker.

**The other place** ("between"): a round checkered island 88 across in empty space, under a purple sky, with giant glowing mushrooms, doors to nowhere, stairs that turn over, and a lit throne at its north end, 16 from the middle.

A map to Appendix A, which always wins if the two differ. HP are boss health.

| # | Chapter | What the player does |
|---|---|---|
| 1 | First Tab | Buy the tab with your $5, take it, walk home, sit on the couch. The room fills with company. The Host: “You’re in my seat.” |
| 2 | Nothing Left | Mirrow gives a pistol and a machete. Take out Nine Lanterns, then three more come. Pick one of four gifts; the bag opens |
| 3 | Hotbox | Buy two things, fill the room with smoke to 80%, open the door that isn’t there, close the four eyes in the other place, speak to the Host |
| 4 | The Man in Your Coat | Follow yourself through the park, then fight 3, 4 and 6 copies of yourself in paint |
| 5 | House Calls | Three parcels in Mirrow’s purple car. The second sets the police on you. The third address is yours |
| 6 | Blue | Juno has overdosed on your steps. 95 seconds: run to Mirrow, bring naloxone, save her. Burn the Harbor Kings’ crate and beat the crew |
| 7 | Double Time | Study pills, three timed deliveries, a painted door, buy thread for $90 |
| 8 | Low Tide | The big wheel: shoot 10 eyes (95 HP each) as it turns faster. **The Barker**, 1500 HP: dashes, fans of 7 shots |
| 9 | White Lines | Drive through 14 rings on the runway (22 s, +4.2 s each), go off the paper, fall through 11 hoops |
| 10 | Scarecrow Season | Nine scarecrows (110 HP) that move only when you look away. Then a tenth: **The Long Field**, 1700 HP. Fire works |
| 11 | Bottled | The liquor store: three bottles, pick the right one. Then four waves of sketches (4, 5, 6, 7), in paint |
| 12 | The Surveyor | A giant round the tower. Break his pencil, ruler and eye-piece (900 HP each), jump the ruled lines of light, then his heart (2600) |
| 13 | Lost Property | The desk at three in the morning. Find four wandering things by ear in 330 s while claims men come (4, 5, 6) |
| 14 | The Night Bus | Drive the bus, stop at five stops in time. **The Inspector:** keep above 8 blocks a second for 38 s |
| 15 | Gravity’s Night Off | Low gravity. Climb 17 floating pieces of furniture to a cabinet in the sky. **D to F:** shoot into the open drawer, four of them, 330 HP each |
| 16 | Strict Time | **The Metronome**, 3000 HP: shots on the beat (within 0.13 s) hurt 2.2 times more. Jump the rings. Tempo 0.68, 0.56, 0.46 s |
| 17 | The Archivist | 3400 HP, three phases: she files your guns in eyes you must shoot to get them back, stamps the ground, brings back a scarecrow and a barker (420 HP each). A choice at the end |
| 18 | The Choir | Smoke the DMT. Shut 8 small eyes (75 HP each), then the big one (950). A choice: “I know the way.” or “Come with me.” |
| 19 | Eight Tickets | Take out The Violets, take the ticket book |
| 20 | The Lamplighter | 1500 HP, only hurt in the light: shoot six lamps to light them for 17 s |
| 21 | The Conductor | 20 rings of light by car (34 s, +6.5 s each), then run him down five times |
| 22 | Moth Season | Follow the stag through the forest. **The Moth in the Coat**, 2300 HP: circles, dives, and below half sends small ones |
| 23 | The Long Way Down | Fall from 2,350 up through 16 doors. You need 10 |
| 24 | Count the Doors | Your own room, over and over. Nothing wrong: red door. Anything wrong: the other one. Six in a row. 13 different things can be wrong |
| 25 | Repossession | Blow up three vans, five men round each. Rocket launcher |
| 26 | Last Song | Hold the bandstand for 105 s with Juno. **Madame Violet**, 2100 HP, machine gun, calls helpers |
| 27 | Whoever Blinks | Seven of you in a ring. Shoot the one that isn’t copying you, six times. Then **Your Reflection**, 1500 HP |
| 28 | The Broker | A building stands up. Shoot his two eyes (1000 each), then the third (2000), jumping clock hands on the roof. Then the sun rises |
| 29 | Come Down | Mirrow takes off the hat. **Take him home** (ending “Home”) or **Take the hat** (ending “Same time tomorrow”) |

Every boss must be beatable without the trick being explained twice: the goal line says it, the boss shows it. Test each one with the kit the chapter gives.

## 19. Dealer Mode: the back room and laptop

The home of the whole mode: one room, 10 wide (x), 8 deep (z), 3 high, reached by the shop door through a short fade to black. Build it as a real room high above the city or out of sight. The door always teleports. Positions below are measured from the centre of the room.

| Thing | Offset (x, z) | What it does |
|---|---|---|
| Way in and out | (−4.5, 1.3), you appear at (−3.9, 1.3) | "Go outside" |
| Plant bench with 6 pots, along the north wall | first pot (−4.0, −3.2), then every 1.12 | Plant, water, feed, pinch, brush, cut |
| The old plant, under a white sheet, in the corner | (4.2, −3.1) | Nothing until act 17 |
| Long table, along the east wall | trimming (3.35, −0.9), rolling (3.35, 0.42), candy press (3.35, 1.75) | Minigames |
| Desk with laptop and telephone | (−3.5, 3.0) | "Open the laptop" |
| Cot | (0.6, 3.0) | Sleep |

Red brick walls north and east, plaster on the other two, stone floor, a round red, cream and green rug, beams with bunches of dried flowers, shelves of jars over the long table, string lights, a small stove, two green lamps over the table. Purple grow lamps appear over the bench once you own them. Your stock is laid out along the back of the long table and the piles grow and shrink with what you have. Plants show their growth in at least six stages, droop when dry, and have moths fluttering round them when moths have found them. Lit in purple and gold: warm and a bit magical, never grim.

- **Laptop (K, or the desk):** a dark green machine called "Marsh Flowers" with cash, money taken in all, number sold, what you are known as, and the clock. Pages: Today (rank bar, one tile per pot, a "Needs you" list), People (name, how much they like you, what they want and what it’s worth, where, a Mark button), Stock, Order (from Nadia), Corners (who, where, still to sell, to collect, Mark) and Street (people sleeping out).

Everything Dealer Mode sells is invented: Nightjar, Porchlights, Night rolls and Hush. Laptop colors: green `#1f4a3c` on `#f2f4ea`.

## 20. Dealer Mode: growing and making

Everything in this section is in Appendix C as code. Copy the formulas exactly.

- Look at a pot and press F: the prompt offers the one thing that pot needs, in this order: plant (or "Empty pot. No seeds left", which opens the Order page), cut when ripe, brush the moths off, water when below 72%, feed, pinch out the small shoots, otherwise "NN% grown. Leave it be". Actions take 1.1 to 1.9 seconds with a small animation. **Cutting is one press**, not a minigame.
- A watered plant takes 150 seconds. Water runs out in about 95 seconds. A dry plant nearly stops, and lowers its care. Better lamps ×1.5, plant food ×1.3, moths up to −45%.
- The very first seed is special: it grows 9 times as fast.
- Leaves from a plant: 4 (7 from the Old Lady) + round(care × 2) + 2 with Odile’s scissors + 2 if pinched. Pinching is possible from 35% to 85% grown.
- **Moths** start once Nadia is supplying you, every 110 to 240 seconds, on one random plant between 15% and 95% grown. They start at 30% and get worse over about 40 seconds until brushed off.
- **Sleeping on the cot:** to 8:00 at night, to 20:00 by day. Every pot gets 75 seconds of growth, buyers' waits drop by 90 seconds, your sellers get 160 seconds of selling, the police forget you, health is full.
- **Nobody is ever stuck:** with under $15 and no seeds, leaf, plants, goods or takings anywhere, two seeds turn up: "Two seeds, stuck to the bottom of a drawer".

### The three minigames

Built like the table in section 13: a custom screen drawn as a view down onto the table, played with the mouse: step names along the top, one sentence of help, a progress or gauge bar, "Leave the table" always there. Let the player go on early where the original does. At the end show the quality, the score of each part and one line of advice. `band(v, lo, hi, soft)` = 1 inside lo to hi, falling to 0 over `soft` on either side.

**Trimming** turns every cut leaf into a bag of Nightjar. Bag quality = 60% leaf quality + 40% your score.
Strip the stem (drag 8 leaves away; yanking tears, −0.13 each) → Clip (click 15 stray tips; hitting a flower head costs 8%) → Weigh (hold to sprinkle; the last pinch keeps falling; aim for 0.94 to 1.06, soft 0.3) → Fold the bag (drag the top down three times) → Seal (run the iron along the fold; too long in one spot burns). Weights: strip 1, clip 1.4, weigh 1.2, seal 1. Results: over 0.9 "Odile would nod", over 0.7 "Good clean bags", over 0.45 "They’ll do", else "Bags, technically".

**Rolling** (from act 5) turns 1 bag into 3 Night rolls. Quality = half the bag’s, half your score.
Break it up → Grind (5 to 9.5 turns, soft 4.5) → Roll the filter → Lay the paper → Set the filter → Fill (evenly) → Shape it (0.72 to 1.06, soft 0.55) → Tuck → Lick → Seal → Pack (3 to 6 taps, soft 4) → Twist (1.4 to 3.6 turns, soft 1.6). Weights: grind 1, filter 0.6, fill 1.6, tight 1.6, tuck 0.8, gum 0.8, seal 1.4, pack 0.6, twist 0.8. Results: "You could frame it", "Beautifully rolled", "They’ll burn", "They look nervous".

**The candy press** (from act 9) turns 1 sugar and 2 bags into 8 Hush. Quality = 45% the bags', 55% your score.
Pour the syrup (0.62 to 0.8, soft 0.35) → Stir (6 to 10 turns, soft 5; more turns it grainy) → Color (3 drops; a fourth costs 30%) → Press (pull the lever three times as a needle crosses the green) → Knock them out (click all 8). Weights: pour 1, stir 1.3, color 0.7, press 1.5. Results: "Like shop glass", "Good and round", "Mostly round", "Shapes".

New goods mix with old ones: the lot takes the average quality.

**Using your own goods** is allowed and only does game things for about three minutes, fading in and out: Nightjar and Night rolls give night vision, soft glowing edges and slight sway; Porchlights a warm glow and slow healing; Hush quiets the sound and darkens the edges. Give the effects a strength setting and an off switch for people who get motion sick.

## 21. Dealer Mode: selling, sellers and trouble

- **Known buyers** order one product at a time: `1 + floor(random × (1.4 + like/24))` pieces, what they like 70% of the time. Ordinary orders lapse after 270 seconds. Story orders wait forever. After a sale they wait 55 to 135 seconds.
- **Haggling:** walk up, press F, set a price each with a slider. It starts at the fair price (`worth`), and a hint reads A gift / Fair / Steep. They might walk / Too much / An insult. `verdict` decides. The third refusal sends them off for 150 seconds.
- A sale adds reputation `n × (0.5 + quality × 0.6)` and `round((quality − 0.4) × 12)` to how much they like you.
- **Strangers** (pale dots, from act 6) must be given a free taste first: like = round(8 + quality × 26), reputation +2.
- **Heat:** each piece sold adds 0.05, half at night, ×0.6 once you know Inspector Dell. It fades by 0.004 a second. Over 1, or if a police officer is within 26 blocks when you sell, you get one star and "Somebody called the police about you" or "The police saw that".
- **People sleeping out** always buy one of anything for what’s in their pocket (`pittance`). They start with $5 to $17 and find $2 to $7 every 75 seconds, up to $26. A sale adds 3 to how much they trust you, a gift 12. Every third gift to the same person, they name a buyer you don’t know yet. Write these people with dignity, as the script does.
- **Nadia’s prices** and everything else for sale are in Appendix C.

Spoken lines used all the time:
Accepted: “Pleasure.” / “Same time next week.” / “You’re a good kid.” / “I didn’t see you. You didn’t see me.” / “Oh, that’s the good one.” Above 85% quality: “Where have you been hiding this?” Below 40%: “It’ll have to do.”
Refused: “For that I could buy a hat.” / “Your grandmother would never.” / “Try again. Lower.” / “I’m tired, not stupid.”
Leaving: “Forget it. I’ll lie awake.” / “I know somebody else.” They don’t. / “Come back when you’ve calmed down.”
Sleeping out, sold: “Bless you. I mean that. I don’t mean it often.” / “That’s tonight sorted, then.” / “You didn’t see me smile.” / “I’ll sleep. I’ll actually sleep.” / Counts out the coins twice, so that you know it’s all there.
Sleeping out, given: “For nothing?”  A long look. “Nobody does nothing for nothing. Thank you.” / “I’ll remember that. I don’t remember much.” / “My mother would have liked you.”
Sleeping out, no money left: “That was the last of it. Come back tomorrow, I’ll have been lucky.” / “I’d only be buying it with buttons.”

### Your sellers, and trouble

Take a corner from its gang and one of your people sells there, also while you are elsewhere: one piece every `pace` seconds, always from their biggest pile, putting `round(worth × (1 − cut))` in the till. You hand them goods ("Give 5", "Give all") and collect the takings in person.

Once Cricket works for you, every 7 to 12 minutes a gang comes back to one corner. You have 150 seconds. Win: +$60, reputation +6. Too late: that seller’s goods and takings are gone. This never happens during a mission.

**Knocked out or arrested** in Dealer Mode costs 12% of your cash and 30% of the bags you carried. You wake in the back room at the start of the step. Nothing in the back room is ever lost. Failing a mission’s timer costs nothing and starts that step again.

## 22. Dealer Mode: all 20 acts

Your grandmother Odile has left you a flower shop with something else growing in the back. Mr. Sunday takes a fifth of everything sold on his corners.

A map to Appendix B, which always wins if the two differ.

| # | Act | What the player does | Unlocks |
|---|---|---|---|
| 1 | Marsh Flowers | Answer the telephone; plant, water, cut; trim. The door is locked until each is done | Selling |
| 2 | Three Names | Sell 4 to Wren, Mr. Pell and Tamsin; go back and plant | First regulars, $60, 3 seeds |
| 3 | A Fifth | Mr. Sunday knocks; bring him $250 outside the piano shop; Odile’s call | |
| 4 | Porchlights | Pick 4 in the park at night; beat 4 pickers; sell 4 | Porchlights |
| 5 | Papers | Roll a bag; take rolls to three people | Night rolls |
| 6 | The Hearse | Meet Nadia at (258, 158); drive the hearse home in 170 s with 2 stars; give 2 tastes | Ordering, lamps, third pot, strangers |
| 7 | The 14 | Earn $160; take Moss Street’s corner; stock Bus and collect $25 | Bus |
| 8 | Loose Change | Sell or give 3 to people sleeping out; beat two waves of grey jackets (4, then 5) at Old Nell’s; talk to her | 4 plant food, 3 seeds |
| 9 | Hush | Bring $120; fix the press; press a pan; deliver to Bea and Mina | The candy press |
| 10 | Somebody Who Can’t Sleep | Inspector Dell visits (choice); beat 6 at the lock-up; open the crate | Dell, the photograph |
| 11 | Broken Glass | Sell 8; clear two waves (5, then 6) from the shop; see the damage; Odile’s call | |
| 12 | Nine Lanterns | Take the second corner; earn $420 | Cricket |
| 13 | Copycat | Sell 5; burn three lettuce stalls by bike in 230 s; beat the Dayjar company (5) | |
| 14 | He’s Sent a Car | Drive home in 100 s past three roadblocks; beat 4 at the door; Dell’s call | |
| 15 | By Weight | Take Harbor Kings' corner; drive the white van home in 210 s with 3 stars | Two-Coat, 14 bags, $240 |
| 16 | Lights Out | 300 s: beat 6 at the switch-house, throw green, red, blue (a wrong one costs 12 HP and resets); hold the shop against 7 | |
| 17 | Under the Sheet | Odile comes in person; lift the sheet; plant, grow and cut the Old Lady’s cutting | Odile’s scissors |
| 18 | The Last Corner | Take The Violets' corner; stock all four corners | Miss Pilar |
| 19 | The Glasshouse | Sallow Farms at 23:00: beat 6, then Mr. Sunday, then the last choice | |
| 20 | Monday | Talk to Odile; the ending | Free play |

**Mr. Sunday’s fight:** 1500 HP, revolver, accuracy 0.44, a boss bar with his name. Every 3.2 seconds he throws three slow glowing bolts (8 damage each, dodgeable). Every 14 seconds he says a line and calls two helpers. The SMG never runs dry for good: if you have no ammunition for it, you get 120 rounds.

**The endings.** "Close the book": you show Emmett how to cut, nobody pays a fifth, +$400, everybody you know likes you 20 more, card **Open at Nine**. "Take the book": +$1500, reputation +10, card **Every Sunday**. Odile’s last words differ. Afterwards the city stays open for free play.

**Tone:** dry, kind, a little strange. Short sentences. The jokes are never at the expense of people with less. When you need a line that isn’t in the script (a prompt, an error), write it like that and list it in `DIFFERENCES.md`.

Playing a later act from the list first applies the `after` results of every act before it.

## 23. Graphics, sound and settings

- **Graphics presets:** Potato, Low, Medium, High, Ultra, Cinematic, Custom. Put every switch of the original (Appendix D11) on the page. Where Minecraft or a shader mod already has it, connect to that. Where it can’t exist, leave the switch out and note it in `DIFFERENCES.md`.
- **Comfort:** field of view, camera motion, look smoothing, flash limiter, event messages (all, important, none).
- **Sound:** separate volumes for the city, vehicles, steps and guns, and music. Engines, tyres, wind, rain, crowds, sirens that pass by, shop bells, heartbeats. Loud moments must never cut out other sounds: limit short sounds on their own.
- **Music:** slow generated chords by default, and a playlist: the player drops their own audio files (at least .ogg) into a folder, then plays, skips, shuffles and reorders them in the menu. The "Music" effect style follows the beat.
- **Weather:** clear, cloudy, overcast, fog, rain, downpour, with wet streets and puddles that shine.
- Every setting is saved. Dev cheats switch off when the game closes.

## 24. Order of work

Finish each milestone, test it, commit it, then start the next. After each one send me screenshots or a short note, and keep going without waiting, unless something in section 5 needs my answer.

Milestones 1 (set-up) and 2 (Story chapter 1 and Dealer act 1) are done. The new order puts Sandbox and Trippy Walks first:

3. **Art and items.** The mesh loader and renderer, all models and icons in, **every item registered, in the creative tabs, and doing something in any world** (sections 26 and 27). Swap the plain art of milestone 2 for the new.
4. **The hallucination engine:** all 66 effects, editor, presets, substances, strains, N, flash limiter.
5. **Trippy Walks:** all 19 woods, the five voices, all nine events. Playable from the title page.
6. **The city:** generator, districts, landmarks, shopfronts, day and night, weather, map and waypoints.
7. **Player and interface:** HUD, inventory, menus, saves, settings, title page. The Sandbox opens from here on.
8. **Fighting:** all guns and parts, close combat, reactions, gore, explosions.
9. **People:** crowd, wizards, gangs, police with all five stars.
10. **Vehicles:** all 42, traffic, damage, garage, tuning.
11. **Shops, jobs, food, home, rolling, bong, yarts.**
12. **Sandbox finished:** all twelve pages of the dev menu, the dev menu on the title page.
13. **Story chapters 2 to 6 and 18.**
14. **Chapters 7 to 12.**
15. **Chapters 13 to 17.**
16. **Chapters 19 to 29, both endings.**
17. **Dealer Mode, acts 2 to 10**, with the back room, laptop, growing, making and selling.
18. **Dealer Mode, acts 11 to 20, both endings.**
19. **Looks and sound, a second time:** go through every model, texture, animation, effect, screen and sound with fresh eyes, and performance.
20. **Into the pack:** section 25.

The dev menu grows along the way: when a milestone brings something that a page controls, add that page’s controls in the same milestone.

At the start of each milestone, write its features from this file as a checklist in `PROGRESS.md`. A milestone is done when every line is ticked and tested, not when it compiles.

## 25. Finish line

Don’t tell me it’s done until all of this is true. Show the command and its result for each check.

- [ ] Unit tests for `core` pass, with every value in Appendix E.
- [ ] A **data test** counts what the mod has registered against Appendix D and fails on any gap: 22 guns, 75 items, 24 substances, 21 strains, 42 vehicles, 66 effects, 7 presets, 19 woods, 3 kinds of shop with 29 doors, 12 dealers, every dev menu switch. It also fails if anything called a hack is registered, bound to a key or shown in a menu.
- [ ] The **creative test** and the **art test** of sections 26 and 27 pass.
- [ ] A **script test** pulls every line passed to `say`, `lines`, `call`, `whisper`, `goal`, `caption` and `toast` out of Appendix A and B and fails if one is missing from the mod or differs by a single character. There are 29 chapters and 20 acts (51 steps).
- [ ] A **playthrough test** runs both stories in a real game server (game tests or a scripted player), first step to last, once for each of the four endings, doing what each goal asks. It also dies once in a fight, lets one timer run out, and quits and reloads in the middle of a chapter.
- [ ] A test for each boss: beaten the intended way with the chapter’s kit, and not beaten by standing still.
- [ ] A test for each minigame (rolling, bong, trimming, candy press): a perfect run, a bad run, and leaving halfway loses nothing.
- [ ] A test that switches on every effect one at a time and fails if the picture doesn’t change, and that N clears everything.
- [ ] A test that drives every vehicle, crashes it, repairs it, and gets out.
- [ ] Money and items never cross between modes. Later chapters are locked. The keypad opens with 7002 only.
- [ ] No errors or missing textures in the log. The client starts with my whole pack, not only with this mod.
- [ ] At least 60 frames a second in the city on a normal PC at 12 chunks, or an honest note of what you measured and on what.
- [ ] You looked at screenshots of every district, room, menu page, minigame, boss, wood and both ending cards of each story, and of each vehicle and gun in the hand. Fix what looks wrong.
- [ ] A jar in the pack: put it in the instance’s `mods/` folder after making a backup, and also build a `.mrpack` that has the jar in `overrides/mods/` and lists the pack’s other mods as they were. Attach both to a GitHub release, not to Modrinth.
- [ ] `README.md` (install, play, keys, build), `DIFFERENCES.md`, `CREDITS.md` and `PROGRESS.md` are up to date and pushed.

If something can’t be tested where you are running, say so plainly instead of guessing.

## 26. Creative mode: every item, in tabs

**Everything this mod adds can be found in Minecraft’s creative inventory**, in its own tabs, with its name, its picture and one line of text. Creative mode must work in the Sandbox and Walk worlds (dev menu, page 2, or `/gamemode creative`) and in an ordinary creative world.

| Tab | Its icon | What is in it, in this order |
|---|---|---|
| PHYCE Guns | Pistol | the 22 guns, loaded; the 14 parts of Appendix D1; bat, knife, machete; grenade, molotov |
| PHYCE Smokes and substances | Joint | a plain joint and one for each of the 18 flowers; every other item of the kinds smoke, eat, roll and bong in Appendix D2 that isn’t food or a yart; naloxone |
| PHYCE Yarts | Box battery | both batteries, empty; both with a cart fitted; 18 carts, one for each flower |
| PHYCE Food and drink | Lo mein | chips, sandwich, lo mein, orange chicken, fried rice, brownie, soda, energy drink, beer, wine, whiskey |
| PHYCE Dealer | Nightjar | nightjar, night roll, porchlight, hush; seeds, the Old Lady’s cutting, soil, feed, empty bags; every upgrade and tool the laptop sells |
| PHYCE Vehicles | Sedan | all 42. Use one on the ground to park it there. The color can be chosen |
| PHYCE People | Wizard | a spawn egg for every kind: passers-by, wizard, officer, armored officer, a member of each of the four gangs, alley dealer, clerk, cook, buyers, people sleeping out, every named person, every boss; and the walk’s stag, whale, jellyfish and giant |
| PHYCE Home and street | Couch | everything in `meshes/home`, `meshes/den`, `meshes/grow` and `meshes/street` as blocks to place; shop counters, shelves, fridges and signs; the city’s own building blocks |
| PHYCE The woods | Red mushroom tree | every plant of the 19 woods in small, normal and giant; grass, ferns, glowing caps, eyes; a bottle of each wood’s air, which gives the place you stand its sky, fog and light |

Rules:

- **One list in code feeds the registry, the tabs, the dev menu’s Items page and the tests.** Nothing can be registered and forgotten.
- Things that come in kinds (a strain, a color, how much oil is left, fitted parts, rounds in the magazine) are one item with data components. Each kind still gets its own entry in the tab.
- **Every item does its job in every world**, not only while a mode runs. Today `Takeable.use` does nothing unless a story is running: change that. A gun shoots, food heals, a joint of Blue Dream brings Blue Dream’s picture and body effects, a car drives, a couch can be sat on. Outside the mod’s own worlds the vanilla HUD stays, and the mod adds only what the item in hand needs: ammunition, speed, the name of what you are feeling.
- N ends the hallucination in every world.
- A tooltip has the name, the text from Appendix D, and the numbers that matter (damage, rounds, strain, oil left). Search finds things by name and by kind, so "gun", "strain" and "car" work.
- Pick block works on everything placed.
- On a server the mod stays quiet: section 5, rule 4.

**The creative test** opens the creative inventory in a real client and fails if: a registered item is in no tab; the number of entries differs from the data files; an item has the missing-texture picture, no name or no text; two items share a picture without a reason written down; or using it once in an ordinary creative world changes nothing. It saves a screenshot of every tab. Look at each one.

## 27. Models and art

**I want very good models and art for everything.** Plain boxes, noise textures and "good enough for now" are not enough any more. The bar: put a screenshot of the mod next to `reference/pictures`, and somebody who knows PHYCE says "that’s it".

### What you already have

The original game’s own models are in the kit, ready for this mod. They belong to me. Use them instead of building copies out of cubes.

- `assets/phyce/meshes/**.glb`: 398 models. `meshes/index.json` lists every one with its number of triangles, its size in blocks, the names of its parts, and its `info`.
- `assets/phyce/textures/item/**.png`: 266 pictures of 64 × 64 with a clear background, one for each thing. `textures/item/joint/<strain>.png` and `textures/item/cart/<strain>.png` are there for each flower.
- `assets/phyce/textures/gui/picture/{gun,vehicle}/*.png`: 256 × 256 for the garage and the menus.

| Folder | What | Notes |
|---|---|---|
| `gun/` | 21 guns, and `_low` versions | the moving parts are separate: body, slide, barrel, bolt, pump, mag, cyl, hammer, trigger, rocket, scope … `_low` is for other people’s hands and for the ground |
| `part/` | 14 parts | box is the closed red dot, x3 the scope, quiet the suppressor, comp the compensator, lamp the weapon light, long the extended magazine, gold the trigger, switch the full-auto switch |
| `item/` | everything else you carry | `chowmein` has `box` and `sticks`. `lomein_0` to `_5` and the other two meals: the box with that many bites left. `yart_empty` and `yartpen_empty`: a battery without a cart |
| `cart/` | 18 carts | put one at the same origin as an empty battery and it sits in its socket. Parts: model, oil, glass |
| `vehicle/` | 42 vehicles in three versions | no ending: full model with the cabin, for up to about 24 blocks. `_mid`: to 64. `_far`: beyond. Loose parts: hood, trunk, front, rear, doorL, doorR, mirrorL, mirrorR |
| `wheel/`, `steering/` | 7 rims, 4 steering wheels | wheels have a radius and width of 1: scale them with `wheelWidth, wheelRadius, wheelRadius` from the vehicle’s info |
| `wood/` | plants and creatures of the walks | `_far` for beyond 40 blocks. `shrooma`, `shroomb`, `shroomc` are the table’s shroomA, B and C: file names are lower case |
| `home/`, `den/` | furniture | `was` is where it stood, measured from the middle of the room’s floor |
| `grow/` | the dealer’s plants, six stages, and porchlights | |
| `street/` | lamps, signals, tree, bench, bins, hydrant, mailbox, camp … | `signal` info has the place and color of each light |

**The format** is plain glTF 2.0 binary, so any glTF tool opens it. To read it in the mod you need only this much:

- 1 unit is 1 block. Y is up, **−Z is forward**, +X is right. Vehicles stand on y = 0.
- Every node has one mesh with one primitive, and at most a `translation`, which is also the pivot of that part. No rotations, no scales, no skins.
- `POSITION`: 3 floats. `NORMAL`: 3 signed bytes, normalized, 4 bytes apart. Indices: 16 or 32 bit. All little-endian.
- `COLOR_0`: 4 unsigned bytes. **It is sRGB, ready for the screen**, not linear as glTF usually has it. Soft shadows are already painted in, so the models look right in Minecraft’s simple light. The fourth byte is how solid it is: draw parts called `glass` and `oil` see-through, after the rest.
- `_MATERIAL`: 4 unsigned bytes: roughness, metal, glow, paint. Where **paint** is 255, multiply the color by the vehicle’s paint. `info.paint` is set for vehicles that always have the same one. Where **glow** is above 0, draw it at full brightness in proportion. Use roughness and metal for a small moving highlight, so that chrome, glass and lacquer read as such.
- Nodes called `leaves` also have `TEXCOORD_0` and use `meshes/street/leaf.png` with cut-out transparency.

`info` for guns: `view` is where the model’s origin sits from the eye when held at the hip (x right, y up, z back). `aim` is the z when aiming; then the sight line, `sight[1]` above the origin, goes through the middle of the screen. `muzzle` is the tip. `offHand` is where the other hand holds it ("pistol" means both hands round the grip). `action` says what moves when it fires (slide, bolt, pump, hand), `travel` by how much. `rail` and `under` are the [y, z] where a sight and a foregrip clamp on. `info` for vehicles: wheels, seats, where the steering wheel goes and how far it tilts.

**The kit was checked** by drawing all of these files outside the game. They have not been in Minecraft yet, so the first thing to do is to get one gun, one car and one tree on screen and compare them with their pictures.

### How to draw them

- One loader, one baked form in memory, one renderer with three doors: item, entity, block. Read this Minecraft version’s own code and the current Fabric documentation for how items, entities and blocks are drawn now. Don’t write it from memory.
- **In the inventory** an item shows its PNG. **In the hand, on the ground, in frames and on other people** it shows its mesh. Item definitions can choose by where the item is displayed.
- **Vehicles, plants and street things live in buffers on the graphics card** and are drawn from there. Don’t send thousands of corners again every frame. Things that never move are baked into the chunks if this version’s rendering API allows arbitrary shapes there: then they get light, fog and the bending of the world for free.
- The bending effects must move meshes exactly as they move blocks. `bend.glsl` belongs in every shader that draws the world.
- Look things up by distance, draw only what can be seen, and measure: 20 vehicles and 400 plants in view must not cost more than a few milliseconds.

### What you still have to make, and how good it has to be

**Hands.** First person shows both arms, in the player’s own skin and sleeve, with modelled fingers that close round what they hold. A pistol grip, a fore-end, a lighter, a can, chopsticks and a steering wheel are held in different ways. Every item gets a drawing motion, an idle sway, and its own use: firing with the slide or bolt moving and the case flying out, a reload in which the magazine really comes out and goes in, biting, sipping, lighting, inhaling with a glowing tip, breathing out, throwing, striking.

**People.** Minecraft’s shape, but not Minecraft’s plainness: 128 × 128 skins with eyes, brows, mouth, shaded folds, pockets, laces. Second-layer clothes and extra modelled parts: hair with volume, caps, hoods, beanies, glasses, beards, scarves, bags, chains, coats that swing. At least 40 different passers-by, made by combining faces, hair, clothes and colors. Wizards, police, armored police, each gang in its color, clerks, cooks and people sleeping out are known at a glance. Every named person and every boss has a face and clothes of their own, as the scripts describe them. They blink, look at you, move their mouth when they talk, and hold things properly. Walking, running, jogging, sitting, smoking, dancing, leaning, hands up, limping, crawling and falling each have their own animation.

**The city.** Blocks with 32 × 32 textures drawn for this city: at least six kinds of brick, stone, plaster, glass front, metal shutter, wood siding, roof tar, pavement, asphalt with cracks, patches and tyre marks, painted lines. Several versions of each, so nothing repeats visibly. Edges and corners get trims, ledges, gutters, cables, air conditioners, fire escapes and awnings. Windows show curtains, plants and light, some on and some off. Signs are made with the shop’s own name. Look at each district’s picture before building it.

**Shops and rooms.** Shelves carry the real items from `meshes/item`, dozens of them, with price tags. Fridges glow. Your room, the back room and the other place are furnished from `meshes/home` and `meshes/den`, and lit warmly.

**Effects.** Muzzle flash, tracers, sparks by what was hit, smoke that thins out, fire, blood, breaking glass, tyre smoke, rain on puddles, breath and vapor. Drawn as soft sprites of your own, not vanilla particles in another color.

**Screens.** The colors of section 8, a proper wide bold typeface with an open license (list it in `CREDITS.md`), drawn panels and buttons. No grey vanilla buttons anywhere in the mod. Big painted pictures on the title page, made from the mod’s own screenshots.

**Sound.** Every gun, engine, door, step, shop bell and bite has its own sound, made in code or CC0. No silent item.

### Rules for art

1. Original only: section 5, rule 3. No real brands or logos, nothing traced from other games or mods.
2. Never leave a placeholder without a line in `PROGRESS.md`. Never ship the purple-and-black square.
3. **Look at everything you make.** After each group of models, take a screenshot in the game and open it: in the hand from the player’s eyes, in third person, on the ground, in the inventory. Compare with `reference/pictures` or the PNG. Write down what is worse, fix it, look again.

**The art test** fails if: an item, block, entity or vehicle has no model or no picture; a mesh in `index.json` is used nowhere; a texture is missing in the log; an item mesh in the hand covers more than 60% of the screen or less than 1%; or a gun’s sights are more than 2 pixels away from the middle of the screen when aiming. It makes one sheet each of all items in the hand, all guns aimed, all vehicles from outside and from the driver’s seat, all people, all furniture and all plants. Send me those sheets.

## Appendix A. Story Mode: the complete script of all 29 chapters

The original files, only re-indented. All dialogue is final. The order is: `chapters.js` 1 to 6, then `ERRANDS` (7 to 12), then `NIGHTS` (13 to 17), then The Choir (18), then `TICKETS` (19 to 28), then Come Down (29).

### A1. chapters.js: chapters 1 to 6, 18 and 29

The first and last chapters, and the list that puts the others in order.

```js
import { V, M, H, J, YOU, IN, far, door, go, couch, gone, walls, clear, ROOM, BETWEEN, DOOR, SPOT, THREE, Geo, L, groundAt } from './bits.js';
import { looseMaterial } from '../core/materials.js';
import { TICKETS } from './tickets.js';
import { ERRANDS } from './errands.js';
import { NIGHTS } from './nights.js';

export const CHAPTERS = [
	{
		title: 'First Tab',
		about: 'A man in the park sells one thing.',
		money: 5,
		hour: 18.35,
		clouds: 0.45,
		at: [38, 22, 1.2],
		steps: [
			go(null, async (s) => {
				await s.meet('Find the wizard in the park');
				await s.say(M, '“There you are. You always come about now.”');
				const a = await s.say(M, '“Well? Ask.”', ['Do I know you?', 'I heard you sell something.']);
				await s.say(M, a ? '“One thing at a time, and never for more than five dollars. That was all you had on you.”' : '“Not from the front.”');
				if (await s.say(M, '“LSD. One tab. It’s older than it looks.”', ['Give him the five dollars', 'What will it do?'])) {
					await s.say(M, '“Nothing. It holds a door open. What it does depends on who’s been waiting behind it.”');
					await s.say(M, '“Five dollars.”', ['Give him the five dollars']);
				}
				s.st.money = 0;
				s.gift('lsd', 1);
				s.gift('joint', 3);
				s.g.sb.guns.gesture = { kind: 'take', t: 0 };
				s.g.audio.chime();
				s.g.emit('tale');
				await s.lines(
					M,
					'“Put it under your tongue and walk home. Red door, east side of the park. The joints are for the room. Rooms like to be included.”',
					'“And be sitting down when it looks at you.”',
				);
				s.close();
			}),
			go([6, 64, -1.5], async (s) => {
				s.need('lsd', s.took.includes('lsd') ? 0 : 1);
				let high = false;
				s.goal('Take the LSD and walk home', door, [
					['Take the LSD', () => high],
					['Get home', () => IN(s)],
				]);
				await s.until(() => {
					if (s.took.includes('lsd')) high = true;
					if (high && !s.pin) s.pin = 'lsd';
					return high && IN(s);
				});
				s.home.quiet = true;
			}),
			go('room', async (s) => {
				s.pin = 'lsd';
				s.home.quiet = true;
				s.locked = 'The door says not yet.';
				await couch(s, 'Sit on the couch', [['Smoke a joint to fog up the room, if you like', () => s.home.haze > 0.1]]);
				const h = s.home;
				h.quiet = false;
				await s.whisper('The couch breathes in. It has been holding it for years.', 6);
				walls(s, 6, 40);
				const row = [
					[-2.6, 1.7],
					[-1.5, 2.05],
					[2.3, 1.9],
				].map(([x, z], i) => s.ghost('w1', x, z, { dye: new THREE.Color(['#7a3fd0', '#e0457a', '#2fd3c2'][i]), act: 'float', h: 0.95 + i * 0.07 }));
				await s.whisper('“Is that him?”', 5);
				await s.whisper('“He gets shorter every time.”', 5);
				walls(s, 9, 50);
				const dance = [
					[2.5, -0.4],
					[-2.4, -0.7],
					[1.9, 1.2],
				].map(([x, z], i) => s.ghost(['f1', 'm5', 'f4'][i], x, z, { act: 'dance' }));
				await s.whisper('The television would like you to count the doors.', 6);
				await s.wait(5);
				await s.whisper('One to come in by.', 4);
				await s.whisper('One to', 2.4);
				await s.wait(2.4);
				for (const p of [...row, ...dance]) {
					p.act = 'stand';
					p.move = 0;
				}
				await s.whisper('Everyone stops.', 3.2);
				walls(s, 14, 60);
				const host = s.ghost('p1', 0.3, 1.5, s.double({ h: 1.44, solid: 1.25 }));
				s.g.audio.heart(1);
				await s.wait(3.4);
				s.face = host;
				await s.say(H, '“You’re in my seat.”');
				const a = await s.say(H, '“It’s all right. I’ve been in yours.”', ['That’s my face.', 'Who let you in?']);
				await s.lines(
					H,
					a ? '“You did. Under your tongue.”' : '“I’ve been wearing it while you were out. I kept the creases.”',
					'“Tell the man in the park the door is nearly finished. He’ll know. He cut the wood.”',
					'“Close your eyes now. I’ll do the rest of them.”',
				);
				s.close();
				gone(s);
				await s.wait(1.5);
				s.pin = null;
				await s.black(() => {
					s.g.sb.body.clear();
					h.haze = 0;
					h.eyes = [];
				});
			}),
		],
	},
	{
		title: 'Nothing Left',
		about: 'No money, and a corner full of people who owe him.',
		hour: 9.2,
		clouds: 0.3,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await s.meet('Go back to the wizard');
				await s.say(M, '“Did it look at you?”', ['It had my face.', 'It said the door is nearly finished.']);
				await s.lines(M, '“…”', '“Then you’ll need more. We both will. Five dollars.”');
				const a = await s.say(M, '“Five dollars.”', ['I don’t have anything left.', 'Can I owe you?']);
				await s.say(M, a ? '“You already do. More than you can count from that side.”' : '“You have hands.”');
				await s.lines(
					M,
					'“East of here a crew called Nine Lanterns keeps a corner. They took the light off my staff once and laughed. I would like there to be fewer of them.”',
					'“How many fewer?”  You already know what he’ll say.',
					'“All.”',
					'“No one will come. I had a word with the sirens.”',
				);
				s.gift('pistol');
				s.g.sb.guns.inv.ammo.pistol = 90;
				s.gift('machete');
				s.close();
				s.st.flags.pockets = false;
			}),
			go([6, 64, -1.5], async (s) => {
				s.quiet = true;
				s.need('pistol');
				s.need('machete');
				const c = s.crew(1);
				s.goal('Take out Nine Lanterns', { x: c.x, z: c.z, y: 2.4 });
				await s.until(() => far(s.g, c) < 34 || c.mad);
				let more = false;
				const text = () => `Take out Nine Lanterns: ${s.left(c.men)} left`;
				s.goal(text, {
					get x() {
						return (c.men.find((p) => p.hp > 0) || c).pos?.x ?? c.x;
					},
					get z() {
						return (c.men.find((p) => p.hp > 0) || c).pos?.z ?? c.z;
					},
					y: 2.4,
				});
				await s.until(() => {
					if (!more && s.left(c.men) <= 2) {
						more = true;
						for (let k = 0; k < 3; k++) {
							const p = s.g.sb.combat.add(['g2', 'g3', 'g1'][k], c.x + 2 + k * 1.6, c.z + 27, {
								team: c.d.id,
								weapon: ['machete', 'smg', 'pistol'][k],
								dye: c.d.color,
								hp: 110,
								acc: 0.4,
								home: { x: c.x, z: c.z, yaw: 0 },
							});
							p.gang = c;
							c.men.push(p);
						}
						s.g.sb.gangs.provoke(c, true);
						s.g.emit('caption', 'Three more come round the corner.', 3000);
					}
					return more && !s.left(c.men);
				});
				await s.whisper('Nine lanterns, going out one at a time.', 4.5);
			}),
			go([150, -60, 1], async (s) => {
				s.quiet = true;
				await s.meet('Go back to the wizard');
				await s.lines(M, '“I felt them go. Like teeth.”', '“Now. On the house, because I am sentimental. One of these.”');
				const opt = [
						['shrooms', 'Mushrooms', '“Slow and green. They’ll want to talk about your mother.”', 4],
						['ketamine', 'Ketamine', '“For when the floor is too close. Now it won’t be.”', 2],
						['mescaline', 'Cactus', '“It tastes of apology. Everything will have edges.”', 2],
						['nitrous', 'Balloons', '“Twenty seconds of being right about everything.”', 5],
					],
					k = await s.say(
						M,
						'“Pick.”',
						opt.map((o) => o[1]),
					);
				await s.say(M, opt[k][2]);
				s.gift(opt[k][0], opt[k][3]);
				await s.say(M, '“And this. For the hands.”');
				s.st.money += 50;
				s.st.flags.shop = true;
				s.g.emit('toast', '+$50');
				s.g.audio.chime();
				s.g.emit('tale');
				const a = await s.say(M, '“From today the bag is open. Anything in it, five dollars.”', [
					'Why is everything five dollars?',
					'Show me the bag.',
				]);
				if (!a) await s.say(M, '“It’s what you had on you the first night. I never had the heart to raise it.”');
				s.st.flags.pockets = true;
				s.close();
				s.st.flags.bought = 0;
			}),
		],
	},
	{
		title: 'Hotbox',
		about: 'Fill the room until the wall gives up.',
		money: 50,
		hour: 21.3,
		clouds: 0.6,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				s.st.flags.shop = true;
				const n = () => Math.min(2, s.st.flags.bought || 0),
					w = s.mirrow;
				if (s.st.money < 10 && n() < 2) s.st.money = 10;
				s.goal('Buy two things from Mirrow’s bag', { x: w.pos.x, z: w.pos.z, y: 2.3 }, [
					['One', () => n() > 0],
					['Two', () => n() > 1],
				]);
				await s.until(() => n() > 1 && s.g.mode === 'play');
				s.face = w;
				await s.lines(
					M,
					'“You heard the television. Count them.”',
					['You', '“One. The one I come in by.”'],
					'“There is another, but it’s shy, and it’s drawn on the wrong side of the air. Shut the windows and smoke until the room stops being see-through.”',
				);
				s.gift('joint', 5);
				s.gift('blunt', 2);
				s.close();
			}),
			go('room', async (s) => {
				s.need('joint', 4);
				s.need('blunt', 1);
				if (!IN(s)) {
					s.goal('Go home', door);
					await s.until(() => IN(s));
				}
				s.locked = 'You’d let the smoke out.';
				s.goal(() => `Fill the room with smoke: ${Math.min(100, Math.round(s.home.haze * 125))}%`);
				let said = 0;
				await s.until(() => {
					const z = s.home.haze;
					if (!((s.g.sb.guns.inv.have.joint || 0) + (s.g.sb.guns.inv.have.blunt || 0)) && !s.g.sb.guns.stick) s.gift('joint', 3);
					if (z > 0.35 && said < 1) {
						said = 1;
						s.g.emit('caption', 'The corners have gone home.', 4000);
					}
					if (z > 0.62 && said < 2) {
						said = 2;
						walls(s, 8, 90);
						s.g.emit('caption', '“Warmer,” says the wall.', 4000);
					}
					return z > 0.8;
				});
				s.home.P.hidden.visible = true;
				s.g.audio.chime();
				s.g.sb.sparkle(s.home.spot('hidden'), 40);
				s.goal('Open the door that isn’t there', { x: ROOM.x + SPOT.hidden[0], z: ROOM.z + SPOT.hidden[2], y: ROOM.y + 1.4 });
				let open = false;
				s.home.through = () => {
					open = true;
				};
				await s.until(() => {
					s.home.haze = Math.max(s.home.haze, 0.7);
					return open;
				});
				s.g.audio.door();
				await s.black(() => {
					s.home.haze = 0;
					s.place('between');
				});
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') s.place('between');
				s.home.P.hidden.visible = false;
				s.pin = 'shrooms';
				const B = BETWEEN;
				await s.whisper('It is bigger on this side. It is mostly this side.', 5);
				const lore = [
						'A park at dusk. A man in a hat. Five dollars.',
						'A couch. Somebody already sitting on it.',
						'A corner east of here. You, coming back with less in your hands.',
						'A door you drew yourself, in smoke, so that one of you could leave.',
					],
					E = [
						[-15, 1.7, 8],
						[16, 1.7, 9],
						[-21, 1.7, -14],
						[21, 1.7, -7],
					].map(([x, y, z]) => s.home.eye(V(B.x + x, B.y + y, B.z + z), 0.62, { keep: true, bob: 0.35 })),
					left = [...E];
				let n = 0;
				s.goal(() => `Close the four eyes you left here: ${n} of 4`, {
					get x() {
						return near().pos.x;
					},
					get z() {
						return near().pos.z;
					},
					get y() {
						return B.y + 3;
					},
				});
				const near = () => [...left].sort((a, b) => far(s.g, a.pos) - far(s.g, b.pos))[0] || E[0];
				await s.until(() => {
					const e = near();
					if (left.length && far(s.g, e.pos) < 2.5) {
						left.splice(left.indexOf(e), 1);
						e.keep = false;
						e.life = 0.55;
						s.g.audio.chime();
						s.g.sb.sparkle(e.pos, 30);
						s.g.emit('caption', lore[n++], 5200);
					}
					return !left.length;
				});
				await s.wait(4.5);
				const host = s.home.figure(
					'p1',
					V(B.x, B.y + 0.8, B.z - 16.2),
					s.double({ scripted: true, keep: true, life: 1e6, h: 1.5, yaw: Math.PI, fixed: true, sit: 1, seat: [0, 0.75, 0.1] }),
				);
				s.goal('Go to the throne', { x: B.x, z: B.z - 14, y: B.y + 4.6 });
				await s.until(() => far(s.g, { x: B.x, z: B.z - 14 }) < 4.6);
				s.goal(null);
				s.face = host;
				const a = await s.say(H, '“Four. You’re tidier than the last one.”', ['Who was the last one?', 'What is this place?']);
				await s.lines(
					H,
					a
						? '“It’s the part of the night you don’t remember. Somebody has to live in it.”'
						: '“You. He went out for a walk and he’s been selling in the park ever since.”',
					'“I only want what he has. A coat. A street. Somebody saying my name in a shop.”',
					'“I’ve borrowed the coat already. I hope you weren’t cold.”',
				);
				s.close();
				s.pin = null;
				await s.black(() => {
					s.g.sb.body.clear();
					gone(s);
					s.place('room');
					s.home.sit();
				});
			}),
		],
	},
	{
		title: 'The Man in Your Coat',
		about: 'Somebody has been out all day being you.',
		money: 30,
		kit: [
			['pistol', 6],
			['machete', 1],
		],
		hour: 16.6,
		clouds: 0.55,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“You were here an hour ago.”',
					['You', '“I was asleep.”'],
					'“You bought cigarettes, and you asked where you live. I thought it was a joke, so I told you.”',
					'“He went that way. West side. Walk like you own the legs.”',
				);
				s.close();
			}),
			go([-20, 60, 1.5], async (s) => {
				s.quiet = true;
				s.need('machete');
				const P = [
						[-49, 34],
						[-49, -44],
						[-22, -50],
						[0, -58],
						[0, -74],
					].map(([x, z]) => V(x, 0, z)),
					d = s.home.figure('p1', V(-47, 0, 52), s.double({ scripted: true, keep: true, life: 1e6, solid: 0.9, fixed: true, path: P, speed: 0 }));
				s.goal('Follow yourself', {
					get x() {
						return d.pos.x;
					},
					get z() {
						return d.pos.z;
					},
					y: 2.4,
				});
				let said = 0;
				await s.until(() => {
					const r = far(s.g, d.pos);
					d.speed = r < 13 ? 5.4 : r < 34 ? 3.8 : 0;
					if (said < 1 && d.path.length < 4) {
						said = 1;
						s.g.emit('caption', 'He waves at somebody you know.', 4000);
					}
					if (said < 2 && d.path.length < 2) {
						said = 2;
						s.g.emit('caption', 'He has your limp. You don’t have a limp.', 4500);
					}
					return !d.path.length && r < 16;
				});
				s.goal(null);
				d.fixed = false;
				s.face = d;
				await s.wait(0.6);
				const a = await s.say(YOU, '“You took your time.”', ['Give me back my coat.', 'What do you want?']);
				await s.lines(YOU, a ? '“To go home. Which of us did that last night? Think hard.”' : '“Which one? We all came in one.”', '“We all came.”');
				s.close();
				d.keep = d.scripted = false;
				d.life = 0;
				s.g.sb.gore.force = 'paint';
				const arms = ['fists', 'knife', 'bat', 'machete'],
					f = () => s.g.focus;
				for (const [i, n] of [3, 4, 6].entries()) {
					const list = [];
					for (let k = 0; k < n; k++) {
						const a = (k / n) * 6.283 + i,
							x = f().x + Math.cos(a) * 11,
							z = f().z + Math.sin(a) * 11,
							p = s.g.sb.combat.add('p1', x, z, {
								team: 'double',
								weapon: i > 1 && k === 0 ? 'pistol' : arms[(k + i) % 4],
								hp: 60 + i * 12,
								acc: 0.3,
								yaw: 0,
							});
						Object.assign(p, s.double({ ghost: 0.85, h: 1 }));
						p.mind.mad = p.mind.out = true;
						s.g.sb.sparkle(p.pos, 14);
						list.push(p);
					}
					s.g.audio.whoosh();
					if (i) s.g.emit('caption', ['', '“Not that one. That one was nice.”', 'They’ve stopped taking turns.'][i], 3500);
					await clear(s, list, 'Fight yourselves', f());
					await s.wait(1.6);
				}
				await s.whisper('They come apart like wet paint. One of them says thank you.', 5);
				s.g.sb.gore.force = null;
			}),
			go([0, -66, 3], async (s) => {
				await s.meet('Tell Mirrow');
				const a = await s.say(M, '“How many of you were there?”', ['Thirteen.', 'One.']);
				await s.lines(
					M,
					a ? '“That’s the right answer. It’s the wrong number.”' : '“It was eleven, last time. He’s getting better at it.”',
					'“He needs a face that’s awake. Stay busy. I have some deliveries.”',
				);
				s.close();
			}),
		],
	},
	{
		title: 'House Calls',
		about: 'Three parcels. Don’t shake the third.',
		money: 30,
		kit: [['pistol', 6]],
		hour: 19.4,
		clouds: 0.5,
		rain: 0,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('Pick up the parcels');
				await s.lines(
					M,
					'“Three parcels, three doors. My car is on the west kerb. The purple one. It knows the way, but don’t let it choose the music.”',
					'“Don’t open them. Don’t shake the third.”',
				);
				s.close();
			}),
			go([-20, 60, 1.5], async (s) => {
				const g = s.g,
					c = g.fleet.add('coupe', -44.8, 0.05, 58, 0, 'parked');
				c.tint.set('#6a2fc0');
				g.clearSpot(c);
				s.ride = c;
				const A = V(-162, 0.15, -138),
					p = s.person('f4', A.x, A.z, 0.6);
				s.goal('Deliver the first parcel', { x: A.x, z: A.z, y: 2.4 }, [['Mirrow’s car is on the west side of the park', () => !!g.car]]);
				await s.use(p.pos, 'Hand over the parcel', 2.8);
				s.goal(null);
				s.face = p;
				const a = await s.say('The woman on Rook Street', '“Is it ticking?”', ['It isn’t ticking.', 'It’s always ticked.']);
				await s.say('The woman on Rook Street', a ? '“Good. I can’t sleep without it.”' : '“Then why are you counting?”');
				s.pay(20, 'tip');
				s.close();
			}),
			go([-140, -145, 1], async (s) => {
				const g = s.g;
				if (!s.ride && !g.car) {
					const c = g.fleet.add('coupe', -144.8, 0.05, -120, 0, 'parked');
					c.tint.set('#6a2fc0');
					g.clearSpot(c);
					s.ride = c;
				}
				const A = V(162, 0.15, 238),
					p = s.person('m6', A.x, A.z, 2.4);
				s.goal('Deliver the second parcel', { x: A.x, z: A.z, y: 2.4 });
				await s.use(p.pos, 'Hand over the parcel', 2.8);
				s.goal(null);
				s.face = p;
				await s.lines(
					'The man with the lamp',
					'“You were here this morning. You had two of these.”',
					'“I’m sorry. He said he was the real one, and he had such a lovely coat. I rang them before you came.”',
				);
				s.pay(20, 'tip');
				s.close();
				if (g.sb.police.on) {
					g.sb.police.raise(0, 2);
					s.goal('Lose the police');
					await s.wait(3);
					await s.until(() => !g.sb.police.stars);
				}
				s.goal('Read the last address', null);
				await s.whisper('Red door. East side of the park.', 4.5);
			}),
			go([140, 200, 0], async (s) => {
				s.goal('Deliver the last parcel', door);
				await s.until(() => IN(s));
				s.locked = 'Somebody has turned the handle round.';
				const d = s.ghost('p1', SPOT.couch[0], SPOT.couch[2], s.double({ yaw: Math.PI, fixed: true, sit: 1, seat: [0, 0.56, 0.12], solid: 0.85 }));
				s.home.quiet = true;
				s.goal(null);
				await s.wait(1.2);
				s.face = d;
				await s.lines(YOU, '“Put it on the table. Same as last time.”');
				const a = await s.say(YOU, '“Aren’t you going to open it?”', ['Open the parcel', 'He said not to.']);
				if (a) await s.say(YOU, '“He says that to all of us.”  You open it.');
				await s.say(
					'The parcel',
					'A tall hat, crushed flat, the brim worn soft where a thumb goes. Five dollars, folded into the band. It is your size.',
				);
				s.pay(5);
				await s.say(YOU, '“It’s cold out there, in the park. You’ll want it eventually.”');
				s.close();
				d.keep = d.scripted = false;
				d.life = 0;
				await s.wait(2);
				await s.black(() => s.home.clear());
			}),
		],
	},
	{
		title: 'Blue',
		about: 'Your neighbour, your steps, and not much time.',
		money: 30,
		kit: [
			['pistol', 6],
			['machete', 1],
		],
		hour: 22.6,
		clouds: 0.7,
		rain: 0.35,
		fog: 0.25,
		at: 'room',
		steps: [
			go(null, async (s) => {
				const g = s.g;
				s.quiet = true;
				const j = s.person('f1', 64.32, DOOR.z, Math.PI / 2, {
					y: 0.14,
					sit: 1,
					seat: [0, 0.46, 0],
					look: [0.25, 0.62],
					slump: 0.95,
					still: true,
					dye: new THREE.Color('#2f6f9f'),
				});
				s.goal('Something hit the front steps. Go and look', { x: ROOM.x + SPOT.enter[0] - 0.5, z: ROOM.z + SPOT.enter[2], y: ROOM.y + 1.4 });
				g.audio.thud();
				await s.until(() => !IN(s));
				s.goal('Check on Juno, your neighbor', { x: 64, z: DOOR.z, y: 2 });
				await s.use(V(63.3, 0.3, DOOR.z), 'Check on Juno', 2.2);
				await s.say(J, 'Her lips are the wrong color. She breathes once. You wait for the next one.');
				await s.say(J, 'There is half a blue pill in her hand.');
				s.close();
				s.clock = {
					left: 95,
					text: 'Juno',
					over: () => {
						g.emit('blackout', () => {
							s.again();
							g.emit('toast', 'You were too late. Go again.', 4500);
						});
					},
				};
				const has = () => g.sb.guns.inv.have.naloxone > 0;
				if (!has()) {
					const w = s.mirrow;
					s.goal('Run. Get naloxone from Mirrow', { x: w.pos.x, z: w.pos.z, y: 2.3 });
					await s.use(w.pos, 'Naloxone. Now.', 3.2);
					s.gift('naloxone', 1);
					g.sb.guns.gesture = { kind: 'take', t: 0 };
					g.emit('caption', '“That one has never cost anything. Run.”', 3500);
				}
				s.goal('Give Juno the naloxone', { x: 64, z: DOOR.z, y: 2 });
				await s.use(V(63.3, 0.3, DOOR.z), 'Give her the naloxone', 2.2);
				g.sb.guns.spend('naloxone');
				s.clock = null;
				s.goal(null);
				g.audio.inhale();
				await s.wait(2.2);
				j.still = false;
				j.slump = 0;
				s.face = j;
				const a = await s.say(J, 'A breath like a door being kicked in. Then another, and another.', [
					'Stay with me. Help is on the way.',
					'What did you take?',
				]);
				await s.lines(
					J,
					a ? '“They said it was for my back.”' : '“You sound like him. You sound just like the man in the park.”',
					'“Harbor Kings. They press them in a kitchen and call them blues. There’s a crate of it on their corner, just sitting there, like fruit.”',
					'“Go. I’ll sit here and breathe. I’m getting good at it.”',
				);
				s.close();
				s.st.flags.juno = true;
			}),
			go('door', async (s) => {
				s.quiet = true;
				s.need('pistol');
				s.need('molotov', 3);
				const g = s.g,
					c = s.crew(2),
					at = V(c.x + (c.x > c.d.at[0] ? -1 : 1) * 2.6, groundAt(c.x, c.z), c.z + (c.z > c.d.at[1] ? -1 : 1) * 2.6),
					B = new Geo();
				for (const [x, y, z, r] of [
					[0, 0, 0, 0.1],
					[0.95, 0, 0.1, -0.15],
					[0.45, 0.62, 0.05, 0.3],
				]) {
					B.set({ color: '#8a6a42', layer: L.wood, rough: 0.8 }).box(x, y, z, 0.8, 0.6, 0.6, { faces: 'nsewtb', rot: r });
					B.set({ color: '#4f9fe0', rough: 0.4 }).box(x, y + 0.6, z, 0.66, 0.03, 0.46, { faces: 'nsewtb', rot: r });
				}
				const crate = new THREE.Mesh(B.build(), looseMaterial());
				crate.position.copy(at);
				crate.castShadow = crate.receiveShadow = true;
				crate.frustumCulled = false;
				g.scene.add(crate);
				s.props.push(crate);
				let burnt = false;
				s.goal(() => `Shut down the Harbor Kings: ${s.left(c.men)} left`, { x: at.x, z: at.z, y: 2.6 }, [
					['Burn the crate of blues with a molotov', () => burnt],
				]);
				await s.until(() => {
					if (!burnt && g.sb.fires.some((f) => f.at.distanceTo(at) < 4.6)) {
						burnt = true;
						g.emit('caption', 'They burn the color of a swimming pool.', 4000);
						crate.visible = false;
					}
					if (!burnt && !g.sb.guns.inv.have.molotov && !g.sb.guns.nades?.length) s.gift('molotov', 1);
					return burnt && !s.left(c.men);
				});
				await s.wait(2);
			}),
			go([240, 160, 0], async (s) => {
				s.quiet = true;
				await s.meet('Go back to Mirrow');
				const a = await s.say(M, '“You did that for nothing.”', ['Someone had to.', 'You gave me the naloxone.']);
				await s.lines(
					M,
					a
						? '“That’s never been for sale. I only wish somebody had told me so on the night I needed one.”'
						: '“That’s what I said. The first time.”',
					'“He won’t like it. He was hoping you’d be alone.”',
				);
				s.close();
			}),
		],
	},
	...ERRANDS,
	...NIGHTS,
	{
		title: 'The Choir',
		about: 'Sing back.',
		money: 40,
		kit: [
			['pistol', 8],
			['smg', 10],
			['machete', 1],
		],
		hour: 23.4,
		clouds: 0.8,
		fog: 0.35,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				s.mirrow.ghost = 0.5;
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“Don’t mind this. I’m wearing thin. Somebody’s at the other end of the thread.”',
					'“This is the last thing in the bag I’m afraid of. It takes fifteen minutes and it isn’t yours to spend. Smoke it sitting down.”',
					'“There’s a choir in there. It’s only one voice, but it has all the seats. Shut every eye, small ones first.”',
				);
				s.gift('dmt', 2);
				s.need('smg');
				s.g.sb.guns.inv.ammo.smg = 420;
				s.mirrow.ghost = 0;
				s.close();
			}),
			go('room', async (s) => {
				s.need('dmt', 1);
				if (!IN(s)) {
					s.goal('Go home', door);
					await s.until(() => IN(s));
				}
				s.locked = 'Not this time.';
				await couch(s, 'Sit on the couch');
				s.goal('Smoke the DMT');
				await s.until(() => {
					if (!s.g.sb.guns.inv.have.dmt && !s.g.sb.guns.stick && !s.took.includes('dmt')) s.gift('dmt', 1);
					return s.took.includes('dmt');
				});
				s.goal(null);
				s.pin = 'dmt';
				walls(s, 20, 9);
				await s.whisper('The ceiling unfolds. It was only ever folded.', 5);
				await s.black(() => s.place('between'));
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') s.place('between');
				const g = s.g,
					B = BETWEEN,
					h = s.home;
				s.need('smg');
				g.sb.guns.inv.ammo.smg = Math.max(300, g.sb.guns.inv.ammo.smg || 0);
				s.pin = 'mescaline';
				h.quiet = true;
				const c = V(B.x, B.y + 6.2, B.z - 6),
					big = h.eye(c, 2.7, { keep: true, bob: 0.5, hp: 0 }),
					ring = Array.from({ length: 8 }, (_, k) =>
						h.eye(c, 0.62, { keep: true, hp: 0, orbit: { c, a: (k / 8) * 6.283, r: 8.5, y: 3.4, w: 0.42 } }),
					);
				await s.whisper('Every seat is taken. Every seat is looking.', 4.5);
				for (const e of ring) e.hp = 75;
				const shots = [];
				let next = 2,
					rage = false;
				s.boss = { name: 'The Choir', hp: () => (rage ? big.hp / 950 : ring.reduce((a, e) => a + Math.max(0, e.hp), 0) / 600) };
				const alive = () => ring.filter((e) => e.hp > 0),
					hit = (e) => {
						if (e.hp <= 0 && e.keep) {
							e.keep = false;
							e.life = 0.5;
							g.audio.glass(true);
							g.sb.sparkle(e.pos, 40);
							g.sb.gore.burst(e.pos, V(0, 1, 0), 1.2);
							g.emit('hitmark', 2);
							if (e !== big && !alive().length && !rage) {
								rage = true;
								big.hp = 950;
								big.max = 950;
								g.emit('caption', 'The big one blinks. It has never had to before.', 4000);
							}
						}
					};
				h.onEye = hit;
				s.goal(() => (rage ? `Shut the last eye: ${Math.max(0, Math.ceil((big.hp / 950) * 100))}%` : `Shut the small eyes: ${alive().length} left`), {
					get x() {
						return big.pos.x;
					},
					get z() {
						return big.pos.z;
					},
					y: B.y + 10,
				});
				await s.until((dt) => {
					next -= dt;
					if (next < 0) {
						next = rage ? 0.55 : 1.15;
						const from = rage ? big : alive()[Math.floor(Math.random() * alive().length)];
						if (from) {
							const t = V(g.focus.x, g.focus.y + 1.2, g.focus.z),
								n = rage ? 3 : 1;
							for (let k = 0; k < n; k++) {
								const v = t.clone().sub(from.pos).normalize();
								v.x += (k - (n - 1) / 2) * 0.16;
								v.normalize().multiplyScalar(rage ? 13 : 11);
								shots.push({ v, e: h.eye(from.pos, rage ? 0.3 : 0.24, { life: 5 }) });
							}
							g.audio.whoosh?.();
						}
					}
					for (const o of [...shots]) {
						o.e.pos.addScaledVector(o.v, dt);
						const f = g.focus,
							q = Math.hypot(o.e.pos.x - f.x, o.e.pos.z - f.z),
							y = o.e.pos.y - f.y;
						if (q < 0.55 && y > -0.2 && y < 2) {
							g.sb.hurt(11, o.e.pos);
							o.e.life = 0;
						}
						if (o.e.life <= 0 || o.e.pos.y < B.y - 1) {
							o.e.life = 0;
							shots.splice(shots.indexOf(o), 1);
						}
					}
					if (!g.sb.guns.inv.ammo.smg && !g.sb.guns.inv.mag.smg) g.sb.guns.inv.ammo.smg = 120;
					return rage && big.hp <= 0;
				});
				h.onEye = null;
				s.goal(null);
				for (const o of shots) o.e.life = 0;
				await s.wait(2.5);
				s.boss = null;
				const host = h.figure('p1', V(g.focus.x, B.y, g.focus.z - 4), s.double({ scripted: true, keep: true, life: 1e6, h: 1, solid: 0.7 }));
				await s.wait(1.6);
				s.face = host;
				const a = await s.say(H, '“If you shut all of them, who’s going to see you home?”', ['I know the way.', 'Come with me.']);
				await s.lines(
					H,
					a ? '“…Nobody has ever said that. I don’t think I fit.”' : '“That’s what he said. Then he sat down on a bench to rest.”',
					'“Go and ask him what’s under the hat.”',
				);
				s.st.flags.kind = !!a;
				s.close();
				s.pin = null;
				await s.black(() => {
					g.sb.body.clear();
					gone(s);
					s.place('room');
					h.sit();
				});
			}),
		],
	},
	...TICKETS,
	{
		title: 'Come Down',
		about: 'The last thing in the bag.',
		money: 5,
		hour: 6.6,
		clouds: 0.35,
		fog: 0.3,
		at: 'room',
		steps: [
			go(null, async (s) => {
				s.quiet = true;
				await s.meet('Go to the park');
				await s.say(M, '“You came. It’s morning. It hasn’t been morning in years.”', ['Take off the hat.']);
				await s.lines(
					M,
					'He puts a hand up to it. There are no pins left.',
					'“I sold you one tab. Only ever one. I’ve been selling you the same one every night since I took it.”',
				);
				const w = s.mirrow;
				await s.black(() => {
					w.gone = true;
					w.show = false;
					const p = s.person('p1', w.pos.x, w.pos.z, w.yaw, s.double({ dye: w.dye.clone() }));
					s.face = p;
					s.old = p;
				});
				await s.say('You, a long time from now', 'The hat comes off. The face is yours, with a great many more nights on it.');
				await s.lines(
					'You, a long time from now',
					'“I sat down here to wait for it to wear off. That’s all. I only sat down.”',
					'“If I sell it to you, and you go home, and you’re all right, then one of us got home. That was the whole idea.”',
					'“I’m so tired. Somebody ought to have the hat.”',
				);
				const a = await s.say('You, a long time from now', '“So. Which is it?”', ['Take him home', 'Take the hat']);
				s.st.flags.robe = !!a;
				if (a) await s.say('You, a long time from now', '“It’s warmer than it looks. Don’t raise the price.”');
				else await s.say('You, a long time from now', '“Is it far?”  It’s sixty metres. You can see the door from here.');
				s.close();
			}),
			go([6, 64, -1.5], async (s) => {
				s.quiet = true;
				const g = s.g,
					w = s.mirrow;
				w.gone = true;
				w.show = false;
				if (s.st.flags.robe) {
					await s.black(() => {
						g.people.player.kind = 'w1';
						g.people.player.dye.copy(w.dye);
						g.env.hour = 18.35;
						g.env.fog = 0.1;
						g.walker.teleport(2.5, groundAt(2.5, 60) + 0.05, 60);
						g.yaw = -1.1;
						g.view = 'third';
					});
					s.goal('Wait');
					await s.wait(3.5);
					const p = s.person('p1', 14, 52, 1);
					await s.until((dt) => {
						const dx = g.focus.x - p.pos.x,
							dz = g.focus.z - p.pos.z,
							d = Math.hypot(dx, dz);
						if (d > 2.3) {
							p.pos.x += (dx / d) * dt * 1.5;
							p.pos.z += (dz / d) * dt * 1.5;
							p.yaw = Math.atan2(-dx, -dz);
							p.move = 0.9;
							p.phase += dt * 6;
						} else p.move = 0;
						return d <= 2.35;
					});
					s.goal(null);
					s.face = p;
					await s.say('Somebody with your face', 'He has five dollars in his hand. It’s everything he has on him.');
					await s.say('Somebody with your face', '“Do I know you?”', ['“Not from the front.”']);
					await s.say('You', '“There you are,” you say. “You always come about now.”');
					s.close();
				} else {
					const p = s.person('p1', 4, 61, 0, s.double({ dye: w.dye.clone(), still: true }));
					s.goal('Walk home together', door);
					await s.until((dt) => {
						const dx = g.focus.x - p.pos.x,
							dz = g.focus.z - p.pos.z,
							d = Math.hypot(dx, dz),
							sp = d > 2.2 ? Math.min(5.2, d * 1.1) : 0;
						if (sp) {
							p.pos.x += (dx / d) * dt * sp;
							p.pos.z += (dz / d) * dt * sp;
							p.pos.y = groundAt(p.pos.x, p.pos.z);
							p.yaw = Math.atan2(-dx, -dz);
							p.phase += dt * sp * 4;
						}
						p.move = sp > 3 ? 1.7 : Math.min(1, sp / 1.4);
						return IN(s);
					});
					s.locked = 'You’re already home.';
					s.home.quiet = true;
					const q = s.person(
						'p1',
						ROOM.x + 1.05,
						ROOM.z + SPOT.couch[2],
						Math.PI,
						s.double({ y: ROOM.y, sit: 1, seat: [0, 0.56, 0.12], dye: w.dye.clone() }),
					);
					await couch(s, 'Sit down');
					await s.whisper('The television is off. The walls are walls.', 6);
					await s.whisper('You count the doors.', 4.5);
					await s.whisper('One.', 5);
					s.face = q;
					await s.say('You, a long time from now', '“Huh,” he says, and closes his eyes, and it wears off.');
					s.close();
				}
				s.g.setMode('talk');
				s.card = { title: s.st.flags.robe ? 'Same time tomorrow' : 'Home', end: true };
				s.g.emit('tale');
				await s.wait(6.5);
				s.card = null;
				s.close();
				if (s.st.flags.robe) g.view = 'first';
			}),
		],
	},
];
```

### A2. errands.js: chapters 7 to 12

Somebody has been drawing more city on at night.

```js
import { V, M, go, barrage, prop, hoop, mark, THREE, Geo, groundAt } from './bits.js';
import { SHOPS } from '../world/stores.js';

const SU = 'The Surveyor',
	INK = '#1c2a5a',
	PAL = ['#7fd4ff', '#ffffff', '#ffc629', '#ff5aa0'];
const stock = (s, list) => {
		const v = s.g.sb.guns.inv;
		for (const [id, n] of list) {
			s.need(id);
			if ((v.ammo[id] || 0) < n) v.ammo[id] = n;
		}
	},
	more = (s, id, n) => {
		const v = s.g.sb.guns.inv;
		if (!v.ammo[id] && !v.mag[id]) v.ammo[id] = n;
	};
const back = async (s, why, pay, ...said) => {
	s.quiet = true;
	await s.meet('Go back to Mirrow');
	await s.lines(M, ...said);
	if (pay) s.pay(pay, why);
	s.close();
};
/** Is the player looking at this point, more or less? */
const watched = (g, x, y, z) => {
	const c = g.camera.position,
		f = g.fwd,
		dx = x - c.x,
		dy = y - c.y,
		dz = z - c.z,
		l = Math.hypot(dx, dy, dz) || 1;
	return (dx * f.x + dy * f.y + dz * f.z) / l > 0.74;
};

/** Somebody has been drawing more city on at night. Six jobs out where the paint is still wet. */
export const ERRANDS = [
	{
		title: 'Double Time',
		about: 'There is more city than there was yesterday.',
		money: 20,
		kit: [['pistol', 6]],
		hour: 14.2,
		clouds: 0.45,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				const a = await s.say(M, '“Have you been out to the edge lately?”', ['The sea wall?', 'There’s an edge?']);
				await s.lines(
					M,
					a
						? '“There was. It’s moved. There’s a beach now, and a farm, and somewhere for aeroplanes.”'
						: '“It isn’t there. It’s a hundred metres further out, and there’s a beach on it.”',
					'“A man called the Surveyor draws it on at night. He does lovely work. That’s the trouble. He’ll want people in it.”',
					'“I need thread, to sew the edge back down. The shop on your street has it, at ninety dollars a spool, and you’ve got twenty.”',
					'“So. Honest work. Take one of these and an hour counts twice.”',
				);
				s.gift('study', 2);
				s.close();
			}),
			go(null, async (s) => {
				const g = s.g;
				s.quiet = true;
				s.goal('Take a study pill');
				await s.until(() => {
					if (!g.sb.guns.inv.have.study && !s.took.includes('study')) s.gift('study', 1);
					return s.took.includes('study');
				});
				s.pin = 'study';
				const d = g.trade.doors
					.filter((q) => q.kind === 'corner')
					.sort((a, b) => Math.hypot(a.sx - 6, a.sz - 64) - Math.hypot(b.sx - 6, b.sz - 64))[0];
				s.goal('Ask for work at the corner store', { x: d.sx, z: d.sz, y: 2.6 });
				await s.use(V(d.sx, 0.15, d.sz), 'Ask for work', 2.2);
				await s.lines(
					'The clerk',
					'“Three bags, three doors. They were all ordered by the same handwriting.”',
					'“Don’t dawdle. The last one keeps moving.”',
				);
				s.close();
				const pool = g.city.fronts
						.map((q) => ({ x: q.x + Math.sin(q.ry) * 1.8, z: q.z + Math.cos(q.ry) * 1.8, w: q.w, d: Math.hypot(q.x - d.x, q.z - d.z) }))
						.filter((q) => q.w > 5),
					P = [150, 210, 190].reduce((L2, want) => {
						const from = L2.at(-1) || { x: d.sx, z: d.sz },
							best = pool
								.filter((q) => L2.every((o) => Math.hypot(o.x - q.x, o.z - q.z) > 60))
								.sort((a, b) => Math.abs(Math.hypot(a.x - from.x, a.z - from.z) - want) - Math.abs(Math.hypot(b.x - from.x, b.z - from.z) - want))[0];
						return [...L2, best];
					}, []);
				const lose = () =>
						g.emit('blackout', () => {
							s.again();
							g.emit('toast', 'The bag went cold, and then it went blank. Go again.', 4500);
						}),
					say = [
						['Somebody behind the door', '“Slide it under. No, further. No. There’s no floor on this side yet.”'],
						['Somebody behind the door', 'A hand comes out. It is only outlines. It counts out the money very carefully.'],
					];
				let from = { x: d.sx, z: d.sz };
				for (let i = 0; i < 3; i++) {
					const q = P[i],
						D = Math.abs(q.x - from.x) + Math.abs(q.z - from.z);
					s.clock = { left: 30 + D / 3, over: lose };
					s.goal(`Deliver the bags: ${3 - i} left`, { x: q.x, z: q.z, y: 2.4 });
					await s.use(V(q.x, 0.15, q.z), i < 2 ? 'Knock' : 'Try the handle', 2.4);
					s.clock = null;
					if (i < 2) {
						await s.say(...say[i]);
						s.close();
						s.pay(20, 'the round');
						from = q;
					}
				}
				s.goal(null);
				g.audio.whoosh();
				g.sb.sparkle(V(P[2].x, 0.4, P[2].z), 30);
				await s.whisper('The handle comes off on your fingers. It’s paint. The whole door is paint.', 5);
				await s.whisper('Under it, in pencil: PLACE FIGURE HERE.', 5);
				s.pay(20, 'the round');
				s.pin = null;
				s.goal('Buy the thread at the corner store', { x: d.sx, z: d.sz, y: 2.6 });
				await s.use(V(d.sx, 0.15, d.sz), 'Buy the thread', 2.2);
				s.pay(-Math.min(90, s.st.money), 'one spool of thread');
				await s.say('The clerk', '“Good strong thread, that. It’s what they tie balloons down with.”');
				s.close();
			}),
			go(null, async (s) => {
				await back(
					s,
					'',
					0,
					'“That’ll hold.”  He bites a length off. It doesn’t get any shorter.',
					'“‘Place figure here.’ Hm. He’s got as far as people, then.”',
					'“There are four corners to tack down. Start with the beach. It’s the one that’s humming.”',
				);
			}),
		],
	},

	{
		title: 'Low Tide',
		about: 'The fair at the end of the map.',
		money: 40,
		kit: [
			['smg', 10],
			['bullpup', 8],
			['shotgun', 6],
		],
		hour: 21.4,
		clouds: 0.5,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“He put a big wheel on it. You can’t leave a big wheel alone, it’ll start wanting to go round.”',
					'“There’s a Barker looks after it. He’ll ask you to step right up. Don’t step anywhere he asks you to.”',
					'“North. Keep going until your shoes fill up.”',
				);
				s.gift('bullpup');
				s.close();
			}),
			go([8, -632, 0], async (s) => {
				const g = s.g,
					h = s.home,
					C = { x: 0, y: 23.2, z: -705 },
					R = 19,
					b = barrage(s);
				s.quiet = true;
				stock(s, [
					['bullpup', 300],
					['smg', 240],
				]);
				g.env.sky = 'rose';
				await s.whisper('The wheel has nobody on it. It’s full.', 4.5);
				const N = 10,
					E = Array.from({ length: N }, (_, k) =>
						h.eye(V(C.x + Math.cos(k * 0.628) * R, C.y + Math.sin(k * 0.628) * R, C.z + 1.6), 1.6, { keep: true, hp: 95 }),
					);
				let t = 0,
					bolt = 2.5,
					a = 0;
				const up = () => E.filter((e) => e.hp > 0);
				s.boss = { name: 'The Wheel', hp: () => E.reduce((q, e) => q + Math.max(0, e.hp), 0) / (N * 95) };
				h.onEye = (e) => {
					if (e.hp <= 0 && e.keep) {
						e.keep = false;
						e.life = 0.6;
						g.audio.glass(true);
						g.sb.gore.burst(e.pos, V(0, 1, 0), 1.4);
						g.emit('hitmark', 2);
						const n = up().length;
						if (n === 6) g.emit('caption', '“A winner! Every eye’s a winner!”', 3200);
						if (n === 3) g.emit('caption', 'It’s going faster. It would like you to stop.', 3600);
					}
				};
				s.goal(() => `Shut every eye on the wheel: ${up().length} left`, { x: C.x, z: C.z, y: C.y + R + 3 });
				await s.until((dt) => {
					t += dt;
					const n = up().length;
					a += dt * (0.22 + (N - n) * 0.055);
					E.forEach((e, k) => {
						if (e.keep) e.pos.set(C.x + Math.cos(a + k * 0.628) * R, C.y + Math.sin(a + k * 0.628) * R, C.z + 1.6);
					});
					bolt -= dt;
					if (bolt < 0 && n) {
						bolt = 1.5 - (N - n) * 0.09;
						const e = up()[Math.floor(Math.random() * n)];
						if (Math.hypot(g.focus.x - C.x, g.focus.z - C.z) < 130)
							b.fire(e.pos, { n: n < 5 ? 3 : 2, speed: 24, r: 0.42, dmg: 8, spread: 0.06, lead: 0.4 });
					}
					b.step(dt);
					more(s, 'bullpup', 144);
					more(s, 'smg', 120);
					return !n;
				});
				h.onEye = null;
				await s.wait(1.2);
				const boss = h.figure('m4', V(0, 0.15, -690), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: 3.6,
						solid: 1.25,
						fixed: true,
						dye: new THREE.Color('#c81f3d'),
					}),
					HP = 1500,
					T = mark(s, boss.pos.clone(), 1.7, HP);
				s.boss = { name: 'The Barker', hp: () => T.hp / HP };
				g.emit('caption', '“STEP RIGHT UP. NO, REALLY. STEP.”', 3600);
				g.audio.boom(50);
				let dash = 3,
					vx = 0,
					vz = 0,
					hurt = 0,
					going = 0;
				bolt = 1.4;
				s.goal('Close the fair', {
					get x() {
						return boss.pos.x;
					},
					get z() {
						return boss.pos.z;
					},
					y: 6.4,
				});
				await s.until((dt) => {
					t += dt;
					const dx = g.focus.x - boss.pos.x,
						dz = g.focus.z - boss.pos.z,
						D = Math.hypot(dx, dz) || 1;
					boss.yaw = Math.atan2(-dx, -dz);
					dash -= dt;
					hurt -= dt;
					going -= dt;
					if (dash < 0) {
						dash = 4.2 - (1 - T.hp / HP) * 1.6;
						going = 1.1;
						vx = (dx / D) * 15;
						vz = (dz / D) * 15;
						g.audio.whoosh();
					}
					const w = going > 0 ? 1 : 0;
					boss.pos.x += (w ? vx : (dx / D) * 1.6) * dt;
					boss.pos.z += (w ? vz : (dz / D) * 1.6) * dt;
					boss.move = w ? 1.7 : 0.8;
					boss.phase += dt * (w ? 14 : 5);
					T.pos.set(boss.pos.x, 3.4, boss.pos.z);
					if (D < 2.6 && hurt < 0) {
						hurt = 1;
						g.sb.hurt(20, boss.pos);
						g.shake = 0.9;
						g.audio.punch(2);
					}
					bolt -= dt;
					if (bolt < 0 && D < 90) {
						bolt = 1.5;
						b.fire(V(boss.pos.x, 5, boss.pos.z), { n: 7, speed: 13, spread: 0.24, dmg: 8, r: 0.3 });
					}
					b.step(dt);
					more(s, 'bullpup', 144);
					more(s, 'smg', 120);
					return T.hp <= 0;
				});
				s.boss = null;
				b.end();
				s.goal(null);
				boss.keep = boss.scripted = false;
				boss.life = 0;
				g.sb.explode(V(boss.pos.x, 1.5, boss.pos.z), 0.01, 'nobody');
				g.sb.sparkle(T.pos, 60);
				await s.whisper('The lights on the wheel go out one by one, politely, from the top.', 5);
				s.goal('Tack the corner down', { x: 12, z: -662, y: 1.6 });
				await s.use(V(12, 0.15, -662), 'Put a stitch in the beach', 3);
				s.goal(null);
				await s.whisper('The tide comes in as far as the thread, and has a think, and stays there.', 5);
			}),
			go([10, -600, 3.1], async (s) => {
				await back(s, 'closing the fair', 30, '“You’ve got sand on you. I’d forgotten sand.”', '“That’s one. He’ll have noticed the tug.”');
			}),
		],
	},

	{
		title: 'White Lines',
		about: 'A runway that doesn’t come down.',
		money: 40,
		kit: [
			['smg', 8],
			['pistol', 6],
		],
		hour: 5.6,
		clouds: 0.35,
		fog: 0.15,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“West. He’s ruled two lines on the ground and called it an airfield. Nothing’s ever landed there. Nothing’s allowed to stop.”',
					'“You’ll need something low. There’s a wedge of a car at the south end with the key in it. Follow the hoops, and be going fast enough at the last one.”',
				);
				s.close();
			}),
			go([-792, 452, 0], async (s) => {
				const g = s.g;
				s.quiet = true;
				const c = g.fleet.add('wedge', -800, 0.2, 436, 0, 'parked');
				c.tint.set('#f4f1e8');
				g.clearSpot(c);
				s.ride = c;
				s.goal('Get in the car', { x: -800, z: 436, y: 2 });
				await s.until(() => !!g.car);
				s.pin = 'twocb';
				if (g.car.drive) {
					g.car.drive.boost = 1.6;
				}
				const P = Array.from({ length: 14 }, (_, i) => [-800 + (i > 2 && i < 12 ? Math.sin(i * 1.25) * 9 : 0), 380 - i * 58]),
					rings = P.map(([x, z], i) => {
						const m = prop(s, hoop(5.6, PAL[i % 4], 0.17), x, 3.4, z);
						m.visible = i < 3;
						return m;
					});
				let k = 0;
				const lose = () =>
					g.emit('blackout', () => {
						s.again();
						g.emit('toast', 'You ran out of line. Go again.', 4000);
					});
				s.clock = { left: 22, over: lose };
				s.goal(() => `Drive through the lights: ${k} of ${P.length}`, {
					get x() {
						return P[Math.min(k, P.length - 1)][0];
					},
					get z() {
						return P[Math.min(k, P.length - 1)][1];
					},
					y: 4,
				});
				await s.until((dt) => {
					rings.forEach((m, i) => {
						if (m.visible) m.rotation.z += dt * (i === k ? 2.2 : 0.5);
					});
					if (Math.hypot(g.focus.x - P[k][0], g.focus.z - P[k][1]) < 9) {
						rings[k].visible = false;
						g.audio.chime();
						g.sb.sparkle(V(P[k][0], 2, P[k][1]), 14);
						k++;
						s.clock.left = Math.min(22, s.clock.left + 4.2);
						for (const i of [k, k + 1, k + 2]) if (rings[i]) rings[i].visible = true;
						if (k === 5) g.emit('caption', 'The planes turn their noses to watch you go by.', 3600);
						if (k === 10) g.emit('caption', 'The hills ahead are only two colours.', 3400);
					}
					return k >= P.length;
				});
				s.clock = null;
				s.goal(null);
				await s.whisper('The runway doesn’t end. It’s just that nobody has drawn what comes next.', 4.4);
				await s.black(() => {
					if (g.car) g.leaveCar(true);
					s.pin = 'lsd';
					s.place('sky');
				});
				const Q = Array.from({ length: 11 }, (_, i) => [Math.sin(i * 1.9) * 30, 2170 - i * 185, 50 + Math.cos(i * 1.4) * 34]),
					sky = Q.map(([x, y, z], i) => {
						const m = prop(s, hoop(9.5, PAL[i % 4], 0.3), x, y, z);
						m.rotation.x = Math.PI / 2;
						return m;
					});
				let n = 0,
					got = 0;
				s.goal(() => `Fall through the blank page: ${got} hoops`, {
					get x() {
						return Q[Math.min(n, 10)][0];
					},
					get z() {
						return Q[Math.min(n, 10)][2];
					},
					get y() {
						return Q[Math.min(n, 10)][1];
					},
				});
				await s.until((dt) => {
					sky.forEach((m, i) => {
						m.rotation.z += dt * (i % 2 ? 1 : -1);
					});
					if (n < 11 && g.walker.pos.y < Q[n][1]) {
						if (Math.hypot(g.walker.pos.x - Q[n][0], g.walker.pos.z - Q[n][2]) < 10.5) {
							got++;
							g.audio.chime();
							g.sb.sparkle(g.walker.pos, 20);
						}
						sky[n].visible = false;
						n++;
						if (n === 4) g.emit('caption', 'Somebody has written HERE BE SOMETHING in the clouds.', 3600);
						if (n === 8) g.emit('caption', 'The ground is being coloured in as you look at it.', 3600);
					}
					return n >= 11 || g.walker.pos.y < 60;
				});
				s.goal(null);
				await s.black(() => {
					s.place([-792, 60, 0]);
					s.pin = null;
					g.sb.body.clear();
				});
				await s.whisper(
					got > 7
						? 'You land on your feet, on tarmac, between two lines. Nobody will ever believe the landing.'
						: 'You wake up on the centre line with a pencil shaving on your cheek.',
					5,
				);
				s.goal('Tack the corner down', { x: -800, z: 50, y: 1.6 });
				await s.use(V(-800, 0, 50), 'Put a stitch in the runway', 3.4);
				s.goal(null);
			}),
			go([-792, 60, 0], async (s) => {
				await back(
					s,
					'the landing',
					30,
					'“You went off the paper.”  He sounds almost proud. “What’s it like?”',
					['You', '“Quiet. Somebody had written on it.”'],
					'“He never could leave a margin alone.”  “Two more. Take matches to the next one.”',
				);
			}),
		],
	},

	{
		title: 'Scarecrow Season',
		about: 'They only move when you’re polite enough to look away.',
		money: 40,
		kit: [
			['flamer', 4],
			['shotgun', 10],
		],
		hour: 18.1,
		clouds: 0.5,
		fog: 0.22,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“South, where he’s put the farm. He drew a field and thought it looked empty.”',
					'“They’re quite still while you’re looking. It’s good manners. It’s when you turn round.”',
					'“Burn them. They’re straw. Well. They’re mostly straw.”',
				);
				s.gift('flamer');
				s.close();
			}),
			go([84, 662, 3.1], async (s) => {
				const g = s.g,
					h = s.home,
					C = { x: 96, z: 704 };
				s.quiet = true;
				stock(s, [
					['flamer', 800],
					['shotgun', 48],
				]);
				Object.assign(g.env, { fog: 0.24, stars: 2 });
				await s.whisper('A field, and some coats on poles. You count nine.', 4.5);
				const crow = (x, z, k, hh = 1.06) => {
					const f = h.figure(['m4', 'f2', 'm1', 'm6'][k % 4], V(x, groundAt(x, z), z), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: hh,
						solid: 1.05,
						fixed: true,
						hands: 1,
						dye: new THREE.Color(['#7a5a2a', '#4a3a22', '#6a4a2a'][k % 3]),
					});
					return { f, e: mark(s, V(x, 1.2, z), 0.85 * hh, 110), hurt: 0, k };
				};
				const L2 = Array.from({ length: 9 }, (_, k) => {
						const a = k * 0.698 + 0.3,
							r = 21 + (k % 3) * 5;
						return crow(C.x + Math.cos(a) * r, C.z + Math.sin(a) * r, k);
					}),
					left = () => L2.filter((q) => q.e.hp > 0);
				let said = 0,
					t = 0;
				const step = (q, dt, sp) => {
					const f = q.f,
						dx = g.focus.x - f.pos.x,
						dz = g.focus.z - f.pos.z,
						D = Math.hypot(dx, dz) || 1,
						see2 = watched(g, f.pos.x, f.pos.y + 1.2, f.pos.z);
					q.hurt -= dt;
					if (!see2 && D > 1.1) {
						f.pos.x += (dx / D) * sp * dt;
						f.pos.z += (dz / D) * sp * dt;
						f.pos.y = groundAt(f.pos.x, f.pos.z);
						f.yaw = Math.atan2(-dx, -dz);
						f.moved = true;
					} else if (f.moved) {
						f.moved = false;
						if (D < 14) g.audio.hit('steps', 2600, 1.5, 0.1, 0.4);
					}
					f.move = 0;
					q.e.pos.set(f.pos.x, f.pos.y + 1.15 * f.h, f.pos.z);
					if (D < 1.5 * f.h && q.hurt < 0) {
						q.hurt = 1.3;
						g.sb.hurt(f.h > 2 ? 26 : 15, f.pos);
						g.shake = 0.6;
						g.audio.punch(1.2);
					}
					return D;
				};
				h.onEye = (e) => {
					const q = L2.find((o) => o.e === e);
					if (!q) return;
					if (Math.random() < 0.4) g.sb.ignite(q.f.pos.clone(), 0.4);
					if (e.hp <= 0 && !q.out) {
						q.out = true;
						q.f.keep = q.f.scripted = false;
						q.f.life = 0;
						for (let k = 0; k < 20; k++)
							g.parts.puff(
								q.f.pos.x,
								1 + Math.random(),
								q.f.pos.z,
								(Math.random() - 0.5) * 3,
								1 + Math.random() * 2,
								(Math.random() - 0.5) * 3,
								0.3,
								0.8,
								0.7,
								1,
								0,
								1.4,
							);
						g.emit('hitmark', 2);
					}
				};
				s.goal(() => `Burn the scarecrows: ${left().length} left`, {
					get x() {
						return (left()[0] || L2[0]).f.pos.x;
					},
					get z() {
						return (left()[0] || L2[0]).f.pos.z;
					},
					y: 2.9,
				});
				await s.until((dt) => {
					t += dt;
					for (const q of left()) step(q, dt, 3.6 + (9 - left().length) * 0.35);
					if (said === 0 && t > 7) {
						said = 1;
						g.emit('caption', 'You count nine. They’re closer to each other than they were. No. They’re closer to you.', 5000);
					}
					if (said === 1 && left().length < 5) {
						said = 2;
						g.emit('caption', 'Straw doesn’t scream. This is some other sound.', 4000);
					}
					more(s, 'flamer', 400);
					more(s, 'shotgun', 24);
					return !left().length;
				});
				await s.wait(1.5);
				g.emit('caption', 'You count nine.', 2600);
				await s.wait(2.6);
				g.emit('caption', 'Ten.', 2600);
				const king = crow(C.x - 4, C.z + 30, 0, 3.3);
				king.e.hp = king.e.max = 1700;
				L2.push(king);
				let bolt = 2;
				const b = barrage(s);
				s.boss = { name: 'The Long Field', hp: () => king.e.hp / 1700 };
				g.audio.boom(70);
				g.shake = 0.8;
				s.goal('Burn the tall one', {
					get x() {
						return king.f.pos.x;
					},
					get z() {
						return king.f.pos.z;
					},
					y: 6.4,
				});
				await s.until((dt) => {
					const D = step(king, dt, 6.4),
						look = watched(g, king.f.pos.x, 3, king.f.pos.z);
					bolt -= dt;
					if (look && bolt < 0 && D < 60) {
						bolt = 1.35;
						b.fire(V(king.f.pos.x, 4.8, king.f.pos.z), { n: 4, speed: 15, spread: 0.18, dmg: 9 });
					}
					b.step(dt);
					more(s, 'flamer', 400);
					more(s, 'shotgun', 24);
					return king.e.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				s.goal(null);
				await s.whisper('It burns for a long time, standing up, like something that was asked to.', 5);
				s.goal('Tack the corner down', { x: 84, z: 690, y: 1.6 });
				await s.use(V(84, 0.15, 690), 'Put a stitch in the field', 3);
				s.goal(null);
				await s.whisper('In the ash there’s a name tag. PLACE FIGURE HERE.', 4.5);
			}),
			go([84, 640, 0], async (s) => {
				await back(
					s,
					'pest control',
					30,
					'“Did they have faces?”',
					['You', '“Not yet.”'],
					'“Then we’re in time.”  He threads the needle without looking. “He keeps his sketches somewhere. I’d like to know who’s in them.”',
				);
			}),
		],
	},

	{
		title: 'Bottled',
		about: 'Everything on the top shelf is a drawing of somebody.',
		money: 60,
		kit: [
			['shotgun', 10],
			['drum', 5],
			['smg', 8],
		],
		hour: 19.2,
		clouds: 0.65,
		rain: 0.35,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“He keeps them in bottles, so the ink won’t dry. There’s a liquor store near your house that’s open at all the wrong times.”',
					'“Don’t drink anything with a horizon in it.”',
				);
				s.close();
			}),
			go(null, async (s) => {
				const g = s.g;
				s.quiet = true;
				const d = g.trade.doors
						.filter((q) => q.kind === 'liquor')
						.sort((a, b) => Math.hypot(a.sx - 6, a.sz - 64) - Math.hypot(b.sx - 6, b.sz - 64))[0],
					S = SHOPS.liquor,
					own = g.trade.clerks.find((p) => p.clerk === 'liquor');
				if (g.home.at !== 'liquor') {
					s.goal('Go to the liquor store', { x: d.sx, z: d.sz, y: 2.6 });
					await s.use(V(d.sx, 0.15, d.sz), 'Go into the liquor store', 2.2);
					s.goal(null);
					let inn = false;
					g.trade.enter(d);
					await s.until(() => (inn ||= g.home.at === 'liquor'));
					await s.wait(0.6);
				}
				s.face = own;
				await s.lines(
					'The owner',
					'“We’re closed. We’re always closed. It’s only the door that doesn’t know.”',
					'“Top shelf’s not for sale. The gentleman’s particular about it.”',
				);
				s.close();
				s.pin = 'opium';
				for (const [x, z, who, text] of [
					[-2.2, 1.8, 'A bottle', 'There’s a beach in it, at night, with a very small wheel going round. It’s your handwriting on the label.'],
					[0.9, 1.8, 'A bottle', 'Somebody asleep on a bench. When you tilt it, he turns over.'],
					[-2.6, -0.4, 'A bottle', 'A room with a couch. Somebody the size of a match is counting something.'],
				]) {
					s.goal('Look at the bottles', { x: S.x + x, z: S.z + z, y: S.y + 1.5 });
					await s.use(V(S.x + x, S.y, S.z + z), 'Pick up a bottle', 1.35);
					s.goal(null);
					await s.say(who, text);
					s.close();
				}
				const opts = ['The beach', 'The bench', 'The one with the couch'];
				let turn = 0;
				s.face = own;
				for (;;) {
					const o = opts.map((_, i) => opts[(i + turn) % 3]),
						n = await s.say(
							'The owner',
							turn
								? '“That one’s only scenery. Have another go.”'
								: '“You can take one. The gentleman says you can take one. He’d like to see if you know which is you.”',
							o,
						);
					if (o[n] === opts[2]) break;
					g.sb.hurt(8);
					g.audio.glass(true);
					turn++;
				}
				await s.lines(
					'The owner',
					'“Oh,” she says. “Oh, he won’t like that at all.”',
					'It’s lighter than it looks. Something in it stops counting, and looks up at you.',
				);
				s.close();
				s.pin = null;
				await s.whisper('Outside, a great many people have started standing in the road.', 4);
				g.trade.door = d;
				let out = false;
				g.trade.leave();
				await s.until(() => (out ||= !g.home.at));
				stock(s, [
					['drum', 120],
					['shotgun', 40],
					['smg', 240],
				]);
				const list = [],
					C = { x: d.sx, z: d.sz };
				let wave = 0,
					next = 0.5;
				const spawn = (n) => {
					const a0 = Math.random() * 6.28;
					for (let k = 0; k < n; k++) {
						const a = a0 + k * 0.45,
							x = C.x + Math.cos(a) * 27,
							z = C.z + Math.sin(a) * 27,
							p = g.sb.combat.add(['p1', 'm1', 'f2', 'm5', 'f4'][k % 5], x, z, {
								team: 'double',
								weapon: ['bat', 'pistol', 'machete', 'smg', 'pistol', 'shotgun'][(k + wave) % 6],
								dye: '#e9e6dc',
								hp: 90,
								acc: 0.32,
							});
						p.mind.mad = p.mind.out = true;
						list.push(p);
					}
				};
				g.sb.gore.force = 'paint';
				s.goal(() => `Rub out the sketches: ${s.left(list)}${wave < 4 ? ', and more coming' : ' left'}`, {
					get x() {
						const p = list.find((q) => q.hp > 0 && !q.gone);
						return p ? p.pos.x : C.x;
					},
					get z() {
						const p = list.find((q) => q.hp > 0 && !q.gone);
						return p ? p.pos.z : C.z;
					},
					y: 2.4,
				});
				await s.until((dt) => {
					next -= dt;
					if (wave < 4 && (next < 0 || (wave && !s.left(list)))) {
						wave++;
						next = 15;
						spawn(3 + wave);
						if (wave === 3) g.emit('caption', 'They’ve all got the same shoes. He only knows how to draw one pair.', 4000);
					}
					more(s, 'drum', 60);
					more(s, 'smg', 150);
					return wave >= 4 && !s.left(list);
				});
				g.sb.gore.force = null;
				s.goal(null);
				await s.whisper('They don’t bleed. They run, in the rain, down into the drains.', 5);
			}),
			go([6, 64, -1.5], async (s) => {
				await back(
					s,
					'breakages',
					30,
					'He holds the bottle up to the light for a while.',
					'“That’s you, that is. Before the couch. You had better posture.”',
					'“He’ll come himself now. He’s got nobody left to hold the other end of the tape.”',
				);
			}),
		],
	},

	{
		title: 'The Surveyor',
		about: 'He would like you to stand very still.',
		money: 60,
		kit: [
			['railgun', 6],
			['rifle', 10],
			['smg', 8],
		],
		hour: 0.4,
		clouds: 0.3,
		fog: 0.08,
		at: [60, 4, 1.5],
		steps: [
			go(null, async (s) => {
				s.quiet = true;
				s.goal('Ride the gold lift to the top of the tower', { x: 68, z: 0, y: 2.6 });
				await s.until(() => s.g.focus.y > 150);
				s.goal(null);
				await s.wait(1);
				await s.whisper('From up here you can see the pencil lines. The whole city is on a grid. It always was.', 5);
				s.gift('railgun');
				await s.say('A note, tied on with thread', '“It wants something heavier than bullets. Mind the kick. M.”');
				s.close();
			}),
			go('roof', async (s) => {
				const g = s.g,
					h = s.home;
				s.quiet = true;
				if (g.focus.y < 150) s.place('roof');
				stock(s, [
					['railgun', 60],
					['rifle', 300],
				]);
				Object.assign(g.env, { sky: 'violet', stars: 3 });
				s.pin = 'study';
				const O = { x: 100, z: 0 },
					H0 = 145,
					boss = h.figure('m1', V(O.x, 0, O.z - 150), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: H0,
						solid: 1.2,
						fixed: true,
						hands: 1,
						dye: new THREE.Color(INK),
					}),
					b = barrage(s),
					at = (i, up = 0) => {
						const q = boss.bp;
						return q ? V(boss.pos.x + q[i * 3], boss.pos.y + q[i * 3 + 1] + up, boss.pos.z + q[i * 3 + 2]) : V(boss.pos.x, 225, boss.pos.z);
					},
					HP = 900,
					HP2 = 2600;
				g.shake = 1.2;
				g.audio.boom(30);
				await s.wait(2.6);
				s.face = { pos: V(O.x, 225, O.z - 150), h: 0 };
				const a = await s.say(SU, '“HOLD STILL, PLEASE. YOU’RE SMUDGING.”', ['Stop drawing.', 'What’s it for?']);
				await s.lines(
					SU,
					a
						? '“FOR? IT ISN’T FOR. IT’S JUST THAT EVERYONE KEEPS GETTING TO THE EDGE AND LOOKING SO DISAPPOINTED.”'
						: '“I CAN’T. HAVE YOU SEEN WHAT’S OUT THERE? NOTHING. NOBODY’S EVEN DONE THE SKY.”',
					'“YOU’D BE A LOVELY ONE TO HAVE BY THE HARBOR. LOOKING OUT.”',
				);
				s.close();
				const tools = [
						['The pencil', 17],
						['The ruler', 8],
						['The eye-piece', 4],
					].map(([n, i]) => ({ n, i, e: h.eye(at(i), 5.5, { keep: true, hp: HP }) })),
					heart = h.eye(at(2), 0.1, { keep: true, hp: 0 }),
					lines = [];
				const alive = () => tools.filter((q) => q.e.hp > 0);
				let t = 0,
					bolt = 3,
					ph = 1,
					ang = -Math.PI / 2,
					rule = 5;
				s.boss = {
					name: SU,
					hp: () => (ph < 2 ? 0.45 + (0.55 * tools.reduce((q, o) => q + Math.max(0, o.e.hp), 0)) / (HP * 3) : (0.45 * Math.max(0, heart.hp)) / HP2),
				};
				h.onEye = (e) => {
					const q = tools.find((o) => o.e === e);
					if (q && e.hp <= 0 && e.keep) {
						e.keep = false;
						e.life = 0.6;
						g.audio.glass(true);
						g.audio.boom(70);
						g.shake = 1.2;
						for (let k = 0; k < 4; k++) g.sb.gore.burst(e.pos.clone(), V((k - 2) * 0.4, 0.5, 0), 2.4);
						g.emit(
							'caption',
							{
								'The pencil': 'A pencil the size of a crane goes end over end into the harbor.',
								'The ruler': 'The ruler snaps. Every street in town twitches.',
								'The eye-piece': '“OH. OH, IT’S ALL SO ROUGH CLOSE UP.”',
							}[q.n],
							4200,
						);
					}
				};
				// A ruled line of light sweeps the roof: jump it
				const beam = () => {
					const G = new Geo();
					G.set({ color: '#7fd4ff', glow: 1.5 }).box(0, 0, 0, 36, 0.16, 0.2, { faces: 'nsewtb' });
					const m = prop(s, G, O.x, 188.38, O.z - 18);
					m.dir = Math.random() < 0.5 ? 1 : -1;
					m.ax = Math.random() < 0.5;
					m.k = -17;
					m.position.set(O.x, 188.38, O.z);
					if (m.ax) m.rotation.y = Math.PI / 2;
					lines.push(m);
					g.audio.tone('vehicles', 900, 0.5, 0.12, { to: 1500 });
				};
				s.goal(
					() =>
						ph < 2
							? `Take his instruments: ${alive()
									.map((q) => q.n.slice(4))
									.join(', ')}`
							: 'Finish the drawing for him',
					{
						get x() {
							return (ph < 2 ? alive()[0]?.e : heart)?.pos.x ?? O.x;
						},
						get z() {
							return (ph < 2 ? alive()[0]?.e : heart)?.pos.z ?? O.z;
						},
						get y() {
							return ((ph < 2 ? alive()[0]?.e : heart)?.pos.y ?? 130) + 6;
						},
					},
				);
				await s.until((dt) => {
					t += dt;
					bolt -= dt;
					rule -= dt;
					ang += dt * (ph < 2 ? 0.045 : 0.09);
					const r = ph < 2 ? 150 : 125;
					boss.pos.set(O.x + Math.cos(ang) * r, 0, O.z + Math.sin(ang) * r);
					boss.yaw = Math.atan2(-(O.x - boss.pos.x), -(O.z - boss.pos.z));
					boss.move = 0.35;
					boss.phase += dt * 0.9;
					if (Math.floor(t / 3.4) !== Math.floor((t - dt) / 3.4)) {
						g.audio.boom(140);
						g.shake = Math.max(g.shake || 0, 0.25);
					}
					for (const q of tools) if (q.e.keep) q.e.pos.copy(at(q.i, q.i === 4 ? 8 : 0)).add(V(Math.sin(boss.yaw) * -20, 0, Math.cos(boss.yaw) * -20));
					if (ph === 1 && !alive().length) {
						ph = 2;
						heart.r = 9;
						heart.hp = heart.max = HP2;
						g.emit('caption', '“THEN I’LL DO IT FREEHAND.”', 4000);
					}
					heart.pos.copy(at(2, 34)).add(V(Math.sin(boss.yaw) * -30, 0, Math.cos(boss.yaw) * -30));
					if (bolt < 0) {
						bolt = ph < 2 ? 1.9 : 1.25;
						const from = ph < 2 ? alive()[Math.floor(Math.random() * alive().length)]?.e : heart;
						if (from) b.fire(from.pos, { n: ph < 2 ? 3 : 5, speed: 34, r: 0.6, spread: 0.045, dmg: 11, lead: 0.6 });
					}
					if (rule < 0) {
						rule = ph < 2 ? 6 : 3.6;
						beam();
					}
					for (const m of [...lines]) {
						m.k += dt * (ph < 2 ? 8 : 10.5);
						const p = m.k * m.dir;
						m.ax ? (m.position.x = O.x + p) : (m.position.z = O.z + p);
						const off = Math.abs((m.ax ? g.focus.x - O.x : g.focus.z - O.z) - p);
						if (off < 0.5 && g.focus.y < 188.72 && !(m.hit > t)) {
							m.hit = t + 1;
							g.sb.hurt(16, m.position);
							g.shake = 0.7;
						}
						if (m.k > 17) {
							m.visible = false;
							lines.splice(lines.indexOf(m), 1);
						}
					}
					b.step(dt);
					if (g.focus.y < 150 && !g.sb.out) {
						g.phys.stream(O.x, 8);
						g.walker.teleport(O.x, 188.2, 8);
						g.sb.hurt(12);
					}
					more(s, 'railgun', 16);
					more(s, 'rifle', 120);
					return ph === 2 && heart.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				s.goal(null);
				for (const m of lines) m.visible = false;
				heart.keep = false;
				heart.life = 1;
				await s.whisper('He folds up. Along the creases, neatly, in eighths.', 4.5);
				boss.keep = boss.scripted = false;
				boss.life = 0;
				s.pin = null;
				await s.whisper('What’s left is a map. It’s the right size. It has a small x on it, and the x is you.', 5.5);
			}),
			go([60, 4, 1.5], async (s) => {
				s.quiet = true;
				s.mirrow.ghost = 0.35;
				await s.meet('Take the map to Mirrow');
				const a = await s.say(M, '“Will you keep it, or shall I?”', ['Keep it.', 'You have it.']);
				await s.lines(
					M,
					a ? '“I’ll only lose it.”  He folds it into his sleeve anyway.' : '“Good. You’ll want to know the way home, one of these nights.”',
					'“It can stay how it is. The beach was nice. He only wanted somebody to look at it.”',
					'He puts the needle away. You can see the park through his hand.',
				);
				s.pay(40, 'four corners');
				s.mirrow.ghost = 0;
				s.close();
			}),
		],
	},
];
```

### A3. nights.js: chapters 13 to 17

The missing hour.

```js
import { V, M, go, gone, barrage, prop, hoop, slab, mark, clear, BETWEEN as B, THREE, Geo, L, groundAt } from './bits.js';

const CL = 'The Night Clerk',
	AR = 'The Archivist',
	GREY = '#8b8f98',
	PAPER = { color: '#f1ead8', rough: 0.9 },
	STEEL = { color: '#5d6a63', layer: L.metal, metal: 0.35, rough: 0.5 },
	BRASS = { color: '#d9a83a', metal: 0.7, rough: 0.3 };
const arm = (s, list) => {
		const v = s.g.sb.guns.inv;
		for (const [id, n] of list) {
			s.need(id);
			if ((v.ammo[id] || 0) < n) v.ammo[id] = n;
		}
	},
	more = (s, id, n) => {
		const v = s.g.sb.guns.inv;
		if (v.have[id] && !v.ammo[id] && !v.mag[id]) v.ammo[id] = n;
	};
const back = async (s, why, pay, ...said) => {
	s.quiet = true;
	await s.meet('Go back to Mirrow');
	await s.lines(M, ...said);
	s.pay(pay, why);
	s.close();
};
/** A filing cabinet: four drawers with brass handles and a label each. Origin at the middle of its base. */
const cabinet = (G = new Geo(), x = 0, y = 0, z = 0, k = 1, rot = 0) => {
	const c = Math.cos(rot),
		q = Math.sin(rot),
		at = (a, b) => [x + a * c + b * q, z - a * q + b * c],
		bx = (m, a, yy, b, w, h, d) => {
			const [X, Z] = at(a * k, b * k);
			G.set(m).box(X, y + yy * k, Z, w * k, h * k, d * k, { faces: 'nsewtb', rot });
		};
	bx(STEEL, 0, 0, 0, 0.5, 1.36, 0.62);
	for (let i = 0; i < 4; i++) {
		const h = 0.05 + i * 0.325;
		bx({ ...STEEL, color: '#6d7b73' }, 0, h, 0.313, 0.45, 0.3, 0.018);
		bx(BRASS, 0, h + 0.1, 0.335, 0.15, 0.022, 0.03);
		bx(BRASS, 0, h + 0.185, 0.325, 0.13, 0.062, 0.008);
		bx(PAPER, 0, h + 0.193, 0.331, 0.112, 0.046, 0.004);
		bx({ color: '#3a3f55' }, -0.012, h + 0.213, 0.334, 0.06, 0.007, 0.002);
	}
	return G;
};
/** The desk that is only there at three: a lamp, a bell and a great deal of paper. */
const desk = () => {
	const G = new Geo(),
		wood = { color: '#5a3320', layer: L.wood, rough: 0.45 },
		b = (m, x, y, z, w, h, d, rot = 0) => G.set(m).box(x, y, z, w, h, d, { faces: 'nsewtb', rot });
	b(wood, 0, 0.72, 0, 1.9, 0.06, 0.85);
	b({ color: '#1f4a3a', rough: 0.8 }, 0, 0.781, 0.02, 1.2, 0.004, 0.55);
	for (const s of [-1, 1]) {
		b(wood, s * 0.68, 0, 0, 0.46, 0.72, 0.78);
		for (let k = 0; k < 3; k++) {
			b({ ...wood, color: '#6d4028' }, s * 0.68, 0.06 + k * 0.22, -0.395, 0.4, 0.19, 0.02);
			b(BRASS, s * 0.68, 0.14 + k * 0.22, -0.415, 0.1, 0.018, 0.02);
		}
	}
	b(wood, 0, 0.2, 0.36, 1.0, 0.5, 0.03);
	for (let k = 0; k < 14; k++) b(PAPER, -0.62 + (k % 2) * 0.012, 0.784 + k * 0.012, 0.1, 0.22, 0.01, 0.3, (k * 1.7) % 0.3);
	for (let k = 0; k < 6; k++) b(PAPER, 0.35, 0.784 + k * 0.006, 0.12, 0.21, 0.004, 0.3, 0.3 - k * 0.07);
	G.set(BRASS).tube([0.72, 0.785, -0.05], [0.72, 0.8, -0.05], 0.1, 0.09, 20).tube([0.72, 0.8, -0.05], [0.72, 1.14, -0.05], 0.013, 0.013, 10);
	G.set({ color: '#1f8a5b', glow: 0.7, rough: 0.2 }).tube([0.52, 1.17, -0.05], [0.92, 1.17, -0.05], 0.075, 0.075, 16);
	G.set(BRASS).tube([-0.22, 0.785, 0.24], [-0.22, 0.83, 0.24], 0.055, 0.03, 18).tube([-0.22, 0.83, 0.24], [-0.22, 0.845, 0.24], 0.008, 0.008, 8);
	return G;
};
/** Sheets of paper going up in the air. */
const flurry = (g, p, n = 14) => {
	for (let k = 0; k < n; k++)
		g.parts.puff(p.x, p.y + 0.4, p.z, (Math.random() - 0.5) * 3, 1 + Math.random() * 2.5, (Math.random() - 0.5) * 3, 0.09, 0.95, 1.4, 0, 0.8, 0.4);
};
const claims = (s, x, z, n, r = 16, hp = 95) => {
	const a0 = Math.random() * 6.28;
	return Array.from({ length: n }, (_, k) => {
		const a = a0 + k * 0.55,
			p = s.g.sb.combat.add(['m1', 'f4', 'm5', 'f2'][k % 4], x + Math.cos(a) * r, z + Math.sin(a) * r, {
				team: 'double',
				weapon: ['pistol', 'bat', 'smg', 'pistol', 'shotgun'][k % 5],
				dye: GREY,
				hp,
				acc: 0.34,
			});
		p.mind.mad = p.mind.out = true;
		return p;
	});
};

/** Every night, the hour between three and four goes missing. Somebody has been filing it. */
export const NIGHTS = [
	{
		title: 'Lost Property',
		about: 'The office is only open when it’s three.',
		money: 40,
		kit: [
			['smg', 8],
			['pistol', 6],
		],
		hour: 2.95,
		clouds: 0.55,
		fog: 0.22,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“Pass me the—” He holds his fingers a little apart. “For soup. It’s round at one end.”',
					['You', '“A spoon?”'],
					'“Is it? I’ll take your word. I had that one yesterday.”',
				);
				const a = await s.say(M, '“What time did you go to sleep last night?”', ['About three.', 'I don’t remember.']);
				await s.lines(
					M,
					a
						? '“No. Nobody does. There’s a reason for that.”'
						: '“And you woke up at four. So did everybody. Funny, isn’t it. Where’s the one in the middle?”',
					'“An hour’s gone missing. Every night, the same one. All the small things people drop in it go too, and I’ve got a great many small things.”',
					'“There’s an office. It’s only open when it’s three. Ask at the desk, and don’t sign anything in ink.”',
				);
				s.close();
			}),
			go([38, -44, 0.2], async (s) => {
				const g = s.g;
				s.quiet = true;
				g.env.hour = 3;
				Object.assign(g.env, { sky: 'violet', fog: 0.26 });
				arm(s, [
					['smg', 240],
					['pistol', 60],
				]);
				const D = { x: 26, z: -66 },
					y = groundAt(D.x, D.z);
				prop(s, desk(), D.x, y, D.z);
				for (let k = 0; k < 7; k++) prop(s, cabinet(), D.x - 2.4 + k * 0.8, y, D.z - 2.2);
				s.home.lamp = { x: D.x + 0.7, y: y + 1.5, z: D.z + 0.4, color: '#bfffd8', power: 9 };
				const c = s.person('f4', D.x, D.z - 0.95, Math.PI, { dye: new THREE.Color('#3a5a4a') });
				s.goal('Find the desk in the square', { x: D.x, z: D.z, y: 2.6 });
				await s.use(V(D.x, y, D.z + 1.1), 'Ring the bell', 2.6);
				s.goal(null);
				g.audio.chime();
				s.face = c;
				const a = await s.say(CL, '“Lost Property. Name, please, and the date you last had it.”', ['It’s for a friend.', 'I’ve lost an hour.']);
				await s.lines(
					CL,
					a ? '“Everyone’s lost that one, dear. It’s very popular.”' : '“It always is. They never come themselves.”',
					'“A word, was it? Words are in the back. I can’t go in the back while there’s returns outstanding.”',
					'“Four items, gone wandering. They’re out there making a noise. Bring them in before four, or we close, and you’ll have been a dream.”',
				);
				s.close();
				const item = {
					umbrella: () => {
						const G = new Geo();
						for (let k = 0; k < 8; k++) {
							const a0 = k * 0.7854,
								a1 = a0 + 0.7854;
							G.set({ color: k % 2 ? '#e0457a' : '#ffd23f', glow: 0.35, rough: 0.6 })
								.quad([Math.cos(a0) * 0.55, 0.62, Math.sin(a0) * 0.55], [Math.cos(a1) * 0.55, 0.62, Math.sin(a1) * 0.55], [0, 0.92, 0], [0, 0.92, 0])
								.quad(
									[Math.cos(a1) * 0.55, 0.62, Math.sin(a1) * 0.55],
									[Math.cos(a0) * 0.55, 0.62, Math.sin(a0) * 0.55],
									[0, 0.915, 0],
									[0, 0.915, 0],
								);
						}
						G.set({ color: '#2a1a14' }).tube([0, 0, 0], [0, 0.98, 0], 0.014, 0.014, 8);
						return G;
					},
					shoe: () => {
						const G = new Geo(),
							r = { color: '#d8262c', glow: 0.35, rough: 0.25 };
						G.set(r)
							.sphere(0, 0.09, 0.07, 0.085, 14, 0.8)
							.tube([0, 0.05, -0.17], [0, 0.07, 0.07], 0.06, 0.078, 14)
							.tube([0, 0.05, -0.17], [0, 0.24, -0.17], 0.062, 0.07, 14);
						G.set({ color: '#17191b' }).box(0, 0, -0.03, 0.14, 0.03, 0.34, { faces: 'nsewtb' });
						for (let k = 0; k < 4; k++)
							G.set({ color: '#ffffff', glow: 0.3 }).tube(
								[-0.045, 0.15 - k * 0.012, -0.05 + k * 0.03],
								[0.045, 0.15 - k * 0.012, -0.04 + k * 0.03],
								0.007,
								0.007,
								5,
							);
						return G;
					},
					jar: () => {
						const G = new Geo();
						G.set({ color: '#ffb84a', glow: 1.1 }).sphere(0, 0.19, 0, 0.1, 14);
						G.set({ color: '#bfe4ea', rough: 0.05, metal: 0.3 })
							.tube([0, 0, 0], [0, 0.04, 0], 0.13, 0.13, 20)
							.tube([0, 0.32, 0], [0, 0.38, 0], 0.11, 0.09, 20);
						G.set(BRASS).tube([0, 0.38, 0], [0, 0.42, 0], 0.095, 0.095, 20);
						for (let k = 0; k < 8; k++)
							G.set({ color: '#bfe4ea', rough: 0.05, metal: 0.3 }).tube(
								[Math.cos(k * 0.785) * 0.13, 0.04, Math.sin(k * 0.785) * 0.13],
								[Math.cos(k * 0.785) * 0.12, 0.33, Math.sin(k * 0.785) * 0.12],
								0.006,
								0.006,
								5,
							);
						return G;
					},
					balloon: () => {
						const G = new Geo();
						G.set({ color: '#4ad0ff', glow: 0.4, rough: 0.15 }).sphere(0, 1.6, 0, 0.3, 20, 1.2).tube([0, 1.2, 0], [0, 1.25, 0], 0.035, 0.01, 8);
						G.set({ color: '#ffffff' }).tube([0, 0.1, 0], [0, 1.2, 0], 0.005, 0.005, 5);
						return G;
					},
				};
				const T = [
						['umbrella', 'Pick up the umbrella', [-58, -40], 'It opens by itself and says, quite clearly, “Not indoors.”', 392],
						['shoe', 'Pick up the shoe', [58, 40], 'It’s still running. It takes you a few steps the way it was going.', 294],
						['jar', 'Pick up the jar', [142, -58], 'Somebody’s laugh, from a kitchen, a long time ago. It’s catching.', 523],
						['balloon', 'Take the string', [58, -142], 'It pulls towards somebody who is grown up now.', 659],
					].map(([id, text, [x, z], line, f]) => {
						const p = g.walker.clear(x, 0.3, z),
							yy = groundAt(p.x, p.z);
						return { id, text, x: p.x, z: p.z, y: yy, line, f, m: prop(s, item[id](), p.x, yy + 0.02, p.z), beep: 0 };
					}),
					left = () => T.filter((q) => !q.got),
					near = () => left().sort((p, q) => Math.hypot(p.x - g.focus.x, p.z - g.focus.z) - Math.hypot(q.x - g.focus.x, q.z - g.focus.z))[0] || T[0],
					list = [];
				const lose = () =>
					g.emit('blackout', () => {
						s.again();
						g.emit('toast', 'Four o’clock. You wake up with your hand out, holding nothing.', 4500);
					});
				s.clock = { left: 330, over: lose };
				let done = 0;
				s.goal(() => `Find what’s wandered off, by ear: ${T.length - left().length} of 4`, {
					get x() {
						const q = near();
						return q.x + Math.sin(q.x) * 12;
					},
					get z() {
						const q = near();
						return q.z + Math.cos(q.z) * 12;
					},
					y: 3.4,
				});
				const take = async (q) => {
					await s.use(V(q.x, q.y, q.z), q.text, 2.2);
					q.got = true;
					q.m.visible = false;
					done++;
					g.audio.chime();
					g.sb.sparkle(V(q.x, q.y + 0.6, q.z), 24);
					g.emit('caption', q.line, 4600);
					if (done >= 2) {
						list.push(...claims(s, q.x, q.z, 2 + done));
						if (done === 2) setTimeout(() => s.on && g.emit('caption', '“Those are filed, sir. Put them down.”', 3600), 4700);
					}
				};
				for (const q of T) take(q).catch(() => {});
				await s.until((dt) => {
					for (const q of left()) {
						q.m.rotation.y += dt * 1.2;
						q.m.position.y = q.y + 0.04 + Math.abs(Math.sin(s.t * 3 + q.x)) * 0.09;
						q.beep -= dt;
						const d = Math.hypot(q.x - g.focus.x, q.z - g.focus.z);
						if (d < 70 && q.beep < 0) {
							q.beep = 0.35 + d * 0.028;
							const v = 0.03 + 0.16 * (1 - d / 70);
							g.audio.tone('music', q.f, 0.25, v, { type: 'triangle', to: q.f * 1.02, attack: 0.01 });
							g.audio.tone('music', q.f * 1.5, 0.3, v * 0.6, { type: 'sine', to: q.f * 1.5, attack: 0.05 });
						}
					}
					more(s, 'smg', 150);
					return !left().length;
				});
				s.clock = null;
				if (s.left(list)) await clear(s, list, 'Turn down the claims men', D);
				s.goal('Hand it all in', { x: D.x, z: D.z, y: 2.6 });
				await s.use(V(D.x, y, D.z + 1.1), 'Ring the bell', 2.6);
				s.goal(null);
				s.face = c;
				await s.lines(
					CL,
					'“One umbrella, opinionated. One shoe. One laugh. One balloon. You’re very thorough.”',
					'“And here’s your word. Hold it by the edges, it’s still warm.”',
					'“You didn’t hear it from me, but they don’t go in the back any more. They go on the bus.”',
				);
				s.close();
				g.audio.bubble?.();
				await s.whisper('You say it to yourself all the way home, so as not to spill it.', 4.4);
			}),
			go([6, 64, -1.5], async (s) => {
				s.g.env.hour = 4.1;
				await back(
					s,
					'one word, returned',
					30,
					'“Spoon,” you say.',
					'“Spoon!”  He’s delighted. He says it several more times, to different parts of the park.',
					'“A bus, was it. Then it’s got a stop. And if it’s got a stop it’s got a driver, and I happen to know he’s been filed.”',
				);
			}),
		],
	},

	{
		title: 'The Night Bus',
		about: 'Everybody on it has already got off.',
		money: 40,
		kit: [
			['smg', 10],
			['pistol', 6],
		],
		hour: 3.05,
		clouds: 0.7,
		fog: 0.2,
		rain: 0.25,
		at: [38, 22, 1.2],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“It takes the hour out of town, a few people at a time. It needs a driver tonight. You’ll do. You’ve got the face for it.”',
					'“Stop where they’re standing. Let them on. They won’t have change.”',
					'“If there’s one with nothing under the hat, keep the doors shut. He’s an inspector.”',
				);
				s.close();
			}),
			go([42, 22, 1.2], async (s) => {
				const g = s.g,
					h = s.home;
				s.quiet = true;
				g.env.sky = 'violet';
				const c = g.fleet.add('bus', 45, 0.1, 30, 0, 'parked');
				c.tint.set('#2f3f8a');
				g.clearSpot(c);
				s.ride = c;
				s.goal('Get in the bus', { x: 45, z: 30, y: 3.6 });
				await s.until(() => g.car === c);
				s.pin = 'joint';
				const sign = () => {
					const G = new Geo();
					G.set({ color: '#c9ced0', metal: 0.6, rough: 0.35 }).tube([0, 0, 0], [0, 2.7, 0], 0.035, 0.035, 10);
					G.set({ color: '#2f3f8a', rough: 0.4 }).box(0.24, 2.05, 0, 0.5, 0.62, 0.05, { faces: 'nsewtb' });
					G.set({ color: '#ffd84a', glow: 1.1 }).box(0.24, 2.36, 0, 0.38, 0.2, 0.06, { faces: 'nsewtb' });
					return G;
				};
				const P = [
					[50, -14, 0, 'Three people in one coat get on. They pay for two.'],
					[50, -114, 0, 'A woman carrying her own reflection. She gives it the window seat.'],
					[50, -214, 0, 'A brass band, asleep. They get on in tune.'],
					[-50, -186, 1, 'Nobody gets on. The bus sinks a little, as if they had.'],
					[-50, -86, 1, 'A child with a balloon-shaped gap in her hand. She waves at you as if you’d know.'],
				].map(([x, z, side, line], i) => {
					const px = side ? x - 11 : x + 11;
					prop(s, sign(), px, 0.15, z);
					const folk = Array.from({ length: 3 }, (_, k) =>
						h.figure(['f1', 'm3', 'f5', 'm5', 'f2'][(i + k) % 5], V(px + (side ? -0.8 : 0.8), 0.15, z - 1.4 + k * 1.3), {
							scripted: true,
							keep: true,
							life: 1e6,
							solid: 0.55,
							fixed: true,
							yaw: side ? -1.57 : 1.57,
						}),
					);
					return { x, z, line, folk };
				});
				let k = 0,
					still = 0;
				const lose = () =>
					g.emit('blackout', () => {
						s.again();
						g.emit('toast', 'You’re late, and so is the night. Go again.', 4500);
					});
				s.clock = { left: 60, over: lose };
				s.goal(() => `Pull up at the bus stops: ${k} of ${P.length}`, {
					get x() {
						return P[Math.min(k, 4)].x;
					},
					get z() {
						return P[Math.min(k, 4)].z;
					},
					y: 4.6,
				});
				while (k < P.length) {
					const q = P[k];
					still = 0;
					await s.until((dt) => {
						const d = Math.hypot(g.focus.x - q.x, g.focus.z - q.z),
							v = Math.abs(g.car?.drive?.speed || 0);
						still = g.car === c && d < 13 && v < 1.2 ? still + dt : 0;
						return still > 0.8;
					});
					g.audio.hit('steps', 420, 0.7, 0.4, 0.6);
					for (const f of q.folk) {
						f.keep = f.scripted = false;
						f.life = 0.4;
						g.sb.sparkle(f.pos, 10);
					}
					g.audio.chime();
					g.emit('caption', q.line, 4400);
					k++;
					if (s.clock) s.clock.left = Math.min(75, s.clock.left + 34);
				}
				s.clock = null;
				s.goal(null);
				await s.wait(1.6);
				const T = h.figure('m6', V(-50, 0, -40), {
					scripted: true,
					keep: true,
					life: 1e6,
					h: 1.35,
					solid: 1.1,
					fixed: true,
					yaw: Math.PI,
					dye: new THREE.Color('#17131c'),
				});
				s.face = null;
				g.emit('caption', 'There’s one more, standing in the road. There’s nothing under the hat.', 4200);
				await s.wait(2.4);
				const o = await s.say('The Inspector', '“DOORS, DRIVER.”', ['Open the doors', 'Put your foot down']);
				s.close();
				if (!o) {
					await s.whisper('He sits down behind you. You hear a small, neat click, and every seat behind you is empty.', 4.6);
					g.emit('caption', 'No. Not empty. They’re holding on. Drive.', 3600);
				}
				T.keep = T.scripted = false;
				T.life = 0.6;
				// He wants to look at everybody's tickets. He can't get on while the wheels are going round.
				let hold = 0,
					slow = 0,
					wave = 2,
					n = 0;
				const LEN = 38,
					list = [];
				s.boss = { name: 'The Inspector', hp: () => 1 - hold / LEN };
				s.goal(() => (slow > 0.8 ? 'FASTER. He’s at the doors' : `Keep the bus moving: ${Math.max(0, Math.ceil(LEN - hold))} s`), {
					get x() {
						return g.focus.x < 0 ? -50 : 50;
					},
					get z() {
						return g.focus.z > -300 ? -400 : 0;
					},
					y: 4,
				});
				await s.until((dt) => {
					const v = g.car === c ? Math.abs(c.drive.speed) : 0;
					if (v > 8) {
						hold += dt;
						slow = Math.max(0, slow - dt * 2);
					} else slow += dt;
					wave -= dt;
					if (slow > 0.4) {
						T.life = 1;
						T.keep = true;
						T.pos.set(g.focus.x + Math.cos(s.t) * 2.6, 0, g.focus.z + Math.sin(s.t) * 2.6);
						T.ghost = Math.min(1, slow / 3);
					}
					if (slow > 6) {
						lose();
						return false;
					}
					if (wave < 0) {
						wave = 6;
						const f = c.fwd,
							x = g.focus.x + f.x * 60,
							z = g.focus.z + f.z * 60;
						if (n++ < 5)
							for (let q = 0; q < 2; q++) {
								const p = g.sb.combat.add(['m1', 'm5'][q], x + (q ? 3 : -3), z, { team: 'double', weapon: 'pistol', dye: GREY, hp: 70, acc: 0.2 });
								p.mind.mad = p.mind.out = true;
								list.push(p);
							}
						if (n === 2) g.emit('caption', '“Request stop,” says somebody, politely, from the roof.', 3400);
						if (n === 5) g.emit('caption', 'The brass band has woken up. It’s helping.', 3400);
					}
					return hold >= LEN;
				});
				T.keep = false;
				T.life = 0;
				s.boss = null;
				s.goal(null);
				await s.whisper('In the mirror he gets smaller, and then neater, and then he’s a full stop.', 4.6);
				await s.black(() => {
					g.leaveCar(true);
					s.pin = null;
					g.sb.combat.clear('double');
					s.place([8, -600, 0]);
				});
				await s.whisper('End of the line. They file past you, down the beach, and into the dark, and one of them puts something in your hand.', 5.4);
				await s.say('A ticket punch', 'It makes a hole the shape of a small moon. On the side it says PROPERTY OF THE ARCHIVE.');
				s.close();
			}),
			go([6, 64, -1.5], async (s) => {
				await back(
					s,
					'the fares',
					30,
					'He looks at the hole in the ticket for a long time, and then through it.',
					'“The Archive. Oh dear. I thought she’d retired.”',
					'“She keeps things. Anything that’s dropped. She used to wait until it hit the ground.”',
					'His hat lifts gently off his head, and stays there. “Ah,” he says. “Hold on to something.”',
				);
			}),
		],
	},

	{
		title: 'Gravity’s Night Off',
		about: 'Somebody has filed “down”.',
		money: 40,
		kit: [
			['smg', 10],
			['bullpup', 8],
		],
		hour: 3.1,
		clouds: 0.25,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				s.float = { grav: 0.3, leap: 2.2 };
				s.undo = () => {
					s.float = null;
				};
				s.mirrow.ghost = 0;
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“Don’t jump. Well. Do, it’s rather nice. But don’t mean it.”',
					'“She’s filed ‘down’. It’ll be under D. You can see the cabinet from here, look, up past the lamp-posts.”',
					'“People’s things are going up to it already. If you’re quick you can use them for stairs.”',
				);
				s.gift('bullpup');
				s.close();
			}),
			go([4, 40, 0], async (s) => {
				const g = s.g,
					h = s.home;
				s.quiet = true;
				s.float = { grav: 0.32, leap: 2.1 };
				s.undo = () => {
					s.float = null;
				};
				arm(s, [
					['bullpup', 300],
					['smg', 240],
				]);
				Object.assign(g.env, { sky: 'violet', stars: 3 });
				s.pin = 'joint';
				// Everything that's floated off, in a long spiral over the park; the last step faces the gap in the cabinets
				const N = 17,
					C = { x: 0, z: 18 },
					at = (k) => {
						const a = k * 0.4659 + 0.4,
							r = 14;
						return [C.x + Math.cos(a) * r, 1.4 + k * 2.45, C.z + Math.sin(a) * r];
					},
					wood = { color: '#7a5233', layer: L.wood, rough: 0.55 },
					things = [
						() => {
							const G = new Geo();
							G.set(wood).box(0, -0.12, 0, 3.2, 0.12, 1.8, { faces: 'nsewtb' });
							for (const [a, b] of [
								[-1.4, -0.7],
								[1.4, -0.7],
								[-1.4, 0.7],
								[1.4, 0.7],
							])
								G.set(wood).box(a, -0.9, b, 0.1, 0.8, 0.1, { faces: 'nsewtb' });
							return [G, 3.2, 1.8];
						},
						() => {
							const G = new Geo(),
								q = { color: '#a3325a', layer: L.plaster, rough: 0.95 };
							G.set(q).box(0, -0.45, 0, 3, 0.45, 1.5, { faces: 'nsewtb' }).box(0, -0.3, -0.85, 3, 1.0, 0.25, { faces: 'nsewtb' });
							for (const s2 of [-1, 1]) G.set(q).box(s2 * 1.6, -0.4, 0, 0.25, 0.75, 1.6, { faces: 'nsewtb' });
							return [G, 3, 1.5];
						},
						() => {
							const G = new Geo();
							G.set({ color: '#d8323a', rough: 0.35 }).box(0, -0.09, 0, 2.6, 0.09, 1.5, { faces: 'nsewtb' });
							for (let k = 0; k < 4; k++)
								G.set({ color: '#a3202a', rough: 0.4 }).box(-0.62 + (k % 2) * 1.24, -0.001, k > 1 ? 0.36 : -0.36, 1.0, 0.012, 0.52, {
									faces: 'nsewt',
								});
							G.set(BRASS).sphere(1.1, 0.03, 0.1, 0.06, 12);
							return [G, 2.6, 1.5];
						},
						() => {
							const G = new Geo();
							for (let k = 0; k < 4; k++) cabinet(G, -0.9 + k * 0.6, -1.36, 0);
							return [G, 2.5, 0.7];
						},
						() => {
							const G = new Geo();
							G.set({ color: '#e8e4d8', layer: L.tile, rough: 0.3 }).tube([0, -0.5, 0], [0, 0, 0], 1.1, 1.25, 26);
							G.set({ color: '#4fb3e6', glow: 0.25, rough: 0.05 }).tube([0, -0.02, 0], [0, 0.005, 0], 1.0, 1.0, 26);
							return [G, 2.1, 2.1];
						},
					];
				const S = Array.from({ length: N }, (_, k) => {
						const [x, y, z] = at(k),
							[G, w, d] = things[(k * 3) % 5]();
						G.set({ color: '#ffd39a', glow: 1.1 }).box(0, -0.1, 0, w + 0.08, 0.05, d + 0.08, { faces: 'nsew' });
						const m = slab(s, G, x, y, z, w * 1.55, 0.3, d * 1.7, k * 1.3);
						m.scale.set(1.55, 1.2, 1.7);
						return { m, x, y, z };
					}),
					TOP = V(C.x, 1.4 + N * 2.45 + 0.8, C.z);
				{
					const G = new Geo();
					G.set({ color: '#6f8579', layer: L.metal, metal: 0.1, rough: 0.6, glow: 0.05 }).box(0, -0.5, 0, 21, 0.5, 21, { faces: 'nsewtb', seg: 2 });
					G.set({ color: '#ffd39a', glow: 1.1 }).box(0, -0.12, 0, 21.1, 0.07, 21.1, { faces: 'nsew' });
					for (let k = 0; k < 40; k++) {
						const a = Math.floor(k / 10),
							b = -9.9 + (k % 10) * 2.2,
							[x, z, r] = a === 0 ? [b, -10.1, 0] : a === 1 ? [b, 10.1, Math.PI] : a === 2 ? [-10.1, b, Math.PI / 2] : [10.1, b, -Math.PI / 2];
						if (a === 1 && k % 10 > 2 && k % 10 < 7) continue;
						cabinet(G, x, 0, z, 1.1, r);
					}
					slab(s, G, TOP.x, TOP.y, TOP.z, 21, 0.5, 21);
				}
				let best = 0,
					foot = null;
				const next = () => S[S.indexOf(foot) + 1];
				s.goal(() => `Climb to the cabinet in the sky: ${Math.max(0, Math.round(TOP.y - g.focus.y))} m to go`, {
					get x() {
						return next() ? next().x : TOP.x;
					},
					get z() {
						return next() ? next().z : TOP.z + 6;
					},
					get y() {
						return (next()?.y ?? TOP.y) + 1;
					},
				});
				await s.until(() => {
					const f = g.focus;
					if (g.walker.grounded && f.y > 1) foot = S.find((o) => Math.abs(o.y - f.y) < 0.4 && Math.hypot(o.x - f.x, o.z - f.z) < 3.6) || foot;
					if (foot && f.y < foot.y - 5) {
						g.walker.teleport(foot.x, foot.y + 0.3, foot.z);
						g.audio.whoosh();
						g.emit('caption', 'You fall for a while, and then you’re back where you were. Down isn’t in tonight.', 3400);
					}
					const k = Math.floor((f.y / TOP.y) * 4);
					if (k > best) {
						best = k;
						g.emit(
							'caption',
							[
								'',
								'A dog goes past, asleep, still on its lead.',
								'From here you can see everybody’s hats.',
								'It’s quiet. Somebody’s dinner drifts by, keeping warm.',
								'',
							][k] || '',
							3800,
						);
					}
					return g.focus.y > TOP.y - 0.3 && Math.hypot(g.focus.x - TOP.x, g.focus.z - TOP.z) < 10.5;
				});
				s.goal(null);
				s.float = { grav: 0.42, leap: 1.7 };
				await s.whisper('One cabinet stands in the middle, very large. All of its drawers are breathing.', 4.2);
				const K = 6.4,
					big = slab(s, cabinet(new Geo(), 0, 0, 0, K), TOP.x, TOP.y, TOP.z - 5.5, 0.5 * K, 1.36 * K * 2, 0.62 * K),
					front = TOP.z - 5.5 + 0.32 * K,
					Q = Array.from({ length: 4 }, (_, k) => ({
						k,
						left: 330,
						e: h.eye(V(TOP.x, TOP.y + (0.2 + k * 0.325) * K, front), 0.82, { keep: true, hp: 0 }),
						out: 0,
					})),
					b = barrage(s);
				let open = null,
					t = 1.4,
					bolt = 1,
					said = 0;
				void big;
				g.audio.boom(40);
				g.shake = 0.8;
				const alive = () => Q.filter((q) => q.left > 0);
				s.boss = { name: 'D to F', hp: () => Q.reduce((a, q) => a + Math.max(0, q.left), 0) / 1320 };
				h.onEye = (e) => {
					const q = Q.find((o) => o.e === e);
					if (!q) return;
					q.left = e.hp;
					if (e.hp <= 0 && e.keep) {
						e.keep = false;
						e.life = 0.5;
						q.left = 0;
						g.audio.glass(true);
						flurry(g, e.pos, 26);
						g.emit('hitmark', 2);
						if (open === q) open = null;
						t = 0.7;
						g.emit(
							'caption',
							['F: feathers, falling, first times.', 'E: echoes, elbows, evenings.', 'D: dust, dogs, doubts.', 'D again. It’s a big letter.'][
								said++ % 4
							],
							3200,
						);
					}
				};
				s.goal(() => `Shoot into the open drawer: ${alive().length} left`, { x: TOP.x, z: TOP.z - 4, y: TOP.y + 9.6 });
				await s.until((dt) => {
					t -= dt;
					bolt -= dt;
					if (t < 0) {
						if (open) {
							open.e.hp = 0;
							open = null;
							t = 0.8;
							g.audio.hit('steps', 300, 0.8, 0.3, 0.8);
						} else {
							const L2 = alive();
							open = L2[Math.floor(Math.random() * L2.length)];
							if (open) {
								open.e.hp = open.left;
								t = 3.4 - (4 - L2.length) * 0.45;
								g.audio.hit('steps', 500, 0.8, 0.35, 0.8);
							}
						}
					}
					for (const q of Q) {
						q.out += ((q === open ? 1 : 0) - q.out) * Math.min(1, dt * 7);
						if (q.e.keep) {
							q.e.pos.z = front - 0.6 + q.out * 1.35;
							q.e.r = 0.2 + 0.68 * q.out;
						}
					}
					if (bolt < 0 && open && open.out > 0.8) {
						bolt = 0.62;
						b.fire(V(open.e.pos.x, open.e.pos.y, front + 1), { n: 3, speed: 11, spread: 0.2, dmg: 8, r: 0.26 });
						flurry(g, open.e.pos, 3);
					}
					b.step(dt);
					if (g.focus.y < TOP.y - 8 && !g.sb.out) {
						g.walker.teleport(TOP.x, TOP.y + 0.1, TOP.z + 7);
						g.sb.hurt(8);
						g.emit('caption', 'You fall off, slowly enough to be asked back.', 3000);
					}
					more(s, 'bullpup', 144);
					more(s, 'smg', 150);
					return !alive().length;
				});
				h.onEye = null;
				b.end();
				s.boss = null;
				s.goal('Take back “down”', { x: TOP.x, z: TOP.z + 1, y: TOP.y + 2 });
				const card = prop(
					s,
					(() => {
						const G = new Geo();
						G.set({ ...PAPER, glow: 0.5 }).box(0, 0, 0, 0.42, 0.28, 0.012, { faces: 'nsewtb' });
						G.set({ color: '#b3121f' }).box(0, 0.2, 0.008, 0.36, 0.02, 0.002, { faces: 's' });
						G.set({ color: '#17191b' }).box(0, 0.08, 0.008, 0.2, 0.05, 0.002, { faces: 's' });
						return G;
					})(),
					TOP.x,
					TOP.y + 1.2,
					TOP.z + 1,
				);
				await s.use(V(TOP.x, TOP.y, TOP.z + 1), 'Take the card', 2.2);
				card.visible = false;
				s.goal(null);
				await s.whisper('It’s an index card. It says DOWN, see also: HOME.', 3.6);
				g.audio.whoosh();
				s.float = { grav: 0.16, leap: 1 };
				await s.black(() => {
					s.float = null;
					s.pin = null;
					g.sb.body.clear();
					s.place([4, 40, 0]);
				});
				await s.whisper('All over the city, very gently, things sit down.', 4.6);
			}),
			go([4, 40, 0], async (s) => {
				await back(
					s,
					'putting things down',
					30,
					'He catches his hat without looking up.',
					'“She’ll be cross. That was a whole letter.”',
					'“She keeps the hour ticking, you know, or it’d go off. There’s something downstairs that does it for her. You’ll hear it before you see it. Try to be early.”',
				);
			}),
		],
	},

	{
		title: 'Strict Time',
		about: 'It only counts if you hit it on the beat.',
		money: 40,
		kit: [
			['smg', 12],
			['shotgun', 10],
			['battle', 8],
		],
		hour: 3.2,
		clouds: 0.6,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“Can you hear it?”  You can. You’ve been walking in time to it since the kerb.',
					'“That’s the Metronome. It keeps three o’clock from getting to four.”',
					'“You can shoot it whenever you like. It won’t mind. But if you’re on the beat, it’ll feel it.”',
					['You', '“How will I know?”'],
					'“Tap your foot.”',
				);
				s.gift('battle');
				s.close();
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') await s.black(() => s.place('between'));
				const g = s.g,
					h = s.home,
					C = V(B.x, B.y, B.z),
					b = barrage(s);
				s.quiet = h.quiet = true;
				arm(s, [
					['battle', 330],
					['smg', 300],
					['shotgun', 48],
				]);
				Object.assign(g.env, { hour: 3, sky: 'violet', ambient: 1.3 });
				g.sb.gore.force = 'paint';
				// The case, the scale and the arm
				const wood = { color: '#5a2f1a', layer: L.wood, rough: 0.4 },
					G = new Geo();
				for (let k = 0; k < 7; k++) {
					const w = 6.4 - k * 0.62;
					G.set(k % 2 ? wood : { ...wood, color: '#6d3a20' }).box(0, k * 1.55, 0, w, 1.55, w * 0.8, { faces: 'nsewtb' });
					G.set(BRASS).box(0, k * 1.55, 0, w + 0.12, 0.09, w * 0.8 + 0.12, { faces: 'nsewtb' });
				}
				G.set({ color: '#f1ead8', rough: 0.8 }).box(0, 1.2, 2.7, 1.5, 8.6, 0.1, { faces: 'nsewtb' });
				for (let k = 0; k < 22; k++)
					G.set({ color: '#17191b' }).box(k % 2 ? 0.32 : -0.3, 1.6 + k * 0.36, 2.76, 0.42, k % 5 ? 0.03 : 0.07, 0.02, { faces: 's' });
				G.set(BRASS).sphere(0, 11, 0, 0.55, 16);
				slab(s, G, C.x, C.y, C.z, 6.4, 22, 5.2);
				const A = new Geo();
				A.set({ color: '#dfe4e6', metal: 0.8, rough: 0.2 }).tube([0, 0, 0], [0, 9.6, 0], 0.11, 0.08, 12);
				const rod = prop(s, A, C.x, C.y + 1.4, C.z + 3.1),
					W2 = new Geo();
				W2.set({ color: '#c81f3d', glow: 0.4, metal: 0.4, rough: 0.3 }).box(0, -0.75, 0, 1.7, 1.5, 0.6, { faces: 'nsewtb' });
				W2.set(BRASS).box(0, -0.85, 0, 1.85, 0.12, 0.66, { faces: 'nsewtb' }).box(0, 0.73, 0, 1.85, 0.12, 0.66, { faces: 'nsewtb' });
				const bob = prop(s, W2, C.x, C.y, C.z);
				const HP = 3000,
					T = mark(s, V(C.x, C.y + 7, C.z + 3.1), 1.25, HP),
					rings = [],
					list = [];
				let beat = 0,
					n = 0,
					ph = 0,
					len = 0.68,
					combo = 0,
					wave = 0,
					seen = HP;
				const TEMPO = [0.68, 0.56, 0.46],
					late = () => Math.min(beat, len - beat),
					tick = () => {
						n++;
						g.audio.hit('steps', n % 4 ? 1500 : 2300, 3, 0.05, 1.1);
						g.audio.tone('music', n % 4 ? 82 : 110, 0.16, 0.34, { type: 'sine', to: 46, attack: 0.002 });
						if (n % 2) g.audio.hit('steps', 6500, 1, 0.05, 0.25);
						const f = [220, 261.6, 329.6, 311.1][Math.floor(n / 4) % 4];
						if (ph) g.audio.tone('music', f * (n % 2 ? 1 : 1.5), len * 0.8, 0.08, { type: 'square', to: f * (n % 2 ? 1 : 1.5), attack: 0.005 });
						if (n % (ph > 1 ? 3 : 4) === 0) {
							const m = prop(s, hoop(1, ph > 1 ? '#ff5aa0' : '#ffc629', 0.022, 56), C.x, C.y + 0.16, C.z);
							m.rotation.x = Math.PI / 2;
							m.r = 3.5;
							m.hit = false;
							rings.push(m);
						}
						if (n % 4 === 2) b.fire(T.pos, { n: 3 + ph * 2, speed: 15, spread: 0.16, dmg: 8, r: 0.3 });
					};
				s.boss = { name: 'The Metronome', hp: () => T.hp / HP };
				h.onEye = (e) => {
					if (e !== T) return;
					const on = late() < 0.13;
					if (seen - e.hp < 1) return;
					if (on) {
						combo = Math.min(8, combo + 1);
						e.hp -= (seen - e.hp) * 2.2;
						g.audio.tone('music', 440 * 2 ** (combo / 12), 0.18, 0.13, { type: 'triangle', to: 440 * 2 ** (combo / 12), attack: 0.003 });
						if (combo === 4) g.emit('caption', 'It feels that.', 2000);
					} else combo = 0;
					seen = e.hp;
				};
				s.goal(() => (combo > 1 ? `On the beat ×${combo}` : 'Break the weight. Shoot on the beat, and jump the rings'), {
					x: C.x,
					z: C.z + 3,
					y: C.y + 13,
				});
				await s.whisper('Tick.', 1.2);
				await s.until((dt) => {
					beat += dt;
					if (beat >= len) {
						beat -= len;
						tick();
					}
					const w = T.hp / HP,
						p = w < 0.33 ? 2 : w < 0.68 ? 1 : 0;
					if (p > ph) {
						ph = p;
						len = TEMPO[p];
						beat = 0;
						g.shake = 1;
						g.audio.boom(50);
						g.emit('caption', ['', 'Allegro.', 'Presto. Somebody has let the orchestra in.'][p], 3600);
						for (let k = 0; k < 3 + p; k++) {
							const a = k * 1.4 + p,
								q = g.sb.combat.add(['f2', 'm1', 'f4', 'm5', 'f5'][k], C.x + Math.cos(a) * 20, C.z + Math.sin(a) * 20, {
									team: 'double',
									weapon: ['bat', 'knife', 'pistol', 'machete', 'smg'][k],
									dye: '#17131c',
									hp: 85,
									acc: 0.3,
									y: C.y,
								});
							q.pos.y = C.y;
							q.mind.mad = q.mind.out = true;
							list.push(q);
						}
					}
					const a = Math.sin((n + beat / len) * Math.PI + Math.PI / 2) * 0.62,
						r = 5.4 - ph * 0.8;
					rod.rotation.z = -a;
					bob.position.set(C.x + Math.sin(a) * r, C.y + 1.4 + Math.cos(a) * r, C.z + 3.1);
					bob.rotation.z = -a;
					bob.scale.setScalar(1 + 0.16 * Math.max(0, 1 - late() / 0.13));
					T.pos.copy(bob.position);
					T.pos.z += 0.2;
					wave += dt;
					for (const m of [...rings]) {
						m.r += dt * (9 + ph * 1.6);
						m.scale.set(m.r, m.r, 1 + m.r * 0.4);
						const d = Math.hypot(g.focus.x - C.x, g.focus.z - C.z);
						if (!m.hit && Math.abs(d - m.r) < 0.45 && g.focus.y < C.y + 0.42) {
							m.hit = true;
							g.sb.hurt(13, C);
							g.shake = 0.6;
							combo = 0;
						}
						if (m.r > 34) {
							m.visible = false;
							rings.splice(rings.indexOf(m), 1);
						}
					}
					b.step(dt);
					more(s, 'battle', 120);
					more(s, 'smg', 150);
					more(s, 'shotgun', 24);
					return T.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				for (const m of rings) m.visible = false;
				bob.visible = false;
				g.audio.glass(true);
				g.sb.explode(T.pos, 0.01, 'nobody');
				g.sb.sparkle(T.pos, 80);
				g.shake = 1.2;
				if (s.left(list)) await clear(s, list, 'Send the orchestra home', C);
				s.goal(null);
				await s.wait(1.4);
				await s.whisper('Silence. It goes on for exactly as long as it wants to.', 5);
				g.sb.gore.force = null;
			}),
			go('between', async (s) => {
				await s.black(() => {
					s.g.sb.body.clear();
					gone(s);
					s.place([6, 64, -1.5]);
				});
				await back(
					s,
					'keeping time',
					30,
					'“You’re late,” he says, and beams at you. “You’re LATE. Oh, well done.”',
					'“It’s stopped at three fifty-nine. She’s holding the last minute in her hand.”',
					'“She’ll be polite. That’s the worst of it. Don’t let her tidy you.”',
				);
			}),
		],
	},

	{
		title: 'The Archivist',
		about: 'She only keeps what people drop.',
		money: 60,
		kit: [
			['battle', 10],
			['smg', 12],
			['shotgun', 10],
			['pistol', 8],
		],
		hour: 3.98,
		clouds: 0.35,
		fog: 0.1,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				s.mirrow.ghost = 0.35;
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“I’ve been trying to think what I’d ask her for. I keep forgetting that I’ve forgotten it.”',
					'“She used to be a lovely librarian. Somebody told her once that nothing is ever really lost, and she took it as an instruction.”',
					'“Here. It’s the punch from the bus. If she files you, make a hole and climb out.”',
				);
				s.mirrow.ghost = 0;
				s.close();
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') await s.black(() => s.place('between'));
				const g = s.g,
					h = s.home,
					C = V(B.x, B.y, B.z),
					b = barrage(s),
					v = g.sb.guns.inv;
				s.quiet = h.quiet = true;
				const KIT = [
					['battle', 330],
					['smg', 300],
					['shotgun', 60],
					['pistol', 96],
				];
				arm(s, KIT);
				Object.assign(g.env, { hour: 3.98, sky: 'rose', ambient: 1.35 });
				g.sb.gore.force = 'paint';
				for (let k = 0; k < 10; k++) {
					const a = k * 0.628 + 0.3,
						r = k % 2 ? 13 : 19,
						G = new Geo();
					for (let q = 0; q < 5; q++) cabinet(G, -1.1 + q * 0.55, 0, 0, 1.55 / 1.36);
					slab(s, G, C.x + Math.cos(a) * r, C.y, C.z + Math.sin(a) * r, 2.9, 3.1, 0.75, a);
				}
				const w = h.figure('f4', V(C.x, C.y, C.z - 9), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: 2.5,
						solid: 1.25,
						fixed: true,
						dye: new THREE.Color('#3f6a5a'),
					}),
					HP = 3400,
					T = mark(s, V(C.x, C.y + 3, C.z - 9), 1.15, HP);
				await s.whisper('Shelves, as far as you can see. Everything on them has a label, and every label has your handwriting.', 5);
				s.face = w;
				const a = await s.say(AR, '“Good morning. Or it will be. Have you come to drop something off?”', [
					'I want the hour back.',
					'What do you do with it all?',
				]);
				await s.lines(
					AR,
					a
						? '“Do? I look after it. Somebody must. You people just leave things lying about in the dark.”'
						: '“Everybody does, and nobody can say what they’d use it for. You’d only sleep through it.”',
					'“You’ve dropped a great deal yourself. A coat. A mother’s voice. Two whole Octobers. They’re perfectly safe.”',
					'“You’re not, though. You’re all over the place. Hold still, and I’ll put you somewhere sensible.”',
				);
				s.close();
				const stamps = [],
					filed = [],
					files = [];
				let t = 0,
					bolt = 2,
					stampT = 4,
					file = 13,
					ph = 1,
					ang = -1.57,
					slip = 7,
					held = null,
					copies = [];
				const phase = () => (T.hp > HP * 0.66 ? 1 : T.hp > HP * 0.33 ? 2 : 3);
				s.boss = { name: AR, hp: () => T.hp / HP };
				const stamp = () => {
					const m = prop(s, hoop(1.9, '#ff3d4a', 0.05, 40), g.focus.x + g.walker.vel.x * 0.5, C.y + 0.06, g.focus.z + g.walker.vel.z * 0.5);
					m.rotation.x = Math.PI / 2;
					m.left = 1.05;
					stamps.push(m);
				};
				// She takes a gun away and puts it in a drawer; shoot the drawer open to have it back
				const take = () => {
					const have = KIT.map(([id]) => id).filter((id) => v.have[id]);
					if (have.length < 2 || filed.length > 1) return;
					const id = g.sb.guns.id !== 'fists' && have.includes(g.sb.guns.id) ? g.sb.guns.id : have[0],
						ammo = v.ammo[id] || 0;
					g.sb.guns.forget(id);
					const a2 = Math.random() * 6.28,
						e = h.eye(V(C.x + Math.cos(a2) * 10, C.y + 1.5, C.z + Math.sin(a2) * 10), 0.6, { keep: true, hp: 90 });
					filed.push({ id, ammo, e });
					g.audio.hit('steps', 300, 0.8, 0.3, 1);
					flurry(g, g.focus, 12);
					g.emit(
						'caption',
						{ battle: '“Under B, for bother.”', smg: '“Under N, for noise.”', shotgun: '“Under L, for loud.”', pistol: '“Under O, for oh dear.”' }[
							id
						],
						3400,
					);
				};
				const copy = (k) => {
					const f = h.figure(['m4', 'm6'][k], V(C.x + (k ? 14 : -14), C.y, C.z + 6), {
							scripted: true,
							keep: true,
							life: 1e6,
							h: [2.2, 2.6][k],
							solid: 1.1,
							fixed: true,
							hands: k ? 0 : 1,
							dye: new THREE.Color(['#7a5a2a', '#c81f3d'][k]),
						}),
						e = mark(s, f.pos.clone(), 1.15, 420);
					copies.push({ f, e, k, hurt: 0, dash: 2 + k, going: 0, vx: 0, vz: 0 });
				};
				h.onEye = (e) => {
					const q = filed.find((o) => o.e === e);
					if (q && e.hp <= 0 && e.keep) {
						e.keep = false;
						e.life = 0.4;
						filed.splice(filed.indexOf(q), 1);
						g.sb.guns.give(q.id);
						v.ammo[q.id] = Math.max(q.ammo, 60);
						g.audio.glass(true);
						flurry(g, e.pos);
						g.emit('caption', 'Yours again.', 1800);
						return;
					}
					const c = copies.find((o) => o.e === e);
					if (c && e.hp <= 0 && !c.out) {
						c.out = true;
						c.f.keep = c.f.scripted = false;
						c.f.life = 0;
						e.keep = false;
						e.life = 0;
						flurry(g, V(c.f.pos.x, C.y + 1.5, c.f.pos.z), 40);
						g.emit('hitmark', 2);
					}
				};
				s.goal(
					() =>
						filed.length
							? 'Get your gun back: shoot the eye it’s filed in'
							: ph === 3
								? 'Take the last minute out of her hand'
								: 'Interrupt the Archivist',
					{
						get x() {
							return (filed[0]?.e || w).pos.x;
						},
						get z() {
							return (filed[0]?.e || w).pos.z;
						},
						get y() {
							return C.y + (filed[0] ? 3 : 6.4);
						},
					},
				);
				await s.until((dt) => {
					t += dt;
					bolt -= dt;
					stampT -= dt;
					file -= dt;
					slip -= dt;
					const p = phase(),
						f = g.focus;
					if (p > ph) {
						ph = p;
						g.shake = 1;
						g.audio.boom(60);
						if (p === 2) {
							copy(0);
							copy(1);
							g.emit('caption', '“I kept these. You were so careless with them.”', 4000);
						} else {
							g.emit('caption', '“Very well. I shall do you BY HAND.”', 3800);
							held = prop(s, hoop(0.42, '#ffd84a', 0.08, 24), C.x, C.y, C.z);
						}
					}
					// Between her shelves she's never quite where you left her
					if (slip < 0) {
						slip = ph === 3 ? 4.2 : 6.5;
						ang += 1.6 + Math.random() * 2.6;
						w.ghost = 0.05;
						flurry(g, V(w.pos.x, C.y + 2, w.pos.z), 10);
						g.audio.whoosh();
						w.pos.set(C.x + Math.cos(ang) * 15, C.y, C.z + Math.sin(ang) * 15);
					}
					ang += dt * 0.1;
					const tx = C.x + Math.cos(ang) * 15,
						tz = C.z + Math.sin(ang) * 15;
					w.pos.x += (tx - w.pos.x) * Math.min(1, dt * 1.4);
					w.pos.z += (tz - w.pos.z) * Math.min(1, dt * 1.4);
					w.yaw = Math.atan2(-(f.x - w.pos.x), -(f.z - w.pos.z));
					w.move = 0.4;
					w.phase += dt * 3;
					T.pos.set(w.pos.x, C.y + 2.6, w.pos.z);
					if (held) {
						held.position.set(w.pos.x - Math.sin(w.yaw) * 1.2, C.y + 3.1, w.pos.z - Math.cos(w.yaw) * 1.2);
						held.rotation.y += dt * 3;
					}
					if (bolt < 0) {
						bolt = [1.5, 1.7, 0.95][ph - 1];
						b.fire(V(w.pos.x, C.y + 3.4, w.pos.z), { n: [3, 3, 5][ph - 1], speed: 16 + ph * 2, spread: 0.12, dmg: 8, r: 0.3, lead: 0.3 });
					}
					if (stampT < 0) {
						stampT = [3.4, 3.0, 1.7][ph - 1];
						stamp();
						if (ph === 3) setTimeout(() => s.on && s.boss && stamp(), 350);
					}
					if (file < 0) {
						file = 17;
						take();
					}
					for (const m of [...stamps]) {
						m.left -= dt;
						m.scale.setScalar(0.35 + 0.65 * Math.min(1, m.left + 0.2));
						if (m.left < 0) {
							m.visible = false;
							stamps.splice(stamps.indexOf(m), 1);
							g.audio.hit('steps', 160, 0.7, 0.3, 1.6);
							g.audio.boom(18);
							for (let k = 0; k < 10; k++)
								g.parts.puff(
									m.position.x,
									C.y + 0.2,
									m.position.z,
									(Math.random() - 0.5) * 5,
									1.5,
									(Math.random() - 0.5) * 5,
									0.16,
									0.6,
									0.6,
									1,
									0,
									1,
								);
							if (Math.hypot(f.x - m.position.x, f.z - m.position.z) < 1.7 && f.y < C.y + 1.2) {
								g.sb.hurt(19, m.position);
								g.shake = 0.9;
								g.emit('caption', ['REJECTED.', 'DUPLICATE.', 'OVERDUE.', 'SEE ME.'][Math.floor(Math.random() * 4)], 1300);
							}
						}
					}
					for (const c of copies)
						if (!c.out) {
							const o = c.f,
								dx = f.x - o.pos.x,
								dz = f.z - o.pos.z,
								D = Math.hypot(dx, dz) || 1,
								cam = g.camera.position,
								look = ((o.pos.x - cam.x) * g.fwd.x + (o.pos.z - cam.z) * g.fwd.z) / (Math.hypot(o.pos.x - cam.x, o.pos.z - cam.z) || 1) > 0.76;
							c.hurt -= dt;
							c.dash -= dt;
							c.going -= dt;
							o.yaw = Math.atan2(-dx, -dz);
							if (c.k) {
								if (c.dash < 0) {
									c.dash = 4;
									c.going = 0.9;
									c.vx = (dx / D) * 13;
									c.vz = (dz / D) * 13;
									g.audio.whoosh();
								}
								const q = c.going > 0;
								o.pos.x += (q ? c.vx : (dx / D) * 1.4) * dt;
								o.pos.z += (q ? c.vz : (dz / D) * 1.4) * dt;
								o.move = q ? 1.7 : 0.7;
								o.phase += dt * (q ? 14 : 5);
							} else if (!look && D > 1.2) {
								o.pos.x += (dx / D) * 4.6 * dt;
								o.pos.z += (dz / D) * 4.6 * dt;
							}
							c.e.pos.set(o.pos.x, C.y + 2, o.pos.z);
							if (D < 1.9 && c.hurt < 0) {
								c.hurt = 1.2;
								g.sb.hurt(14, o.pos);
								g.audio.punch(1.4);
								g.shake = 0.5;
							}
						}
					b.step(dt);
					for (const [id, n] of KIT) more(s, id, Math.round(n / 3));
					if (!KIT.some(([id]) => v.have[id])) {
						s.need('pistol');
						v.ammo.pistol = 96;
					}
					return T.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				void files;
				void t;
				s.goal(null);
				for (const m of stamps) m.visible = false;
				for (const c of copies)
					if (!c.out) {
						c.f.keep = c.f.scripted = false;
						c.f.life = 0;
						c.e.keep = false;
						c.e.life = 0;
					}
				for (const q of filed) {
					q.e.keep = false;
					q.e.life = 0;
					g.sb.guns.give(q.id);
				}
				g.sb.gore.force = null;
				w.h = 1.05;
				w.solid = 0.9;
				w.pos.set(C.x, C.y, C.z - 3.5);
				g.walker.teleport(C.x, C.y + 0.05, C.z + 0.5);
				w.yaw = Math.PI;
				await s.wait(1.4);
				s.face = w;
				const e = await s.say(
					AR,
					'She’s quite small, really. She’s holding the minute in both hands, like a bird. “If I let go, it will all just… happen.”',
					['That’s what it’s for.', 'You could keep one thing.'],
				);
				s.st.flags.kept = !!e;
				await s.lines(
					AR,
					e
						? '“One?”  She looks at the shelves for a very long time. “There’s a Tuesday,” she says. “Nobody ever came for it. It rained, and somebody was happy.”'
						: '“Is it? Nobody ever told me what it was for. They only told me not to lose it.”',
					'She opens her hands.',
				);
				s.close();
				if (held) held.visible = false;
				g.audio.chime();
				g.sb.sparkle(V(C.x, C.y + 1.3, C.z - 3), 90);
				let q = 0;
				g.env.flow = false;
				await s.until((dt) => {
					q += dt;
					g.env.hour = 3.98 + Math.min(1, q / 7) * 1.7;
					return q > 7;
				});
				await s.whisper('Every drawer slides open at once. It sounds like the sea.', 5);
			}),
			go('between', async (s) => {
				await s.black(() => {
					s.g.sb.body.clear();
					gone(s);
					s.place([6, 64, -1.5]);
					s.g.env.hour = 5.7;
				});
				s.quiet = true;
				await s.meet('Go back to Mirrow');
				await s.lines(
					M,
					'He’s sitting very still, with his eyes shut, and he’s moving his lips.',
					'“It’s all come back at once. My mother had a yellow kettle. Did you know that? I didn’t know that.”',
					s.st.flags.kept
						? '“You let her keep the Tuesday. That was well done. I think that one was mine, and I think she can have it.”'
						: '“She’ll be all right. She’s got the whole of four o’clock to find out what she likes.”',
					'“I can see right through my hand again, though. Look at that. I don’t think that’s a thing that was lost. I think that’s a thing that’s going.”',
				);
				s.pay(60, 'one hour');
				s.close();
			}),
		],
	},
];
```

### A4. tickets.js: chapters 19 to 28

The eight things Mirrow pawned.

```js
import { V, M, J, YOU, far, go, gone, clear, barrage, prop, hoop, mark, ROOM, BETWEEN as B, SPOT, THREE, Geo, L, groundAt } from './bits.js';
import { hillAt, pathAt } from './forest.js';

const VI = 'Madame Violet',
	PAL = ['#ff5aa0', '#ffc629', '#2fd3c2', '#8a6bff'];
/** Mirrow hands over a ticket; tearing it takes you there. */
const tear = async (s, n, ...said) => {
	await s.meet('See Mirrow');
	await s.lines(M, ...said);
	s.gift('smg');
	s.gift('shotgun');
	s.g.sb.guns.inv.ammo.smg = Math.max(300, s.g.sb.guns.inv.ammo.smg || 0);
	s.g.sb.guns.inv.ammo.shotgun = Math.max(48, s.g.sb.guns.inv.ammo.shotgun || 0);
	await s.say('The ticket', n, ['Tear it in half']);
	s.close();
};
const armed = (s) => {
	const v = s.g.sb.guns.inv;
	for (const [id, n] of [
		['smg', 240],
		['shotgun', 36],
		['pistol', 60],
	]) {
		s.need(id);
		if ((v.ammo[id] || 0) < n) v.ammo[id] = n;
	}
};
const topUp = (s, id = 'smg', n = 150) => {
	const v = s.g.sb.guns.inv;
	if (!v.ammo[id] && !v.mag[id]) v.ammo[id] = n;
};
/** Home again, with one pin out of the hat. */
const pin = async (s, left, back, ...said) => {
	await s.black(() => {
		s.g.sb.body.clear();
		gone(s);
		s.home.lamp = null;
		s.place([6, 64, -1.5]);
	});
	s.pin = null;
	await s.meet('Give it back to Mirrow');
	await s.lines(M, ...said);
	await s.say('The hat', `A pin drops out of it. ${left}`);
	s.pay(20, back);
	s.close();
};

export const TICKETS = [
	{
		title: 'Eight Tickets',
		about: 'The hat is pinned on.',
		money: 40,
		kit: [
			['pistol', 6],
			['smg', 6],
			['machete', 1],
			['grenade', 3],
		],
		hour: 10.4,
		clouds: 0.4,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await s.meet('Ask Mirrow about the hat');
				const a = await s.say(M, '“He told you to ask, didn’t he.”', ['What’s under the hat?', 'Take it off.']);
				await s.lines(
					M,
					a
						? '“I can’t. Look.”  Eight long pins, straight through the brim and into something that isn’t hair.'
						: '“Whatever’s left.”  Eight long pins, straight through the brim and into something that isn’t hair.',
					'“I’ve been awake a very long time. When you run out of money for that, you pawn things. I pawned eight. Each one put a pin in.”',
					'“There’s a book of tickets. The Violets hold it for the man who bought them. South and west of here. They won’t lend it.”',
				);
				s.close();
			}),
			go([6, 64, -1.5], async (s) => {
				s.quiet = true;
				armed(s);
				s.need('grenade', 2);
				const c = s.crew(3);
				s.goal('Find The Violets', { x: c.x, z: c.z, y: 2.4 });
				await s.until(() => far(s.g, c) < 34 || c.mad);
				await clear(s, c.men, 'Take out The Violets', c);
				await s.wait(1);
				const G = new Geo();
				G.set({ color: '#5a2f7a', layer: L.plaster, rough: 0.7 }).box(0, 0, 0, 0.24, 0.05, 0.32, { faces: 'nsewtb', rot: 0.5 });
				G.set({ color: '#ffc629', glow: 0.3 }).box(0, 0.05, 0, 0.1, 0.004, 0.14, { faces: 't', rot: 0.5 });
				const y = groundAt(c.x, c.z);
				prop(s, G, c.x, y, c.z);
				s.goal('Take the ticket book', { x: c.x, z: c.z, y: 1.2 });
				await s.use(V(c.x, y, c.z), 'Take the ticket book', 2.4);
				s.goal(null);
				await s.whisper('Eight stubs. The handwriting is yours, and it gets worse.', 5);
			}),
			go([-64, -160, 2.4], async (s) => {
				s.quiet = true;
				await s.meet('Take the book to Mirrow');
				await s.lines(
					M,
					'“Read them out. I like to hear what I was worth.”',
					['The book', 'One shadow. One name. One winter coat, warm. All sleep, in advance. One front door. One song. One reflection.'],
					['The book', 'One morning.'],
					'“That last one was the expensive one. We’ll do it last.”',
					'“You tear a ticket, you’re at the counter. Then you take it back however you like. Nobody there has ever said please.”',
				);
				s.close();
			}),
		],
	},

	{
		title: 'The Lamplighter',
		about: 'One shadow, slightly worn.',
		money: 40,
		kit: [
			['smg', 10],
			['shotgun', 8],
		],
		hour: 21.8,
		clouds: 0.6,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await tear(
					s,
					'One shadow, slightly worn.',
					'“Notice I don’t have one. People do, eventually. They get a cold feeling and buy something small.”',
					'“The Lamplighter keeps it. He walks in the dark with it on. You can’t hit a thing that’s only dark, so give him some light to stand in.”',
				);
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') await s.black(() => s.place('between'));
				armed(s);
				const g = s.g,
					h = s.home,
					HP = 1500,
					b = barrage(s);
				Object.assign(g.env, { hour: 0.4, ambient: 0.42, fog: 0.22, stars: 2 });
				h.quiet = true;
				await s.whisper('Somebody has put the whole place out.', 4.5);
				const lamps = Array.from({ length: 6 }, (_, k) => {
					const a = k * 1.047 + 0.4,
						x = B.x + Math.cos(a) * 14,
						z = B.z + 4 + Math.sin(a) * 13,
						G = new Geo();
					G.set({ color: '#2a2036', metal: 0.7, rough: 0.4 }).tube([0, 0, 0], [0, 3, 0], 0.09, 0.05, 10).tube([0, 3, 0], [0, 3.1, 0], 0.22, 0.22, 10);
					prop(s, G, x, B.y, z);
					const Q = new Geo();
					Q.set({ color: '#ffd98a', glow: 1.6 }).sphere(0, 3.45, 0, 0.36, 14);
					const glow = prop(s, Q, x, B.y, z),
						D = new Geo();
					D.set({ color: '#4a3f5a', rough: 0.1, glow: 0.05 }).sphere(0, 3.45, 0, 0.34, 14);
					prop(s, D, x, B.y, z);
					glow.visible = false;
					return { x, z, glow, lit: 0, e: mark(s, V(x, B.y + 3.45, z), 0.55, 1) };
				});
				const boss = h.figure('w1', V(B.x, B.y, B.z - 13), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: 2.1,
						solid: 0.35,
						dye: new THREE.Color('#0c0814'),
						fixed: true,
					}),
					T = mark(s, boss.pos.clone(), 1.5, HP);
				T.max = HP;
				s.boss = { name: 'The Lamplighter', hp: () => T.hp / HP };
				let hp = HP,
					told = 0,
					bolt = 2.4,
					reach = 0;
				const inLight = () => lamps.find((l) => l.lit > 0 && Math.hypot(boss.pos.x - l.x, boss.pos.z - l.z) < 8.5);
				h.onEye = (e) => {
					const l = lamps.find((q) => q.e === e);
					if (l) {
						l.lit = 17;
						e.hp = 0;
						g.audio.chime();
						g.sb.sparkle(V(l.x, B.y + 2.4, l.z), 16);
						return;
					}
					if (e !== T) return;
					if (!inLight()) {
						T.hp = hp;
						if (g.time - told > 7) {
							told = g.time;
							g.emit('caption', 'It goes straight through. He’s only dark.', 3000);
						}
					} else {
						hp = T.hp;
						boss.flinch = 0.2;
					}
				};
				s.goal('Shoot the lamps to light them, then hit him in the light', {
					get x() {
						return boss.pos.x;
					},
					get z() {
						return boss.pos.z;
					},
					y: B.y + 5,
				});
				await s.until((dt) => {
					const L0 = inLight(),
						dx = g.focus.x - boss.pos.x,
						dz = g.focus.z - boss.pos.z,
						D = Math.hypot(dx, dz),
						sp = L0 ? 1.1 : 2.9 + (1 - hp / HP) * 1.3;
					if (D > 1.9) {
						boss.pos.x += (dx / D) * sp * dt;
						boss.pos.z += (dz / D) * sp * dt;
					}
					boss.yaw = Math.atan2(-dx, -dz);
					boss.move = 0.7;
					boss.phase += dt * sp * 1.6;
					boss.solid = L0 ? 1.3 : 0.3;
					T.pos.set(boss.pos.x, B.y + 2.2, boss.pos.z);
					for (const l of lamps) {
						l.glow.visible = l.lit > 0 && (l.lit > 2.5 || Math.sin(l.lit * 30) > 0);
						if (l.lit > 0) {
							l.lit -= dt;
							if (l.lit <= 0) l.e.hp = 1;
						}
					}
					const lamp = [...lamps]
						.filter((l) => l.lit > 0)
						.sort((p, q) => Math.hypot(p.x - g.focus.x, p.z - g.focus.z) - Math.hypot(q.x - g.focus.x, q.z - g.focus.z))[0];
					h.lamp = lamp ? { x: lamp.x, y: B.y + 3.4, z: lamp.z, color: '#ffc878', power: 60 } : null;
					bolt -= dt;
					if (bolt < 0 && D < 40) {
						bolt = L0 ? 1.0 : 2.3;
						b.fire(V(boss.pos.x, B.y + 3.2, boss.pos.z), { n: L0 ? 5 : 1, speed: 10, spread: 0.2, dmg: 10 });
					}
					reach -= dt;
					if (D < 2.4 && reach < 0) {
						reach = 1.1;
						g.sb.hurt(22, boss.pos);
						g.audio.punch(1.4);
					}
					b.step(dt);
					topUp(s);
					return T.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				s.goal(null);
				boss.keep = boss.scripted = false;
				boss.life = 0;
				g.audio.glass(true);
				g.sb.sparkle(T.pos, 60);
				for (const l of lamps) l.glow.visible = true;
				g.env.ambient = 1.3;
				await s.whisper('What’s left on the floor is the right shape. It lies down next to yours.', 5.5);
			}),
			go('between', async (s) => {
				await pin(
					s,
					'Seven left.',
					'shadow',
					'“Oh, there it is.”  It slides under his feet like a cat. “It’s put on weight.”',
					'“You did have to break him. He’d have sewn it on.”',
				);
			}),
		],
	},

	{
		title: 'The Conductor',
		about: 'One name, legible.',
		money: 40,
		kit: [
			['smg', 8],
			['pistol', 6],
		],
		hour: 23.2,
		clouds: 0.55,
		fog: 0.2,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await tear(
					s,
					'One name, legible.',
					'“I had a name before Mirrow. I remember it had a door in the middle.”',
					'“The Conductor has it on his badge. He runs the last bus. It doesn’t stop for people, but it might stop for a car. Take the purple one, and keep up with the lights.”',
				);
			}),
			go([-42, 62, 1.5], async (s) => {
				s.quiet = true;
				const g = s.g,
					c = g.fleet.add('muscle', -44.8, 0.05, 58, 0, 'parked');
				c.tint.set('#6a2fc0');
				g.clearSpot(c);
				s.ride = c;
				g.env.sky = 'violet';
				s.goal('Get in the car', { x: -44.8, z: 58, y: 2.2 });
				await s.until(() => !!g.car);
				s.pin = 'lsd';
				const P = [
						[-50, 10],
						[-50, -50],
						[0, -50],
						[50, -50],
						[100, -50],
						[150, -50],
						[150, 0],
						[150, 50],
						[150, 100],
						[150, 150],
						[100, 150],
						[50, 150],
						[0, 150],
						[-50, 150],
						[-100, 150],
						[-150, 150],
						[-150, 100],
						[-150, 50],
						[-150, 0],
						[-150, -50],
					],
					rings = P.map(([x, z], i) => {
						const m = prop(s, hoop(5.2, PAL[i % 4], 0.16), x, 3.4, z),
							n = P[Math.min(P.length - 1, i + 1)],
							q = P[Math.max(0, i - 1)];
						m.rotation.y = Math.atan2(n[0] - q[0], n[1] - q[1]);
						m.visible = i < 2;
						return m;
					});
				let k = 0;
				const lose = () =>
					g.emit('blackout', () => {
						s.again();
						g.emit('toast', 'The lights went out without you. Go again.', 4500);
					});
				s.clock = { left: 34, over: lose };
				s.goal(() => `Drive through the lights: ${k} of ${P.length}`, {
					get x() {
						return P[Math.min(k, P.length - 1)][0];
					},
					get z() {
						return P[Math.min(k, P.length - 1)][1];
					},
					y: 4,
				});
				await s.until((dt) => {
					rings.forEach((m, i) => {
						if (m.visible) m.rotation.z += dt * (i === k ? 1.6 : 0.4);
					});
					if (Math.hypot(g.focus.x - P[k][0], g.focus.z - P[k][1]) < 8.5) {
						rings[k].visible = false;
						g.audio.chime();
						k++;
						s.clock.left = Math.min(40, s.clock.left + 6.5);
						for (const i of [k, k + 1]) if (rings[i]) rings[i].visible = true;
						if (k === 7) g.emit('caption', 'The streetlights are leaning in to read your plate.', 4000);
						if (k === 14) g.emit('caption', 'There’s a bus behind you. It has your eyes.', 4000);
					}
					return k >= P.length;
				});
				s.clock = null;
				// He stands in the road and will not get out of it
				const boss = h9(s, 'm6', -150, -90, 3);
				let hits = 0,
					cool = 0,
					bolt = 3;
				const at = [
						[-150, -110],
						[-50, -150],
						[-50, 10],
						[50, -50],
						[150, -50],
					],
					b = barrage(s),
					go2 = () => {
						const [x, z] = at.filter(([x, z]) => Math.hypot(x - g.focus.x, z - g.focus.z) > 55)[hits % 3] || at[0];
						boss.pos.set(x, 0, z);
						boss.ghost = 0.05;
					};
				s.boss = { name: 'The Conductor', hp: () => 1 - hits / 5 };
				s.goal('He’s standing in the road. Run him down', {
					get x() {
						return boss.pos.x;
					},
					get z() {
						return boss.pos.z;
					},
					y: 5.4,
				});
				g.emit('caption', '“Tickets, please.”', 3500);
				await s.until((dt) => {
					cool -= dt;
					bolt -= dt;
					boss.yaw = Math.atan2(-(g.focus.x - boss.pos.x), -(g.focus.z - boss.pos.z));
					const D = Math.hypot(g.focus.x - boss.pos.x, g.focus.z - boss.pos.z);
					if (bolt < 0 && D < 90) {
						bolt = 1.7 - hits * 0.18;
						b.fire(V(boss.pos.x, 3.4, boss.pos.z), { n: 1 + (hits >> 1), speed: 22, r: 0.42, dmg: 8, spread: 0.1, lead: 0.5 });
					}
					b.step(dt);
					s.home.lamp = { x: boss.pos.x, y: 5.6, z: boss.pos.z, color: '#ffd27a', power: 90 };
					if (g.car && cool < 0 && D < 3.6 && Math.abs(g.car.drive.speed) > 6) {
						hits++;
						cool = 1.2;
						g.audio.punch(2);
						g.shake = 0.9;
						g.sb.sparkle(V(boss.pos.x, 1, boss.pos.z), 50);
						g.sb.gore.burst(V(boss.pos.x, 1.6, boss.pos.z), V(0, 1, 0), 1.6);
						if (hits < 5) {
							go2();
							g.emit('caption', ['', '“No refunds.”', '“Move down inside, please.”', '“This service terminates here.”', '“All change.”'][hits], 3000);
						}
					}
					return hits >= 5;
				});
				s.boss = s.home.lamp = null;
				b.end();
				boss.keep = boss.scripted = false;
				boss.life = 0;
				s.goal(null);
				await s.whisper('A brass badge, spinning on the road. You read it out loud.', 5);
				await s.whisper('It’s yours. It has always been yours.', 5);
			}),
			go([-140, -90, 0], async (s) => {
				await pin(
					s,
					'Six left.',
					'name',
					'“Say it again.”  You do. He mouths it, like something hot.',
					'“Don’t tell anybody. I’m not used to it yet.”',
				);
			}),
		],
	},

	{
		title: 'Moth Season',
		about: 'One winter coat, warm.',
		money: 40,
		kit: [
			['smg', 10],
			['shotgun', 10],
		],
		hour: 20.2,
		clouds: 0.5,
		at: [6, 64, -1.5],
		steps: [
			go(null, async (s) => {
				await tear(
					s,
					'One winter coat, warm.',
					'“It’s not the wool I miss. It’s the warm.”',
					'“It’s hanging in a wood that hasn’t got an edge. Something’s been eating it. Take your time on the path; the path likes that.”',
				);
			}),
			go('forest', async (s) => {
				const g = s.g,
					F = g.forest;
				if (!F.on) await s.black(() => s.place('forest'));
				armed(s);
				const z0 = g.walker.pos.z,
					say = [
						'The trees shuffle their feet to let you through.',
						'Something soft lands on your shoulder, thinks about it, and leaves.',
						'It’s snowing. It isn’t cold. It’s wings.',
					];
				let n = 0;
				F.stag.visible = true;
				F.st = { t: 0, side: 1 };
				F.stag.position.set(pathAt(z0 - 12), 0, z0 - 12);
				s.goal('Follow the path', {
					get x() {
						return pathAt(z0 - 130);
					},
					get z() {
						return z0 - 130;
					},
					y: 2,
				});
				await s.until(() => {
					F.st.t = Math.min(F.st.t, 20);
					const d = z0 - g.walker.pos.z;
					if (n < 3 && d > 22 + n * 38) g.emit('caption', say[n++], 4500);
					if (Math.random() < 0.3)
						g.parts.puff(
							g.focus.x + (Math.random() - 0.5) * 16,
							g.focus.y + 5,
							g.focus.z - Math.random() * 14,
							0.3,
							-0.6,
							0,
							0.03,
							0.5,
							5,
							0,
							0,
							0.6,
						);
					return d > 122;
				});
				F.stag.visible = false;
				s.goal(null);
				await s.whisper('It is hanging from a branch, still in the shape of him. It turns round.', 5);
			}),
			go('forest', async (s) => {
				const g = s.g,
					F = g.forest;
				if (!F.on) s.place('forest');
				armed(s);
				F.glade = { x: g.focus.x, z: g.focus.z - 8 };
				F.key = null;
				const HP = 2300,
					moth = mothOf(s),
					T = mark(s, V(0, 0, 0), 1.7, HP),
					b = barrage(s),
					kids = [],
					c0 = V(g.focus.x, 0, g.focus.z - 12);
				let t = 0,
					bolt = 3,
					mode = 'hover',
					mt = 6,
					dive = null;
				s.boss = { name: 'The Moth in the Coat', hp: () => T.hp / HP };
				s.goal('Bring her down', {
					get x() {
						return moth.position.x;
					},
					get z() {
						return moth.position.z;
					},
					get y() {
						return moth.position.y + 2.6;
					},
				});
				s.home.onEye = (e) => {
					if (e !== T && e.hp <= 0 && e.keep) {
						e.keep = false;
						e.life = 0.3;
						g.sb.sparkle(e.pos, 12);
					}
					if (e === T) {
						moth.shock = 1;
						for (let k = 0; k < 3; k++)
							g.parts.puff(e.pos.x, e.pos.y, e.pos.z, (Math.random() - 0.5) * 3, 1, (Math.random() - 0.5) * 3, 0.12, 0.6, 1.4, 0, 0, 2);
					}
				};
				await s.until((dt) => {
					t += dt;
					mt -= dt;
					bolt -= dt;
					const f = g.focus,
						low = T.hp < HP * 0.5,
						a = t * (low ? 0.75 : 0.5),
						want = V();
					if (mode === 'hover') {
						want.set(f.x + Math.cos(a) * 12, hillAt(f.x, f.z) + 6.2 + Math.sin(t * 1.3) * 1.2, f.z + Math.sin(a) * 12);
						if (mt < 0) {
							mode = 'dive';
							mt = 2.3;
							dive = V(f.x, f.y + 1.4, f.z)
								.sub(moth.position)
								.normalize()
								.multiplyScalar(low ? 17 : 13.5);
							g.audio.whoosh();
						}
						if (bolt < 0) {
							bolt = low ? 1.1 : 1.8;
							b.fire(moth.position, { n: low ? 5 : 3, speed: 11, spread: 0.18, dmg: 9 });
						}
						moth.position.lerp(want, 1 - Math.exp(-dt * 1.5));
					} else {
						moth.position.addScaledVector(dive, dt);
						dive.y += dt * 6.5;
						if (moth.position.distanceTo(V(f.x, f.y + 1, f.z)) < 2.2 && !moth.bit) {
							moth.bit = true;
							g.sb.hurt(24, moth.position);
							g.shake = 0.8;
						}
						if (mt < 0) {
							mode = 'hover';
							moth.bit = false;
							mt = low ? 4 : 7;
							if (low)
								for (let k = 0; k < 3; k++)
									kids.push(
										s.home.eye(moth.position.clone().add(V((Math.random() - 0.5) * 4, 0, (Math.random() - 0.5) * 4)), 0.3, { keep: true, hp: 22 }),
									);
						}
					}
					const gy = hillAt(moth.position.x, moth.position.z) + 1.3;
					if (moth.position.y < gy) moth.position.y = gy;
					for (const e of kids) {
						if (!e.keep) continue;
						const v = V(f.x, f.y + 1.2, f.z).sub(e.pos),
							d = v.length();
						e.pos.addScaledVector(v.divideScalar(d || 1), dt * 4.4);
						e.pos.y += Math.sin(t * 9 + e.seed) * dt * 2;
						if (d < 0.8) {
							e.keep = false;
							e.life = 0;
							e.hp = 0;
							g.sb.hurt(9, e.pos);
						}
					}
					moth.flap(t, dt, f);
					T.pos.copy(moth.position);
					s.home.lamp = { x: moth.position.x, y: moth.position.y - 1.2, z: moth.position.z + 1.5, color: '#ffc890', power: 70 };
					b.step(dt);
					topUp(s);
					return T.hp <= 0;
				});
				s.home.onEye = null;
				s.boss = null;
				b.end();
				s.goal(null);
				for (const e of kids) {
					e.keep = false;
					e.life = 0.2;
				}
				g.sb.gore.burst(moth.position, V(0, 1, 0), 2.2);
				g.audio.glass(true);
				for (let k = 0; k < 90; k++)
					g.parts.puff(
						moth.position.x + (Math.random() - 0.5) * 5,
						moth.position.y + (Math.random() - 0.5) * 3,
						moth.position.z + (Math.random() - 0.5) * 5,
						(Math.random() - 0.5) * 2,
						0.6,
						(Math.random() - 0.5) * 2,
						0.06,
						0.8,
						4,
						0,
						0.1,
						0.6,
					);
				moth.visible = false;
				s.home.lamp = null;
				await s.whisper('She was only ever cold.', 5);
			}),
			go([6, 64, -1.5], async (s) => {
				await pin(
					s,
					'Five left.',
					'coat',
					'“Full of holes.”  He puts it on over the robe anyway, and shuts his eyes, and doesn’t say anything for a while.',
					'“There. That’s what a hand feels like. I’d been trying to think.”',
				);
			}),
		],
	},

	{
		title: 'The Long Way Down',
		about: 'All sleep, in advance.',
		money: 40,
		hour: 2.2,
		clouds: 0.35,
		fog: 0.05,
		at: 'room',
		steps: [
			go(null, async (s) => {
				s.need('ketamine', 1);
				await s.whisper('You find the ticket under your own pillow. It says you’re already late.', 5);
				await s.say('The ticket', 'All sleep, in advance. Collect at the bottom.', ['Lie back']);
				s.close();
				await s.whisper('The floor has never been further away.', 4.5);
				await s.whisper('Fall through the doors. The ones you miss, you’ll have to be awake for.', 5);
			}),
			go('sky', async (s) => {
				const g = s.g;
				if (!s.fall) await s.black(() => s.place('sky'));
				s.pin = 'mescaline';
				Object.assign(g.env, { hour: 5.75, sky: 'violet', fog: 0, clouds: 0.3 });
				const N = 16,
					need = 10,
					y0 = 2350,
					gap = 138,
					P = [];
				let x = 0,
					z = 50,
					n = 0,
					k = 0;
				for (let i = 0; i < N; i++) {
					const a = Math.random() * 6.283,
						r = i ? 14 + Math.random() * 20 : 0;
					x = THREE.MathUtils.clamp(x + Math.cos(a) * r, -42, 42);
					z = THREE.MathUtils.clamp(z + Math.sin(a) * r, 8, 92);
					P.push([x, y0 - 110 - i * gap, z]);
				}
				const rings = P.map(([a, y, c], i) => {
					const m = prop(s, hoop(6.4, PAL[i % 4], 0.24, 48), a, y, c);
					m.rotation.x = Math.PI / 2;
					return m;
				});
				{
					const G = new Geo();
					for (let i = 0; i < 150; i++) {
						const a = i * 2.4,
							r = 20 + ((i * 37) % 60),
							y = 60 + i * 15,
							X = Math.cos(a) * r,
							Z = 50 + Math.sin(a) * r,
							m = { color: PAL[i % 4], glow: 0.55 },
							w = 2.2 + (i % 3);
						G.set(m)
							.box(X, y, Z, w, 0.14, 0.14, { faces: 'nsewtb', rot: a })
							.box(X, y + w * 2, Z, w, 0.14, 0.14, { faces: 'nsewtb', rot: a });
						for (const q of [-1, 1])
							G.box(X + (Math.cos(a) * q * w) / 2, y, Z - (Math.sin(a) * q * w) / 2, 0.14, w * 2, 0.14, { faces: 'nsewtb', rot: a });
					}
					prop(s, G, 0, 0, 0);
				}
				g.sb.guns.away = true;
				g.sb.guns.fresh();
				for (let i = 0; i < 5; i++) {
					const q = P[2 + i * 3],
						a = i * 2.2;
					s.home.figure(
						'p1',
						V(q[0] + Math.cos(a) * 34, q[1] - 40, q[2] + Math.sin(a) * 34),
						s.double({ scripted: true, keep: true, life: 1e6, act: 'float', h: 26, solid: 0.9, move: 0 }),
					);
				}
				const lore = [
					'You were five. You’d said you weren’t tired.',
					'A long car ride. Somebody carried you in.',
					'You slept through your own birthday, once. It went well.',
					'Every alarm you’ve ever turned off is ringing in one room.',
					'Somebody is saying your name the way you say it to a cat.',
				];
				s.goal(() => `Fall through the doors: ${n} of ${need}`, {
					get x() {
						return P[Math.min(k, N - 1)][0];
					},
					get z() {
						return P[Math.min(k, N - 1)][2];
					},
					get y() {
						return P[Math.min(k, N - 1)][1];
					},
				});
				await s.until((dt) => {
					rings.forEach((m, i) => {
						m.rotation.z += dt * (i % 2 ? 0.7 : -0.7);
					});
					const p = g.walker.pos;
					while (k < N && p.y < P[k][1]) {
						if (Math.hypot(p.x - P[k][0], p.z - P[k][2]) < 7) {
							n++;
							g.audio.chime();
							g.sb.sparkle(p, 26);
							if (n % 2 === 0) g.emit('caption', lore[(n / 2 - 1) % 5], 3600);
						} else g.audio.thud();
						rings[k].visible = false;
						k++;
					}
					return p.y < 26;
				});
				if (n < need) {
					g.emit('blackout', () => {
						s.again();
						g.emit('toast', `You hit the pillow wide awake, with ${n} of ${need}. Go again.`, 4500);
					});
					await s.until(() => false);
				}
				s.goal(null);
				s.pin = null;
				await s.black(() => {
					g.sb.body.clear();
					gone(s);
					s.home.figures.length = 0;
					s.place('room');
					s.home.sit();
				});
				await s.whisper('You land on the couch as if you’d been put there.', 5);
			}),
			go('room', async (s) => {
				await pin(
					s,
					'Four left.',
					'sleep',
					'“You look rested. That’s mine, that is.”',
					'He yawns. It goes on for so long that two streetlights come on.',
					'“I’ll save it for later. I want to be there for the rest of this.”',
				);
			}),
		],
	},

	{
		title: 'Count the Doors',
		about: 'One front door, and what it opens on.',
		money: 40,
		hour: 0.8,
		clouds: 0.6,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await s.whisper('There’s an envelope under the door. It wasn’t pushed in from outside.', 5);
				await s.say('The Landlord', '“One front door, taken in payment. You may keep the room. You may keep it several times.”');
				await s.say(
					'The Landlord',
					'“If the room is as it should be, go out by the red door. If anything at all is wrong, use the other one. Six in a row, and I’ll give it back.”',
				);
				s.close();
			}),
			go('room', async (s) => {
				const g = s.g,
					h = s.home,
					P = h.P,
					R = (x, y, z) => V(ROOM.x + x, ROOM.y + y, ROOM.z + z),
					red = R(SPOT.enter[0] - 0.5, 0, SPOT.enter[2]),
					odd = R(...SPOT.hidden);
				s.locked = 'It opens on this room.';
				h.quiet = true;
				P.hidden.visible = true;
				h.through = null;
				// Everything that can be wrong. Each one puts itself right again.
				const poster = (i, f) => {
						const m = P.posters[i].mesh,
							p = m.position.clone(),
							r = m.rotation.clone(),
							sc = m.scale.clone();
						f(m);
						return () => {
							m.position.copy(p);
							m.rotation.copy(r);
							m.scale.copy(sc);
							m.visible = true;
						};
					},
					someone = (kind, x, z, o) => {
						const f = s.ghost(kind, x, z, o);
						return () => {
							f.keep = f.scripted = false;
							f.life = 0;
							h.figures.splice(h.figures.indexOf(f), 1);
						};
					},
					lit = (o) => {
						h.odd = o;
						return () => {
							h.odd = null;
						};
					};
				const WRONG = [
					[
						'A poster was upside down.',
						() =>
							poster(0, (m) => {
								m.rotation.z = Math.PI;
							}),
					],
					[
						'A poster was gone.',
						() =>
							poster(1, (m) => {
								m.visible = false;
							}),
					],
					[
						'A poster had grown.',
						() =>
							poster(2, (m) => {
								m.scale.setScalar(1.55);
							}),
					],
					['Somebody was standing in the corner, facing it.', () => someone('w1', 2.95, 2.2, { fixed: true, yaw: 2.4, solid: 0.55 })],
					[
						'You were on the couch.',
						() =>
							someone('p1', SPOT.couch[0] + 0.5, SPOT.couch[2], s.double({ yaw: Math.PI, fixed: true, sit: 1, seat: [0, 0.56, 0.12], solid: 0.8 })),
					],
					['The light was green.', () => lit({ hue: 0.36 })],
					['The lamp was breathing.', () => lit({ breath: 1 })],
					['It was red outside.', () => lit({ window: [2.6, 0.12, 0.1] })],
					[
						'The television was off.',
						() => {
							P.screen.visible = false;
							return () => {
								P.screen.visible = true;
							};
						},
					],
					[
						'The television knew your name.',
						() => {
							h.words = ['WE', 'SEE', 'YOU', 'THERE'];
							return () => {
								h.words = null;
							};
						},
					],
					[
						'One of the eyes on the wall was real.',
						() => {
							const e = h.eye(R(1.9, 1.75, ROOM.d / 2 - 0.02), 0.1, { keep: true });
							return () => {
								e.keep = false;
								e.life = 0;
							};
						},
					],
					[
						'The room was full of smoke.',
						() => {
							h.haze = 0.42;
							return () => {
								h.haze = 0;
							};
						},
					],
					['Somebody very tall was holding up the ceiling.', () => someone('m5', -3.0, -2.2, { fixed: true, yaw: -2.4, h: 1.46, solid: 0.6 })],
				];
				let run = 0,
					first = true,
					bag = [],
					undo = null,
					what = null;
				const roll = () => {
					undo?.();
					undo = what = s.undo = null;
					if (first) {
						first = false;
						return;
					}
					if (Math.random() < 0.62) {
						if (!bag.length) bag = [...WRONG].sort(() => Math.random() - 0.5);
						const w = bag.pop();
						what = w[0];
						undo = s.undo = w[1]();
					}
				};
				s.oddly = () => !!what;
				roll();
				s.goal(
					() => (run ? `Red door if nothing is wrong, the other if something is: ${run} of 6` : 'Learn the room, then leave by the red door'),
					null,
				);
				while (run < 6) {
					const pick = await Promise.race([
						s.use(red, 'Nothing is wrong. Go on', 1.15).then(() => false),
						s.use(odd, 'Something is wrong. Go back', 1.35).then(() => true),
					]);
					s.uses = [];
					const right = pick === !!what;
					g.audio.door();
					const was = what;
					await s.black(() => {
						roll();
						h.put('room');
						h.where();
					});
					if (right) {
						run++;
						if (run < 6) g.emit('caption', ['', 'One.', 'Two.', 'Three. The room is trying harder.', 'Four.', 'Five. Look properly.'][run], 2600);
						g.audio.chime();
					} else {
						run = 0;
						g.emit('caption', was ? `${was} Start again.` : 'Nothing was wrong. Start again.', 4200);
					}
				}
				undo?.();
				s.undo = s.oddly = null;
				P.hidden.visible = false;
				s.goal(null);
				const l = s.ghost('m6', -1.4, 0.4, { h: 1.3, solid: 1.1 });
				await s.wait(1.4);
				s.face = l;
				const a = await s.say('The Landlord', '“Six. The last tenant is still on four. He’s very fond of the lamp.”', [
					'Give me the door.',
					'What if I’d stayed?',
				]);
				await s.say(
					'The Landlord',
					a ? '“You’d have been very comfortable. That’s what the couch is for.”' : '“It was only ever yours from the inside.”',
				);
				s.close();
				gone(s);
				await s.wait(1);
			}),
			go('room', async (s) => {
				await pin(
					s,
					'Three left.',
					'front door',
					'He turns the red doorknob over in his fingers. “I used to come home to this.”',
					'“Something’s noticed. That’s five back in a week. He’ll have people out by now, taking things he isn’t owed.”',
				);
			}),
		],
	},

	{
		title: 'Repossession',
		about: 'Three vans. Your street.',
		money: 40,
		kit: [
			['smg', 10],
			['shotgun', 8],
			['launcher', 2],
			['grenade', 4],
		],
		hour: 15.2,
		clouds: 0.7,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await s.meet('See Mirrow');
				await s.lines(
					M,
					'“He’s called the Broker. I sold him the morning. He’s sent vans.”',
					['You', '“For what?”'],
					'“For whatever you’d miss. They’ve had Juno’s television, and the smell of the bakery, and most of Tuesday.”',
					'“There are three. I’ve a rocket launcher somewhere under the mushrooms.”',
				);
				s.gift('launcher');
				s.g.sb.guns.inv.ammo.launcher = 14;
				s.close();
			}),
			go([6, 64, -1.5], async (s) => {
				const g = s.g,
					D = g.sb.damage;
				s.quiet = true;
				s.need('launcher');
				armed(s);
				if ((g.sb.guns.inv.ammo.launcher || 0) < 6) g.sb.guns.inv.ammo.launcher = 12;
				s.need('grenade', 3);
				const lines = [
						'It was full of other people’s Sundays. They go up like birds.',
						'Somebody’s singing voice, loose in the road.',
						'The smell of bread, all at once, everywhere.',
					],
					S = [
						[-144.8, 24],
						[144.8, 132],
						[55.2, -222],
					].map(([x, z], i) => {
						const c = g.fleet.add('van', x, 0.05, z, i === 2 ? Math.PI : 0, 'parked');
						c.tint.set('#17131c');
						g.clearSpot(c);
						s.vans.push(c);
						const side = x > 0 && i < 2 ? -1 : 1,
							men = Array.from({ length: 5 }, (_, k) => {
								const a = k * 1.2566,
									X = x + Math.cos(a) * 3.4 - side * 0,
									Z = z + Math.sin(a) * 4.4,
									p = g.sb.combat.add(['m1', 's1', 'm5', 'g2', 'm6'][k], X, Z, {
										team: 'double',
										weapon: ['pistol', 'shotgun', 'smg', 'bat', 'smg'][k],
										dye: '#1c1820',
										hp: k === 1 ? 190 : 110,
										acc: 0.42,
										home: { x: X, z: Z, yaw: a },
										yaw: a,
									});
								return p;
							});
						return { x, z, c, men, done: false };
					});
				let left = 3;
				const near = () => S.filter((q) => !q.done).sort((a, b) => far(g, a) - far(g, b))[0] || S[0];
				s.goal(() => `Blow up the Broker’s vans: ${left} left`, {
					get x() {
						return near().x;
					},
					get z() {
						return near().z;
					},
					y: 3.6,
				});
				await s.until(() => {
					for (const q of S) {
						if (!q.done && (far(g, q) < 38 || q.men.some((p) => p.hp < 110 && p.hp > 0)) && !q.mad) {
							q.mad = true;
							for (const p of q.men) p.mind.mad = p.mind.out = true;
							g.emit('caption', '“You’re on the list.”', 3000);
						}
						if (!q.done && (D.of(q.c)?.dead || q.c.pos.distanceTo(V(q.x, 0, q.z)) > 60)) {
							q.done = true;
							left--;
							g.emit('caption', lines[2 - left], 4800);
						}
					}
					if (!g.sb.guns.inv.ammo.launcher && !g.sb.guns.inv.mag.launcher) g.sb.guns.inv.ammo.launcher = 3;
					topUp(s);
					return !left;
				});
				s.goal(null);
				await s.wait(3.5);
			}),
			go([6, 64, -1.5], async (s) => {
				await s.meet('See Mirrow');
				const a = await s.say(M, '“That’ll have got his attention.”', ['Good.', 'Should I be worried?']);
				await s.lines(
					M,
					a ? '“You should be sitting down. But that’s true generally.”' : '“You sound like me. I was unbearable.”',
					'“Juno came by. She’s well. She’s got a speaker, and a grudge, and she’s heard about my song.”',
				);
				s.pay(20, 'danger');
				s.close();
			}),
		],
	},

	{
		title: 'Last Song',
		about: 'One song. You’d know it if you heard it.',
		money: 40,
		kit: [
			['smg', 12],
			['shotgun', 12],
			['grenade', 5],
		],
		hour: 20.6,
		clouds: 0.4,
		at: [2, 78, 1.5],
		steps: [
			go(null, async (s) => {
				const g = s.g;
				s.quiet = true;
				const j = s.person('f1', -18, 75, -1.6, { y: 0.7, dye: new THREE.Color('#2f6f9f') });
				s.goal('Meet Juno at the bandstand', { x: -18, z: 75, y: 4.6 });
				await s.use(V(-14, 0.3, 75), 'Talk to Juno', 5.4);
				s.goal(null);
				s.face = j;
				const a = await s.say(J, '“Forty-one days. I counted them so nobody else would have to.”', [
					'I’m glad you’re here.',
					'What’s the speaker for?',
				]);
				await s.lines(
					J,
					a
						? '“Madame Violet’s got his song. She keeps it in her throat. She only sings when it’s to win.”'
						: '“Me too. That’s new. Listen, Madame Violet’s got his song. She keeps it in her throat.”',
					'“So we play hers. Badly. All night, on her side of town, until she comes to shut us up.”',
					'“I’ll keep it going. You keep them off me.”',
				);
				s.close();
			}),
			go([-9, 75, 1.57], async (s) => {
				const g = s.g;
				s.quiet = true;
				armed(s);
				s.need('grenade', 3);
				s.person('f1', -18, 75, -1.6, { y: 0.7, dye: new THREE.Color('#2f6f9f') });
				const G = new Geo();
				for (const q of [-1, 1]) {
					G.set({ color: '#1b1a1f', rough: 0.6 }).box(q * 2.4, 0, 0, 0.8, 1.5, 0.6, { faces: 'nsewtb' });
					for (const y of [0.45, 1.1])
						G.set({ color: '#ff5aa0', glow: 0.7 }).tube([q * 2.4, y, 0.3], [q * 2.4, y, 0.33], y < 1 ? 0.3 : 0.16, 0.28, 18);
				}
				prop(s, G, -18, 0.7, 75);
				s.pin = 'pill';
				const LEN = 105,
					list = [];
				let t = 0,
					wave = 0,
					beat = 0,
					n = 0;
				const tune = [220, 261.6, 329.6, 293.7, 220, 392, 329.6, 246.9];
				s.goal(() => (t < LEN ? `Keep the song going: ${Math.max(0, Math.ceil(LEN - t))} s` : `Clear the last of them: ${s.left(list)} left`), {
					x: -18,
					z: 75,
					y: 5,
				});
				await s.until((dt) => {
					t += dt;
					beat -= dt;
					wave -= dt;
					if (beat < 0) {
						beat += 0.44;
						const f = tune[n % 8] * (n % 16 > 11 ? 0.75 : 1);
						g.audio.tone('music', f, 0.4, 0.16, { type: 'triangle', to: f, attack: 0.01 });
						if (n % 2 === 0) g.audio.tone('music', 55, 0.22, 0.4, { type: 'sine', to: 40, attack: 0.003 });
						n++;
					}
					if (wave < 0 && t < LEN - 8 && s.left(list) < 9) {
						wave = 12.5;
						const m = 3 + Math.min(3, Math.floor(t / 26)),
							a0 = Math.random() * 6.28;
						for (let k = 0; k < m; k++) {
							const a = a0 + k * 0.3,
								x = -18 + Math.cos(a) * 30,
								z = 75 + Math.sin(a) * 30,
								p = g.sb.combat.add(['g1', 'g2', 'g3', 'f5'][k % 4], x, z, {
									team: 'double',
									weapon: ['bat', 'pistol', 'knife', 'smg', 'machete', 'shotgun'][(k + Math.floor(t)) % 6],
									dye: '#64488f',
									hp: 95,
									acc: 0.34,
								});
							p.mind.mad = p.mind.out = true;
							list.push(p);
						}
					}
					topUp(s);
					return t > LEN && !s.left(list);
				});
				await s.wait(1);
				g.emit('caption', '“ENOUGH.”', 2600);
				const q = g.sb.combat.add('s1', 12, 76, { team: 'double', weapon: 'lmg', dye: '#7a2fc0', hp: 2100, acc: 0.42 });
				q.h = 1.24;
				q.mind.mad = q.mind.out = true;
				const HP = 2100;
				s.boss = { name: VI, hp: () => q.hp / HP };
				let call = 9;
				s.goal('Take the song back from Madame Violet', {
					get x() {
						return q.pos.x;
					},
					get z() {
						return q.pos.z;
					},
					y: 3.2,
				});
				await s.until((dt) => {
					call -= dt;
					if (call < 0 && q.hp > 0) {
						call = 15;
						g.emit('caption', ['“You’re flat.”', '“That note is MINE.”', '“Sit DOWN.”'][Math.floor(Math.random() * 3)], 2400);
						for (let k = 0; k < 2; k++) {
							const p = g.sb.combat.add(['g1', 'g3'][k], 26, 70 + k * 8, {
								team: 'double',
								weapon: ['smg', 'machete'][k],
								dye: '#64488f',
								hp: 80,
								acc: 0.3,
							});
							p.mind.mad = p.mind.out = true;
						}
					}
					topUp(s);
					return q.hp <= 0;
				});
				s.boss = null;
				s.goal(null);
				s.pin = null;
				for (const p of g.sb.combat.list)
					if (p.mind.team === 'double' && p.hp > 0) {
						p.mind.mad = false;
						p.mind.home = { x: p.pos.x + 60, z: p.pos.z, yaw: 0 };
					}
				await s.whisper('It comes out of her in one long breath. Four bars. Everyone in the park knows it, and none of them know from where.', 6);
			}),
			go([-9, 75, 1.57], async (s) => {
				await pin(
					s,
					'Two left.',
					'song',
					'He hums it. He gets one note wrong, and you find you’re the one who minds.',
					'“My mother’s. She made up the second half.”',
					'“The next one won’t fight fair. The next one is good at being you.”',
				);
			}),
		],
	},

	{
		title: 'Whoever Blinks',
		about: 'One reflection. Handle by the edges.',
		money: 40,
		kit: [
			['smg', 12],
			['shotgun', 10],
		],
		hour: 22.4,
		clouds: 0.5,
		at: 'room',
		steps: [
			go(null, async (s) => {
				await tear(
					s,
					'One reflection. Handle by the edges.',
					'“You’ve met him. He’s had your coat, and your couch. He was mine before that.”',
					'“He’ll stand in a ring and copy you. All but one of him. The one who isn’t copying is the one who’s thinking.”',
				);
			}),
			go('between', async (s) => {
				if (s.home.at !== 'between') await s.black(() => s.place('between'));
				armed(s);
				const g = s.g,
					h = s.home,
					N = 7,
					C = V(B.x, B.y, B.z + 3),
					b = barrage(s);
				h.quiet = true;
				g.sb.gore.force = 'paint';
				s.pin = null;
				Object.assign(g.env, { hour: 17.8, sky: 'rose', ambient: 1.4 });
				await s.whisper('Seven of you walk in from the edges, in step.', 4.5);
				const F = Array.from({ length: N }, () =>
						h.figure('p1', C.clone(), s.double({ scripted: true, keep: true, life: 1e6, fixed: true, solid: 0.95 })),
					),
					T = F.map((f) => mark(s, f.pos.clone(), 0.95, 1e9));
				let real = 0,
					hits = 0,
					spin = Math.random() * 6,
					cool = 0,
					t = 0,
					still = 0;
				const GO = 6,
					shuffle = () => {
						real = Math.floor(Math.random() * N);
						spin = Math.random() * 6;
						for (const f of F) {
							f.ghost = 0.02;
							g.sb.sparkle(f.pos, 5);
						}
						g.audio.whoosh();
					};
				shuffle();
				s.boss = { name: 'Your Reflection', hp: () => 1 - (hits / GO) * 0.5 };
				s.goal('Shoot the one who isn’t copying you', null);
				s.real = () => T[real];
				h.onEye = (e) => {
					const i = T.indexOf(e);
					if (i < 0 || cool > 0) return;
					cool = 0.8;
					T.forEach((q) => {
						q.hp = 1e9;
					});
					if (i === real) {
						hits++;
						g.sb.gore.burst(V(F[i].pos.x, B.y + 1.4, F[i].pos.z), V(0, 1, 0), 1.5);
						g.audio.glass(true);
						g.emit('hitmark', 2);
						if (hits < GO) shuffle();
					} else {
						g.sb.hurt(17, F[i].pos);
						g.emit(
							'caption',
							['“Ow,” you say, from over there.', 'That one was only being polite.', 'It hurts exactly where you aimed.'][
								Math.floor(Math.random() * 3)
							],
							2600,
						);
					}
				};
				await s.until((dt) => {
					t += dt;
					cool -= dt;
					const p = g.walker.pos,
						v = g.walker.vel,
						sp = g.walker.speed || 0,
						dx = p.x - C.x,
						dz = p.z - C.z;
					still = sp < 0.4 ? still + dt : 0;
					F.forEach((f, i) => {
						const a = spin + (i / N) * 6.2832,
							me = i === real,
							w = me ? t * 0.8 : 0,
							ox = me ? Math.sin(w * 1.7) * 2.2 : (dx * Math.cos(a) - dz * Math.sin(a)) * 0.5,
							oz = me ? Math.cos(w * 1.3) * 1.6 : (dx * Math.sin(a) + dz * Math.cos(a)) * 0.5,
							tx = C.x + Math.cos(a) * 8.5 + ox,
							tz = C.z + Math.sin(a) * 8.5 + oz,
							mx = tx - f.pos.x,
							mz = tz - f.pos.z;
						f.pos.x += mx * Math.min(1, dt * 6);
						f.pos.z += mz * Math.min(1, dt * 6);
						const ms = me ? 1.6 : sp;
						f.move += ((ms > 3 ? 1.6 : Math.min(1, ms / 1.4)) - f.move) * Math.min(1, dt * 8);
						f.phase += ms * dt * 3.8;
						f.yaw = me ? Math.atan2(-(p.x - f.pos.x), -(p.z - f.pos.z)) : g.yaw + a;
						T[i].pos.set(f.pos.x, B.y + 1.1, f.pos.z);
					});
					void v;
					if (still > 5) {
						still = 2.6;
						b.fire(V(F[real].pos.x, B.y + 1.5, F[real].pos.z), { n: 3, dmg: 9 });
					}
					b.step(dt);
					topUp(s);
					return hits >= GO;
				});
				h.onEye = null;
				s.real = null;
				F.forEach((f, i) => {
					if (i !== real) {
						f.keep = f.scripted = false;
						f.life = 0;
					}
					T[i].keep = false;
					T[i].life = 0;
				});
				const one = F[real];
				one.solid = 1.2;
				await s.whisper('“All right,” he says, and stops pretending to be a mirror.', 4);
				const HP = 1500,
					K = mark(s, one.pos.clone(), 0.95, HP);
				let bolt = 1,
					dir = 1,
					turn = 2,
					a = Math.atan2(one.pos.z - g.focus.z, one.pos.x - g.focus.x),
					blink = 7;
				s.boss = { name: 'Your Reflection', hp: () => 0.5 * (K.hp / HP) };
				s.goal('Finish it', {
					get x() {
						return one.pos.x;
					},
					get z() {
						return one.pos.z;
					},
					y: B.y + 2.6,
				});
				await s.until((dt) => {
					turn -= dt;
					bolt -= dt;
					blink -= dt;
					if (turn < 0) {
						turn = 1 + Math.random() * 2;
						dir = -dir;
					}
					a += dir * dt * 0.62;
					const f = g.focus,
						tx = f.x + Math.cos(a) * 11,
						tz = f.z + Math.sin(a) * 11,
						R0 = Math.hypot(tx - B.x, tz - B.z),
						k = R0 > 34 ? 34 / R0 : 1;
					one.pos.x += (B.x + (tx - B.x) * k - one.pos.x) * Math.min(1, dt * 2.2);
					one.pos.z += (B.z + (tz - B.z) * k - one.pos.z) * Math.min(1, dt * 2.2);
					one.move = 1.6;
					one.phase += dt * 16;
					one.yaw = Math.atan2(-(f.x - one.pos.x), -(f.z - one.pos.z));
					if (blink < 0) {
						blink = 4.5;
						a += Math.PI * (0.7 + Math.random() * 0.6);
						one.pos.set(f.x + Math.cos(a) * 9, B.y, f.z + Math.sin(a) * 9);
						one.ghost = 0.05;
						g.audio.whoosh();
						g.sb.sparkle(one.pos, 20);
					}
					K.pos.set(one.pos.x, B.y + 1.1, one.pos.z);
					if (bolt < 0) {
						bolt = K.hp < HP * 0.4 ? 0.55 : 0.85;
						b.fire(V(one.pos.x, B.y + 1.45, one.pos.z), { n: 2, speed: 15, spread: 0.07, dmg: 8, lead: 0.35 });
					}
					b.step(dt);
					topUp(s);
					return K.hp <= 0;
				});
				s.boss = null;
				b.end();
				s.goal(null);
				g.sb.gore.burst(K.pos, V(0, 1, 0), 2);
				g.audio.glass(true);
				s.face = one;
				await s.wait(1);
				const w = await s.say(YOU, '“You always aim for the one who’s scared.”', ['I’m sorry.', 'So do you.']);
				await s.say(YOU, w ? '“Ha. Yes. Well. Mind the couch.”' : '“Don’t be. It’s a relief to be looked at.”');
				s.close();
				g.sb.gore.force = null;
			}),
			go('between', async (s) => {
				await pin(
					s,
					'One left.',
					'reflection',
					'He looks into the pond for a long time, and then he laughs. “Is that all? Is that all it was?”',
					'“One pin. It goes the deepest. Get some height for this one. He’s bigger than his voice.”',
				);
			}),
		],
	},

	{
		title: 'The Broker',
		about: 'One morning.',
		money: 40,
		kit: [
			['launcher', 3],
			['rifle', 10],
			['smg', 10],
		],
		hour: 1.2,
		clouds: 0.45,
		fog: 0.12,
		at: [60, 4, 1.5],
		steps: [
			go(null, async (s) => {
				s.quiet = true;
				s.mirrow.ghost = 0.6;
				s.goal('Ride the gold lift to the top of the tower', { x: 68, z: 0, y: 2.6 });
				await s.until(() => s.g.focus.y > 150);
				s.goal(null);
				await s.wait(1.2);
				await s.whisper('The whole city, holding its breath. It’s been one in the morning for eleven years.', 5.5);
				await s.say('The ticket', 'One morning.', ['Tear it in half']);
				s.close();
			}),
			go('roof', async (s) => {
				const g = s.g,
					h = s.home;
				s.quiet = true;
				if (g.focus.y < 150) s.place('roof');
				s.need('launcher');
				s.need('rifle');
				const v = g.sb.guns.inv;
				v.ammo.launcher = Math.max(18, v.ammo.launcher || 0);
				v.ammo.rifle = Math.max(300, v.ammo.rifle || 0);
				s.pin = 'pill';
				g.shake = 1.5;
				g.audio.boom(20);
				await s.whisper('One of the buildings stands up.', 3.6);
				const X = 100,
					Z = -84,
					H0 = 122,
					boss = h.figure('m6', V(X, 0, Z), {
						scripted: true,
						keep: true,
						life: 1e6,
						h: H0,
						solid: 1.25,
						yaw: Math.PI,
						fixed: true,
						dye: new THREE.Color('#ffb000'),
					}),
					y1 = H0 * 1.62,
					face = (dx, up, out = 0.105) => {
						const q = boss.bp;
						return q ? V(boss.pos.x + q[12] + dx, q[13] + up * H0, boss.pos.z + q[14] + out * H0) : V(X + dx, y1, Z + 13);
					},
					E = [h.eye(face(-4.2, 0.066), 2.5, { keep: true, hp: 0 }), h.eye(face(4.2, 0.066), 2.5, { keep: true, hp: 0 })],
					third = h.eye(face(0, 0.125), 0.2, { keep: true, hp: 0 }),
					b = barrage(s),
					HP = 1000,
					HP3 = 2000;
				let n0 = 0;
				g.shake = 1.2;
				await s.until((dt) => {
					E[0].pos.copy(face(-4.2, 0.066));
					E[1].pos.copy(face(4.2, 0.066));
					return (n0 += dt) > 2.4;
				});
				s.face = { pos: V(X, y1, Z), h: 0 };
				const a = await s.say('The Broker', '“YOU’RE THE ONE WHO’S BEEN BUYING THINGS BACK.”', ['There’s one left.', 'You don’t need a morning.']);
				await s.lines(
					'The Broker',
					a
						? '“NOBODY NEEDS A MORNING. THAT IS WHY THEY’RE SO CHEAP AT NIGHT.”'
						: '“IT’S THE ONLY ONE I NEVER SOLD ON. I LIKE TO TAKE IT OUT AND LOOK AT IT.”',
					'“SOMEBODY SAT ON A BENCH AND GAVE ME THE REST OF HIS LIFE TO NOT GO HOME YET. I GAVE HIM A HAT.”',
				);
				s.close();
				for (const e of E) e.hp = HP;
				const hand = () => {
						const G = new Geo();
						G.set({ color: '#ffd35a', glow: 1.3 })
							.box(0, 0, -11.5, 0.34, 0.24, 15, { faces: 'nsewtb' })
							.box(0, 0, -19.6, 1.1, 0.26, 1.4, { faces: 'nsewtb' });
						const m = prop(s, G, X, 188.36, 0);
						m.visible = false;
						m.a = Math.random() * 6;
						return m;
					},
					hands = [hand(), hand()];
				let bolt = 2.5,
					ph = 1,
					hurt = 0,
					t = 0,
					drop = 6;
				const alive = () => E.filter((e) => e.hp > 0);
				s.boss = {
					name: 'The Broker',
					hp: () => (ph < 3 ? 0.5 + (0.5 * E.reduce((q, e) => q + Math.max(0, e.hp), 0)) / (HP * 2) : (0.5 * Math.max(0, third.hp)) / HP3),
				};
				h.onEye = (e) => {
					if (e.hp <= 0 && e.keep && (e === third || E.includes(e))) {
						if (e !== third) {
							e.keep = false;
							e.life = 0.6;
						}
						g.audio.glass(true);
						g.shake = 1.4;
						g.audio.boom(60);
						for (let k = 0; k < 5; k++) g.sb.gore.burst(e.pos.clone().add(V((k - 2) * 1.5, 0, 0)), V(0, 0.4, 1), 2.5);
					}
				};
				s.goal(() => (ph < 3 ? `Put out his eyes: ${alive().length} left` : 'Put out the last one'), {
					get x() {
						return X;
					},
					get z() {
						return Z + 14;
					},
					get y() {
						return y1 + 26;
					},
				});
				await s.until((dt) => {
					t += dt;
					bolt -= dt;
					hurt -= dt;
					drop -= dt;
					const lean = Math.sin(t * 0.5) * 3;
					boss.pos.x = X + lean;
					E[0].pos.copy(face(-4.2, 0.066));
					E[1].pos.copy(face(4.2, 0.066));
					third.pos.copy(face(0, 0.125));
					const n = alive().length;
					if (ph === 1 && n < 2) {
						ph = 2;
						hands[0].visible = true;
						g.emit('caption', 'Clock hands sweep the roof. Jump them.', 4500);
					}
					if (ph === 2 && !n) {
						ph = 3;
						third.r = 4.4;
						third.hp = HP3;
						hands[1].visible = true;
						g.emit('caption', '“THEN LOOK AT IT PROPERLY.”', 4000);
						g.shake = 1.3;
					}
					if (bolt < 0) {
						bolt = [1.7, 1.35, 1.0][ph - 1];
						const from = ph === 3 ? third : alive()[Math.floor(Math.random() * n)];
						if (from) b.fire(from.pos, { n: ph === 3 ? 5 : 3, speed: 27, r: 0.62, spread: 0.055, dmg: 12, lead: 0.7 });
					}
					hands.forEach((m, i) => {
						if (!m.visible) return;
						m.a += dt * (i ? -0.62 : 0.85);
						m.rotation.y = m.a;
						const dx = g.focus.x - X,
							dz = g.focus.z,
							d = Math.hypot(dx, dz),
							q = Math.atan2(-dx, -dz) - m.a,
							off = Math.abs(Math.atan2(Math.sin(q), Math.cos(q))) * d;
						if (off < 0.5 && d > 3.6 && d < 21 && g.focus.y < 188.72 && hurt < 0) {
							hurt = 0.7;
							g.sb.hurt(18, V(X, 188, 0));
							g.shake = 0.8;
						}
					});
					b.step(dt);
					if (g.focus.y < 150 && !g.sb.out) {
						g.phys.stream(X, 8);
						g.walker.teleport(X, 188.2, 8);
						g.sb.hurt(12);
					}
					if (!v.ammo.launcher && !v.mag.launcher) v.ammo.launcher = 4;
					topUp(s, 'rifle', 120);
					return ph === 3 && third.hp <= 0;
				});
				h.onEye = null;
				s.boss = null;
				b.end();
				s.goal(null);
				for (const m of hands) m.visible = false;
				third.keep = false;
				third.life = 1;
				await s.whisper('He goes over slowly, like a decision. Something small and gold rolls out of his hand and off the edge of the world.', 5);
				boss.keep = boss.scripted = false;
				boss.life = 0;
				s.pin = null;
				g.env.flow = false;
				let q = 0;
				await s.until((dt) => {
					q += dt;
					g.env.hour = 1.2 + Math.min(1, q / 11) * 5.7;
					return q > 11.5;
				});
				await s.whisper('And up it comes.', 5);
			}),
			go('roof', async (s) => {
				s.quiet = true;
				if (s.g.focus.y < 150) s.place('roof');
				s.g.env.hour = 6.9;
				await s.whisper('It takes its time. There are eleven years of it.', 5);
				await s.whisper('Far below, on a bench in the park, somebody looks up.', 5.5);
				await s.black(() => s.g.sb.body.clear());
			}),
		],
	},
];

/** One tall ghost standing in a street. */
function h9(s, kind, x, z, h) {
	return s.home.figure(kind, V(x, 0, z), { scripted: true, keep: true, life: 1e6, h, solid: 1.2, fixed: true, dye: new THREE.Color('#1c2a5a') });
}
/** A coat that learned to fly: a furred body, four wings with eyes on them, two combs for feelers. */
function mothOf(s) {
	const g = s.g,
		root = new THREE.Group(),
		body = new Geo();
	body.mid = [0, 0, 0];
	body.set({ color: '#7a5a46', layer: L.grass, rough: 1 }).grid(
		(u, v) => {
			const a = u * 6.2832,
				z = (v - 0.4) * 3.6,
				r = 0.62 * Math.pow(Math.sin(Math.min(1, v * 1.02) * Math.PI), 0.6) * (1 - v * 0.35) * (1 + 0.09 * Math.sin(v * 46));
			return [Math.cos(a) * r, Math.sin(a) * r, z];
		},
		20,
		34,
		[0, 1, 0.02, 0.98],
	);
	for (const q of [-1, 1]) {
		body.set({ color: '#ffcf5a', glow: 0.8 }).sphere(q * 0.3, 0.16, -1.35, 0.2, 12);
		let p = [q * 0.12, 0.35, -1.3];
		for (let k = 1; k < 9; k++) {
			const n = [q * (0.12 + k * 0.13), 0.35 + Math.sin(k * 0.4) * 0.6, -1.3 - k * 0.09];
			body
				.set({ color: '#e8d8b8', rough: 0.8 })
				.tube(p, n, 0.03, 0.025, 6, false)
				.tube(n, [n[0] + q * 0.02, n[1] + 0.22, n[2] - 0.1], 0.012, 0.004, 5, false)
				.tube(n, [n[0] + q * 0.02, n[1] - 0.2, n[2] - 0.1], 0.012, 0.004, 5, false);
			p = n;
		}
	}
	const add = (G, to = root) => {
		const m = prop(s, G, 0, 0, 0);
		g.scene.remove(m);
		m.position.set(0, 0, 0);
		to.add(m);
		return m;
	};
	add(body);
	const wing = (q, hind) => {
		const G = new Geo(),
			len = hind ? 3.1 : 5,
			at = (u, v) => {
				const w = Math.sin(Math.pow(v, 0.7) * Math.PI * 0.92 + 0.12) * (hind ? 1.7 : 1.9) * (1 + 0.05 * Math.sin(v * 30));
				return [q * v * len, Math.sin(v * 2) * 0.3, (hind ? 0.5 : -0.6) + (u - 0.5) * w * 1.3 + (hind ? v * 1.4 : -v * 1.1)];
			};
		for (const up of [-9, 9]) {
			G.mid = [q * len * 0.5, up, 0];
			G.set({ color: hind ? '#a8603a' : '#8a6a4e', layer: L.plaster, rough: 0.95 }).grid(at, 8, 18);
		}
		for (const [v, r, c, gl] of [
			[0.62, hind ? 0.42 : 0.6, '#1a1016', 0],
			[0.62, hind ? 0.3 : 0.44, '#ffcf5a', 0.7],
			[0.62, hind ? 0.17 : 0.25, '#e0457a', 0.9],
			[0.62, 0.1, '#08040a', 0],
		]) {
			const p = at(0.5, v),
				lift = 0.02 + (0.62 - r) * 0.05;
			for (const d of [-1, 1])
				G.set({ color: c, glow: gl, rough: 0.7 }).tube([p[0], p[1] + d * lift, p[2]], [p[0], p[1] + d * (lift + 0.012), p[2]], r, r, 22);
		}
		const piv = new THREE.Group();
		piv.position.set(q * 0.4, 0.2, hind ? 0.1 : -0.4);
		add(G, piv);
		root.add(piv);
		return piv;
	};
	const W = [
		[wing(-1, false), -1, 0],
		[wing(1, false), 1, 0],
		[wing(-1, true), -1, 0.5],
		[wing(1, true), 1, 0.5],
	];
	g.scene.add(root);
	s.props.push(Object.assign(root, { geometry: { dispose() {} } }));
	const f = g.focus;
	root.position.set(f.x, f.y + 9, f.z - 18);
	root.shock = 0;
	root.flap = (t, dt, p) => {
		root.shock = Math.max(0, root.shock - dt * 4);
		for (const [w, q, o] of W) w.rotation.z = q * (0.25 + 0.75 * Math.sin(t * 9 - o));
		const y = Math.atan2(-(p.x - root.position.x), -(p.z - root.position.z));
		root.rotation.y += Math.atan2(Math.sin(y - root.rotation.y), Math.cos(y - root.rotation.y)) * Math.min(1, dt * 4);
		root.rotation.x = 0.25 + root.shock * 0.2 * Math.sin(t * 40);
	};
	return root;
}
```

## Appendix B. Dealer Mode: the complete script of all 20 acts

### B1. acts.js

The original file, only re-indented. All dialogue is final. `SPOTS` are the places in the back room (section 19).

```js
import { V, barrage, prop, Geo, L, groundAt, THREE } from '../story/bits.js';
import { SPOTS } from './den.js';
import { CREW } from './goods.js';

const O = 'Odile',
	SUN = 'Mr. Sunday',
	NAD = 'Nadia Quill',
	DELL = 'Inspector Dell',
	go = (at, run) => ({ at, run }),
	KNOCK = V(SPOTS.enter.x + 0.9, SPOTS.enter.y, SPOTS.enter.z);
/** Somebody standing in the back room when the lights come up. */
const visitor = (s, kind, o = {}) =>
	s.person(kind, KNOCK.x + (o.dx || 0.6), KNOCK.z + (o.dz || -0.4), 1.2, { y: SPOTS.enter.y, still: !!o.still, ...o });
const inside = async (s, text = 'Go back to the back room') => {
	if (s.g.home.at === 'den') return;
	s.goal(text, s.inDen(SPOTS.enter));
	await s.until(() => s.g.home.at === 'den');
	s.goal(null);
};
const beat = async (s, list, text, at) => {
	s.goal(() => `${text}: ${s.left(list)} left`, {
		get x() {
			return list.find((q) => q.hp > 0 && !q.gone)?.pos.x ?? at.x;
		},
		get z() {
			return list.find((q) => q.hp > 0 && !q.gone)?.pos.z ?? at.z;
		},
		y: 2.4,
	});
	await s.until(() => !s.left(list));
	s.goal(null);
};
const crewman = (id) => CREW.find((c) => c.id === id);
/** Take a corner from a gang, then put one of your own people on it. */
const corner = async (s, i, id, talk) => {
	const c = s.g.sb.gangs.crews[i],
		w = crewman(id);
	s.quiet = true;
	s.arm(['pistol', 60], ['smg', 200]);
	if (!s.st.flags['won' + i]) {
		s.crew(i);
		const n = c.d.name;
		s.goal(`Go to ${n}`, { x: c.x, z: c.z, y: 2.4 });
		await s.until(() => Math.hypot(s.g.focus.x - c.x, s.g.focus.z - c.z) < 34 || c.mad);
		await beat(s, c.men, `Take the corner from ${n}`, c);
		s.st.flags['won' + i] = true;
		c.keep = false;
	}
	await s.wait(1.2);
	s.hire(id);
	s.st.rep += 8;
	await s.wait(0.4);
	s.goal(`Talk to ${w.name}`, { x: c.x, z: c.z, y: 2.2 });
	const p = () => s.stood[id];
	await s.until(() => !!p());
	await s.use(V(c.x, groundAt(c.x, c.z), c.z), `Talk to ${w.name}`, 3);
	s.goal(null);
	s.face = p();
	await s.lines(w.name, ...talk);
	s.close();
	s.quiet = false;
	s.save();
};

/** Dealer Mode's story. Mistakes cost money rather than chapters, so every step can be picked up again from wherever you wake. `after` is what skipping an act should leave you with. */
export const ACTS = [
	{
		title: 'Marsh Flowers',
		about: 'A shop that has been shut since spring, and a telephone.',
		hour: 19.4,
		at: 'den',
		after: (s) => {
			s.flags.trade = true;
			s.goods.nightjar = { n: 6, q: 0.6 };
		},
		steps: [
			go('den', async (s) => {
				s.quiet = true;
				s.locked = 'Not yet. Answer the telephone.';
				await s.whisper('Marsh Flowers. Shut since spring. Somebody still changes the water in the buckets.', 5);
				s.goal('Answer the telephone', s.inDen(SPOTS.desk));
				s.g.audio.chime();
				await s.use(SPOTS.desk, 'Answer the telephone', 1.7);
				s.goal(null);
				await s.lines(
					O,
					'“You took your time. Is the roof still on? Good. Don’t sit in the chair, the chair’s only for looking at.”',
					'“I’m by the sea, with my sister, who snores. I am not coming back. So the shop’s yours, and I’ll tell you what the shop is.”',
					'“Forty years of flowers paid for the string. What paid for the shop is the pot at the back. We call it nightjar. It opens in the dark and people smoke it for the quiet.”',
				);
				const a = await s.say(O, '“You’re making a face. I can hear it.”', ['“You were a dealer?”', '“How much quiet?”']);
				await s.lines(
					O,
					a ? '“Enough to hear yourself. Most people only want the one evening of it.”' : '“I was a florist with regulars.”',
					'“There are seeds in the drawer. One pot, press it in with your thumb. Go on. I’ll wait.”',
				);
				s.close();
				s.st.seeds = Math.max(2, s.st.seeds);
				s.st.flags.quick = true;
			}),
			go('den', async (s) => {
				s.quiet = true;
				s.locked = 'The plant comes first.';
				const pots = () => s.st.pots.some((p) => p.crop);
				if (!pots()) {
					s.st.seeds = Math.max(1, s.st.seeds);
					s.goal('Plant a seed on the bench', s.inDen(SPOTS.pots[0]));
					await s.until(pots);
				}
				s.goal('Water it', s.inDen(SPOTS.pots[0]));
				await s.until(() => s.st.pots.some((p) => p.crop && p.w > 0.6));
				s.goal(null);
				await s.lines(
					O,
					'“Now leave it alone. That’s the whole trick. Water it when it droops, and don’t stand over it like a policeman.”',
					'“That first one’s from my own drawer, so it’ll be up in a minute. The rest take their time. If you’re bored, there’s a cot.”',
				);
				s.close();
				s.goal(() => {
					const p = s.st.pots.find((q) => q.crop);
					return p && p.g < 1 ? `Let it grow: ${Math.floor(p.g * 100)}%` : 'Cut the plant';
				}, s.inDen(SPOTS.pots[0]));
				await s.until(() => s.st.raw.n > 0 || s.st.goods.nightjar.n > 0);
				s.goal(null);
			}),
			go('den', async (s) => {
				s.quiet = true;
				s.locked = 'Trim it first.';
				if (!s.st.goods.nightjar.n) {
					if (!s.st.raw.n) s.st.raw = { n: 5, q: 0.6 };
					s.goal('Trim the leaf at the long table', s.inDen(SPOTS.trim));
					await s.until(() => s.st.goods.nightjar.n > 0);
				}
				s.goal(null);
				await s.wait(0.6);
				await s.lines(
					O,
					'“Paper bags. Not plastic. Plastic’s for goldfish.”',
					s.st.goods.nightjar.q > 0.7
						? '“And they sound neat. I can tell from how you’re breathing.”'
						: '“They sound crooked. You’ll get better, or you’ll get cheaper.”',
					'“You can’t sell to a room. So: three names. Write them in the laptop. It’s on the desk. My sister’s boy set it up, and it comes with you.”',
				);
				s.close();
				s.st.flags.trade = true;
			}),
		],
	},

	{
		title: 'Three Names',
		about: 'Wren, Mr. Pell, and a tram with nobody driving it.',
		at: undefined,
		after: (s) => {
			for (const id of ['wren', 'pell', 'tamsin']) Object.assign(s.people[id], { known: true, rel: 15 });
			s.money += 60;
			s.seeds += 3;
			s.rep = 8;
		},
		steps: [
			go(undefined, async (s) => {
				s.meetAll('wren', 'pell', 'tamsin');
				for (const [id, n] of [
					['wren', 1],
					['pell', 2],
					['tamsin', 1],
				])
					if (!s.st.people[id].want && !s.st.flags['first_' + id]) s.order(id, 'nightjar', n, false, true);
				for (const id of ['wren', 'pell', 'tamsin']) s.st.flags['first_' + id] = true;
				const near = () => ['wren', 'pell', 'tamsin'].filter((id) => s.st.people[id].want).map((id) => s.spot(id))[0];
				await s.reach('sold', 4, 'Sell to the names Odile gave you', {
					get x() {
						return (near() || s.spot('wren')).x;
					},
					get z() {
						return (near() || s.spot('wren')).z;
					},
					y: 2.3,
				});
			}),
			go(undefined, async (s) => {
				await s.wait(2);
				await s.call(
					O,
					'“Well? Did you say hello, or did you just hold it out like a parking ticket?”',
					'“People pay you for the leaf. They come back for the hello. It’s on the laptop, next to each name, how much they like you. I used to do hearts. You do what you want.”',
					'“Look behind the third photograph from the left. That’s seed money. That’s a joke. It’s also seeds.”',
				);
				s.pay(60, 'from behind a photograph');
				s.st.seeds += 3;
				s.save();
				s.goal('Go back and plant something', s.inDen(SPOTS.pots[0]));
				await s.until(() => s.st.pots.some((p) => p.crop));
				s.goal(null);
			}),
		],
	},

	{
		title: 'A Fifth',
		about: 'He always knocks. It’s the worst thing about him.',
		after: (s) => {
			s.flags.fifth = true;
			s.rep = 14;
			s.money += 40;
		},
		steps: [
			go(undefined, async (s) => {
				await inside(s);
				s.quiet = true;
				await s.wait(1.2);
				s.g.audio.door();
				await s.whisper('Three knocks. Then the door opens anyway.', 3.4);
				let p;
				await s.black(() => {
					s.put(true);
					p = visitor(s, 'm4', { dye: new THREE.Color('#d9d2c2') });
				});
				s.face = p;
				await s.lines(
					SUN,
					'“Good evening. I’m so sorry about the hour. I’m Mr. Sunday. I was very fond of your grandmother.”',
					'“I look after the corners. All of them. People who sell on my corners give me a fifth, and in return nothing happens to them.”',
				);
				const a = await s.say(SUN, '“You’ve sold a little already. Four, I think. To three people.”', ['“A fifth of what?”', '“And if I don’t?”']);
				await s.lines(
					SUN,
					a
						? '“Then something happens. I’m told it’s usually the hands.”  He says it the way you’d mention rain.'
						: '“Of all of it. I’m not greedy. I’m consistent.”',
					'“Two hundred and fifty, to begin. A welcome. I’ll be outside the piano shop when you have it. Don’t get up.”',
				);
				s.close();
				await s.black(() => s.unvisit());
				s.quiet = false;
			}),
			go(undefined, async (s) => {
				s.goal(() => `Have $250 for Mr. Sunday: $${Math.min(250, s.st.money)}`);
				await s.until(() => s.st.money >= 250);
				const at = s.front(-36, -36),
					p = s.person('m4', at.x, at.z, at.yaw, { dye: new THREE.Color('#d9d2c2') });
				s.goal('Take it to Mr. Sunday', { ...at, y: 2.4 });
				await s.use(p.pos, 'Pay Mr. Sunday', 2.6);
				s.goal(null);
				s.face = p;
				if (s.st.money < 250) {
					await s.say(SUN, '“That isn’t two hundred and fifty. I’ll wait. I’m very good at it.”');
					s.close();
					s.retry();
					return s.until(() => false);
				}
				s.pay(-250, 'to Mr. Sunday');
				p.count = 1;
				await s.lines(
					SUN,
					'He counts it without looking at it.',
					'“Thank you. You’d be amazed how many people try to be interesting about this part.”',
					'“Give her my love, when she rings. Tell her I still have the scissors.”',
				);
				s.close();
				s.st.flags.fifth = true;
				s.save();
			}),
			go(undefined, async (s) => {
				await s.wait(1.5);
				await s.call(
					O,
					'“He said what?”',
					'It’s the longest you’ve ever heard her not talk.',
					'“Pay him for now. Never be late, and never be early, early makes him curious. And don’t tell him anything about the old plant.”',
					['You', '“What old plant?”'],
					'“The one under the sheet. Don’t lift the sheet. How’s the weather?”',
				);
			}),
		],
	},

	{
		title: 'Porchlights',
		about: 'Orange, small, and only there if you go at night.',
		after: (s) => {
			s.flags.porch = true;
			s.goods.porch = { n: 6, q: 0.7 };
			s.rep = 20;
		},
		steps: [
			go(undefined, async (s) => {
				await s.call(
					'Tamsin',
					'“It’s Tamsin, from the tram. Quick, I’m at a red light.”',
					'“There’s something growing in the park. Little orange caps, all lit up, like somebody left the porch light on. I ate one on my break and the whole number 9 went very, very kind.”',
					'“They’re only there at night. If you can get me some more, I know four people who’d never ask where from.”',
				);
				s.st.flags.porch = true;
				s.save();
			}),
			go(undefined, async (s) => {
				s.lit = true;
				if (s.g.env.hour > 6 && s.g.env.hour < 19) {
					s.goal('Wait for dark, or sleep until evening', s.inDen(SPOTS.cot));
					let t = 0;
					await s.until((dt) => {
						t += dt;
						return s.g.env.hour >= 19 || s.g.env.hour < 6 || t > 45;
					});
				}
				const near = () =>
						s.beds
							.filter((b) => s.t > b.back)
							.sort((a, b) => Math.hypot(a.x - s.g.focus.x, a.z - s.g.focus.z) - Math.hypot(b.x - s.g.focus.x, b.z - s.g.focus.z))[0] || s.beds[0],
					got = s.tally('picked');
				s.goal(() => `Pick porchlights in the park: ${Math.min(4, got())} of 4`, {
					get x() {
						return near().x;
					},
					get z() {
						return near().z;
					},
					y: 1,
				});
				await s.until(() => got() >= 4);
				s.goal(null);
			}),
			go(undefined, async (s) => {
				s.lit = true;
				s.quiet = true;
				s.arm(['bat'], ['pistol', 40]);
				const f = s.g.focus,
					at = V(f.x, 0, f.z);
				if (Math.hypot(at.x, at.z - 50) > 90 || s.g.home.at) {
					at.set(0, 0, 40);
					s.goal('Go back to the park', { x: 0, z: 40, y: 2 });
					await s.until(() => !s.g.home.at && Math.hypot(s.g.focus.x, s.g.focus.z - 40) < 26);
				}
				await s.whisper('Torches, coming through the trees. Somebody else has been eating these.', 3.6);
				const list = s.squad(at, 4, { arms: ['bat', 'knife', 'bat', 'pistol'], hp: 70, acc: 0.22, r: 15, dye: '#7a4a1a', kinds: ['m5', 'm3', 'g2'] });
				s.g.emit('caption', '“That’s our patch. We named them.”', 3000);
				await beat(s, list, 'See off the pickers', at);
				s.st.rep += 4;
				s.save();
			}),
			go(undefined, async (s) => {
				s.lit = true;
				for (const id of ['tamsin', 'pell'])
					if (!s.st.flags['caps_' + id]) {
						s.st.flags['caps_' + id] = true;
						s.order(id, 'porch', 2, false, true);
					}
				const who = () => (s.st.people.tamsin.want ? s.spot('tamsin') : s.spot('pell'));
				await s.reach('porch', 4, 'Sell porchlights', {
					get x() {
						return who().x;
					},
					get z() {
						return who().z;
					},
					y: 2.3,
				});
			}),
		],
	},

	{
		title: 'Papers',
		about: 'One bag is one evening. Three rolls is three.',
		after: (s) => {
			s.flags.rolls = true;
			s.goods.nightroll = { n: 6, q: 0.7 };
			s.rep = 25;
			s.money += 40;
		},
		steps: [
			go(undefined, async (s) => {
				await s.call(
					O,
					'“How much are you getting for a bag? Don’t tell me. I’ll only have to sit down.”',
					'“You’re selling flour to people who want bread. Roll it. One bag, three rolls, and nobody has ever haggled over a thing that’s already the right shape.”',
					'“There’s a tray in the middle of the long table. My papers are on it. They’re leaf, not paper. It burns slower and it looks expensive.”',
				);
				s.st.flags.rolls = true;
				s.save();
			}),
			go(undefined, async (s) => {
				const got = s.tally('rolled');
				s.goal(
					() => (s.st.goods.nightjar.n || got() ? 'Roll a bag of nightjar at the long table' : 'You need a bag of nightjar to roll'),
					s.inDen(SPOTS.roll),
				);
				await s.until(() => got() >= 3);
				s.goal(null);
				await s.lines(
					O,
					s.st.goods.nightroll.q > 0.7
						? '“Read me the ends. Tight? Good. My hands were never that good before noon.”'
						: '“Loose at one end. It’s fine. You’ll sell the first ones to people who love you.”',
					'“And try one yourself. You can’t describe a thing you’ve only ever counted.”',
				);
				s.close();
			}),
			go(undefined, async (s) => {
				const ids = ['pell', 'wren', 'tamsin'];
				for (const [i, id] of ids.entries())
					if (!s.st.flags['rolls_' + id]) {
						s.st.flags['rolls_' + id] = true;
						s.order(id, 'nightroll', i ? 1 : 2, false, true);
					}
				const left = () => ids.filter((id) => s.st.people[id].want?.hold),
					T = () => s.spot(left()[0] || 'pell');
				s.goal(() => (s.st.goods.nightroll.n ? `Take the rolls round: ${3 - left().length} of 3` : 'Roll some more nightjar'), {
					get x() {
						return (s.st.goods.nightroll.n ? T() : s.inDen(SPOTS.roll)).x;
					},
					get z() {
						return (s.st.goods.nightroll.n ? T() : s.inDen(SPOTS.roll)).z;
					},
					get y() {
						return s.st.goods.nightroll.n ? 2.3 : s.inDen(SPOTS.roll).y;
					},
				});
				await s.until(() => !left().length);
				s.goal(null);
				await s.call(
					'Mr. Pell',
					'“I smoked one on the bench outside the hall. I heard the whole second movement, and nobody was playing.”',
					'“Whatever you charged me, you were wrong. Forty, for the pair. I’ve left the difference with the lady at the kiosk.”',
				);
				s.pay(40, 'the difference');
				s.st.rep += 3;
				s.save();
			}),
		],
	},

	{
		title: 'The Hearse',
		about: 'Nadia Quill delivers. Nobody pulls over a hearse.',
		after: (s) => {
			s.flags.supply = true;
			s.flags.names = true;
			s.up.lamp = 1;
			while (s.pots.length < 3) s.pots.push({ crop: null, g: 0, w: 0, care: 0 });
			s.seeds += 6;
			s.rep = 30;
			s.money += 80;
		},
		steps: [
			go(undefined, async (s) => {
				const g = s.g,
					X = 255.2,
					Z = 158,
					c = g.fleet.add('hearse', X, 0.05, Z, 0, 'parked');
				g.clearSpot(c);
				s.ride = c;
				const at = V(X + 3.4, groundAt(X + 3.4, Z), Z),
					p = s.person('f5', at.x, at.z, 1.5, { dye: new THREE.Color('#1c1c22') });
				await s.call(O, '“You can’t run a shop on two pots. Ring Nadia. No, she won’t answer. Go and stand near her car. It’s the long one.”');
				s.goal('Find Nadia Quill', { x: at.x, z: at.z, y: 2.3 });
				await s.use(p.pos, 'Talk to Nadia', 2.6);
				s.goal(null);
				s.face = p;
				await s.lines(
					NAD,
					'“You’re Odile’s. You have the eyebrows.”',
					'“Soil, seed, lamps, sugar. I move it in the coffin. You know how many times I’ve been stopped? People take their hats off.”',
				);
				const a = await s.say(NAD, '“I’ve one problem tonight. That car’s been reported stolen. It isn’t. It’s a disagreement with my brother.”', [
					'“I’ll drive it.”',
					'“What’s in the coffin?”',
				]);
				if (a) await s.say(NAD, '“Your lamps. A third pot. And a hundredweight of the best soil in the city. It’s from a very good neighborhood.”');
				await s.say(NAD, '“Get it to your back door before they work out which road you’re on, and it’s all yours.”');
				s.close();
			}),
			go(undefined, async (s) => {
				const g = s.g,
					X = 255.2,
					Z = 158,
					D = g.den.door;
				if (Math.hypot(g.focus.x - X, g.focus.z - Z) > 40)
					await s.black(() => {
						g.leaveCar(true);
						g.goTo(X + 3.4, Z + 1);
					});
				const c = g.fleet.add('hearse', X, 0.05, Z, 0, 'parked');
				g.clearSpot(c);
				s.ride = c;
				s.goal('Get in the hearse', { x: X, z: Z, y: 2.2 });
				await s.until(() => g.car === c);
				g.sb.police.raise(2.2, 2);
				s.clock = { left: 170, over: () => g.emit('blackout', () => s.retry('Her brother got to it first. Go again.')) };
				s.goal('Drive the hearse to the back room', { x: D.x, z: D.z, y: 2.4 });
				await s.until(() => {
					if (c.dmg?.dead) {
						s.clock.over();
						return false;
					}
					return Math.hypot(c.pos.x - D.x, c.pos.z - D.z) < 17;
				});
				s.clock = null;
				await s.black(() => {
					g.leaveCar(true);
					g.sb.police.clear();
					g.fleet.remove(c);
					s.ride = null;
					s.put(true);
				});
				s.st.up.lamp = 1;
				if (s.st.pots.length < 3) s.st.pots.push({ crop: null, g: 0, w: 0, care: 0 });
				s.st.seeds += 6;
				s.st.flags.supply = true;
				s.st.flags.names = true;
				s.save();
				await s.whisper('Purple lamps. A third pot. Six seeds. The coffin was empty when she took it back, and she seemed disappointed.', 6);
				await s.call(
					NAD,
					'“You drive like the bereaved. Good.”',
					'“From now on you order on the laptop and I leave it by the back door. Cash in the bucket with the lilies.”',
					'“And there are people out there who don’t know your name yet. Pale marks on your map. Give one of them a taste. Free. It’s the only thing I’ve ever seen work.”',
				);
			}),
			go(undefined, async (s) => {
				const n = () => Object.entries(s.st.people).filter(([id, q]) => q.known && !['wren', 'pell', 'tamsin'].includes(id)).length,
					next = () => s.pins().find((p) => p.faint) || s.spot('ozzie');
				s.goal(() => `Give a taste to people who don’t know you: ${Math.min(2, n())} of 2`, {
					get x() {
						return next().x;
					},
					get z() {
						return next().z;
					},
					y: 2.3,
				});
				await s.until(() => n() >= 2);
				s.goal(null);
				await s.wait(2);
			}),
		],
	},

	{
		title: 'The 14',
		about: 'A bus driver without a bus, on a corner that isn’t his.',
		after: (s) => {
			s.crew.bus.on = true;
			s.flags.won0 = true;
			s.rep = 42;
			s.money += 100;
		},
		steps: [
			go(undefined, async (s) => {
				await s.reach('earned', 160, 'Earn money');
				await s.wait(1);
				await s.call(
					'A voice you don’t know',
					'“Is this the flower people? They call me Bus. I drove the 14 for nineteen years. I know everybody on it.”',
					'“I want to sell for you. Only I’m on the corner of Moss Street and I asked the wrong lads, and now I’m sort of not allowed to leave.”',
				);
			}),
			go(undefined, async (s) => {
				await corner(s, 0, 'bus', [
					'“You came. Nobody comes. Do you know how many times I’ve waited for somebody running, and held the doors?”',
					'“Here’s how it goes. You bring me bags. I sell them. I keep a fifth. A real fifth, not his kind.”',
					'“I’ll be here every day. I’m very good at being in the same place.”',
				]);
			}),
			go(undefined, async (s) => {
				const c = s.g.sb.gangs.crews[0],
					T = { x: c.x, z: c.z, y: 2.2 };
				if (!s.st.flags.fed_bus) {
					s.goal('Give Bus some bags to sell', T);
					await s.until(() => s.st.flags.fed_bus);
				}
				await s.reach('taken', 25, 'Collect Bus’s first takings, in dollars', T);
				await s.call(
					O,
					'“You’ve an employee. My goodness. Pay him on time and ask about his mother.”',
					'“But that was one of Mr. Sunday’s corners. You know that. He’ll know it by breakfast.”',
				);
			}),
		],
	},

	{
		title: 'Loose Change',
		about: 'Ten people nobody looks at, who see everything.',
		after: (s) => {
			s.flags.street = true;
			s.feed += 4;
			s.seeds += 3;
			s.rep = 48;
			s.count.street = 3;
		},
		steps: [
			go(undefined, async (s) => {
				await s.call(
					'Bus',
					'“Boss, there’s a fella asleep against the wall round from me. Ferris. He wants to know what he can have for what’s in his pocket.”',
					'“I told him that’s not how prices work. He said that’s exactly how prices work.”',
					'“You could say no. They’re out there every night, though. They see who goes in where.”',
				);
				s.st.flags.street = true;
				const got = s.tally('street'),
					near = () =>
						['ferris', 'nell', 'captain', 'jonah', 'gus']
							.map((id) => s.street.spot(s.street.who(id)))
							.sort((a, b) => Math.hypot(a.x - s.g.focus.x, a.z - s.g.focus.z) - Math.hypot(b.x - s.g.focus.x, b.z - s.g.focus.z))[0];
				s.goal(
					() =>
						Object.values(s.st.goods).some((l) => l.n) || got() >= 3
							? `Sell or give something to people sleeping out: ${Math.min(3, got())} of 3`
							: 'Make something to sell first',
					{
						get x() {
							return near().x;
						},
						get z() {
							return near().z;
						},
						y: 2,
					},
				);
				await s.until(() => got() >= 3);
				s.goal(null);
				s.save();
			}),
			go(undefined, async (s) => {
				const g = s.g,
					N = s.street.spot(s.street.who('nell')),
					at = V(N.x + Math.sin(N.ry) * 2.4, 0, N.z + Math.cos(N.ry) * 2.4);
				s.quiet = true;
				s.arm(['bat'], ['pistol', 40]);
				await s.wait(1.4);
				await s.call(
					'Moth Eddie',
					'“It’s Eddie. I borrowed a phone. Don’t ask from who.”',
					'“There’s men in grey jackets going round with a cart. They’re tidying. That’s the word they’re using. Everybody’s blankets, straight in the cart.”',
					'“They’re at Nell’s now. She’s ninety pounds and she’s got a spoon.”',
				);
				s.goal('Get to Old Nell', { x: at.x, z: at.z, y: 2.2 });
				await s.until(() => !g.home.at && Math.hypot(g.focus.x - at.x, g.focus.z - at.z) < 26);
				for (let w = 0; w < 2; w++) {
					const men = s.squad(at, 4 + w, {
						kinds: ['m2', 'm5', 's1'],
						dye: '#6a6e72',
						arms: w ? ['bat', 'pistol', 'bat', 'knife', 'pistol'] : ['bat', 'bat', 'knife', 'bat'],
						hp: 75 + w * 10,
						acc: 0.2,
						r: 8 + w * 5,
					});
					g.emit('caption', w ? 'The ones with the cart have come back for it.' : '“Mr. Sunday likes his pavements clear.”', 3200);
					await beat(s, men, w ? 'The rest of the grey jackets' : 'Stop the grey jackets', at);
					await s.wait(0.8);
				}
				s.st.rep += 4;
				s.save();
			}),
			go(undefined, async (s) => {
				const N = s.street.spot(s.street.who('nell')),
					at = V(N.x + Math.sin(N.ry) * 0.8, groundAt(N.x, N.z), N.z + Math.cos(N.ry) * 0.8);
				s.quiet = true;
				s.goal('Talk to Old Nell', { x: at.x, z: at.z, y: 2 });
				await s.use(at, 'Talk to Old Nell', 2.8);
				s.goal(null);
				s.face = s.street.here.nell || null;
				await s.lines(
					'Old Nell',
					'“Sit down, you’re making the place look official.”',
					'“Odile brought me soup in this. Every Thursday, eleven years. I kept the jar. I’ve been keeping things in it.”',
					'“Food for your plants. It’s mostly eggshell and spite. And three seeds that fell out of her coat.”',
					'“That boy with the scissors used to come with her. Emmett. He never could look at us. Some people think it’s catching.”',
				);
				s.close();
				s.st.feed += 4;
				s.st.seeds += 3;
				for (const id of ['nell', 'moth', 'ferris']) s.st.drift[id].rel = Math.max(40, s.st.drift[id].rel);
				s.g.emit('toast', '4 scoops of plant food, 3 seeds');
				s.save();
			}),
		],
	},

	{
		title: 'Hush',
		about: 'Odile’s recipe, and the machine that used to make mints.',
		after: (s) => {
			s.up.press = 1;
			s.sugar += 2;
			s.goods.hush = { n: 6, q: 0.7 };
			s.rep = 55;
		},
		steps: [
			go(undefined, async (s) => {
				await s.call(
					O,
					'“Not everybody smokes. Half my best customers were choirs. For them I made Hush.”',
					'“It’s a boiled sweet. Sugar, color, and a syrup of the leaf. Out in the dark behind the long table there’s a candy press. It made mints for a hotel. The hotel is gone. The mints were terrible.”',
					'“It’s seized. Nadia’s cousin will want a hundred and twenty for the part.”',
				);
				s.goal(() => `Have $120 for the press: $${Math.min(120, s.st.money)}`);
				await s.until(() => s.st.money >= 120);
				await inside(s);
				s.goal('Fix the candy press', s.inDen(SPOTS.press));
				await s.use(V(SPOTS.press.x - 1.1, SPOTS.press.y - 0.946, SPOTS.press.z), 'Fit the new part. $120', 1.4);
				s.pay(-120, 'for the part');
				s.st.up.press = 1;
				s.st.sugar += 2;
				s.g.audio.gunClick('ready');
				s.g.sb.sparkle(V(SPOTS.press.x, SPOTS.press.y + 0.3, SPOTS.press.z), 22);
				s.goal(null);
				s.save();
				await s.whisper('It wakes up smelling of mint.', 3.4);
			}),
			go(undefined, async (s) => {
				if (s.st.up.press && !s.st.sugar) s.st.sugar = 1;
				const got = s.tally('hush');
				s.goal(() => (s.st.goods.nightjar.n < 2 ? 'You need two bags of nightjar for a pan' : 'Press a pan of Hush'), s.inDen(SPOTS.press));
				await s.until(() => got() >= 8);
				s.goal(null);
				await s.lines(O, '“Read me one. What color did you do? No, don’t tell me. It’s pink. It’s always pink the first time.”');
				s.close();
			}),
			go(undefined, async (s) => {
				s.meetAll('bea', 'mina');
				for (const id of ['bea', 'mina'])
					if (!s.st.flags['tin_' + id]) {
						s.st.flags['tin_' + id] = true;
						s.order(id, 'hush', 2, false, true);
					}
				await s.call(
					'Bea',
					'“I judge cakes. I’ve had sugar from forty countries and I haven’t slept since the regional finals. Odile used to send me a tin.”',
					'“There’s a woman at the pool who needs one too. She talks to the water. I don’t think it’s talking back.”',
				);
				const T = () => (s.st.people.bea.want?.hold ? s.spot('bea') : s.st.people.mina.want?.hold ? s.spot('mina') : s.spot('bea'));
				await s.until(() => {
					s.aim ||
						s.goal(
							() => {
								const n = ['bea', 'mina'].filter((id) => s.st.people[id].want?.hold).length;
								return `Take Hush to Bea and Mina: ${2 - n} of 2`;
							},
							{
								get x() {
									return T().x;
								},
								get z() {
									return T().z;
								},
								y: 2.3,
							},
						);
					return !s.st.people.bea.want?.hold && !s.st.people.mina.want?.hold;
				});
				s.goal(null);
			}),
		],
	},

	{
		title: 'Somebody Who Can’t Sleep',
		about: 'He’s a policeman. He’s also very tired.',
		after: (s) => {
			s.flags.dell = true;
			s.rep = 64;
			s.money += 150;
		},
		steps: [
			go(undefined, async (s) => {
				await inside(s);
				s.quiet = true;
				await s.wait(1);
				await s.whisper('Somebody is standing outside the door, not knocking.', 3.6);
				let p;
				await s.black(() => {
					s.put(true);
					p = visitor(s, 's1', { dye: new THREE.Color('#2c3444') });
				});
				s.face = p;
				await s.lines(
					DELL,
					'“Dell. Inspector. I’m not here.”',
					'“I’ve been awake nineteen days. I found one of your sweets in an evidence bag. I ate the evidence.”',
					'“I slept for eleven hours. I dreamed about a lake. I don’t know any lakes.”',
				);
				const a = await s.say(DELL, '“I could close this place with a phone call. I would rather have six more.”', [
					'Sell to him',
					'Show him the door',
				]);
				if (!a) {
					const k = s.st.goods.hush.n >= 6 ? 'hush' : 'nightjar',
						n = Math.min(6, s.st.goods[k].n);
					s.st.goods[k].n -= n;
					if (n) s.pay(n * 30, 'from an inspector');
					await s.lines(
						DELL,
						n
							? '“This is more than I make in a day. That’s a joke. It’s quite close, though.”'
							: '“You’re out? Then I’ll come back. I’ve nothing but time.”',
					);
					s.st.flags.dell = 1;
				} else {
					await s.lines(
						DELL,
						'“That’s fair. That’s what I’d do.”  He doesn’t move. “I’m going to help you anyway. Then you’ll owe me, and I’ll sleep.”',
					);
					s.st.flags.dell = 2;
				}
				await s.lines(
					DELL,
					'“Sunday has a friend at the lock-up in the yards. There’s a crate there with your grandmother’s name on it. From before I was born.”',
					'“I’d want to know what was in that, if I were you. The lads guarding it can’t aim.”',
				);
				s.close();
				await s.black(() => s.unvisit());
				s.save();
			}),
			go(undefined, async (s) => {
				s.quiet = true;
				const X = -336.9,
					Z = 236.9,
					y = groundAt(X, Z);
				s.arm(['pistol', 60], ['smg', 180]);
				const G = new Geo();
				G.set({ color: '#7a5a36', layer: L.wood, rough: 0.8 }).box(0, 0, 0, 1.1, 0.7, 0.75, { faces: 'nsewtb' });
				G.set({ color: '#c9a040', metal: 0.7, rough: 0.4 })
					.box(0, 0.12, 0, 1.13, 0.05, 0.78, { faces: 'nsewtb' })
					.box(0, 0.52, 0, 1.13, 0.05, 0.78, { faces: 'nsewtb' });
				prop(s, G, X, y, Z);
				s.goal('Find the lock-up in the yards', { x: X, z: Z, y: 2.4 });
				await s.until(() => !s.g.home.at && Math.hypot(s.g.focus.x - X, s.g.focus.z - Z) < 40);
				const men = s.squad(V(X, 0, Z), 6, {
					kinds: ['s1', 'm2', 'm5'],
					dye: '#3a4a6a',
					arms: ['pistol', 'bat', 'smg', 'pistol', 'bat', 'shotgun'],
					r: 6,
					acc: 0.24,
				});
				await beat(s, men, 'Deal with the lock-up’s friends', { x: X, z: Z });
				s.goal('Open the crate', { x: X, z: Z, y: 1.4 });
				await s.use(V(X, y, Z), 'Open the crate', 2.4);
				s.goal(null);
				await s.lines(
					'The crate',
					'A pair of long black scissors, wrapped in a tea towel. A photograph: Odile, young, and a boy of about fifteen holding a cutting in a jam jar.',
					'On the back, in her writing: Emmett, first week. Good hands. Don’t let him near the sheet.',
				);
				s.close();
				s.st.flags.photo = true;
				s.st.rep += 6;
				s.save();
			}),
		],
	},

	{
		title: 'Broken Glass',
		about: 'The door is open. You didn’t leave it open.',
		after: (s) => {
			s.rep = 74;
			s.seeds += 4;
		},
		steps: [
			go(undefined, async (s) => {
				await s.reach('sold', 8, 'Keep the business going. Sell');
				await s.call(
					'Bus',
					'“Boss? I’m looking at your shop. From the bus shelter. There’s a lot of people in it and none of them are buying flowers.”',
				);
			}),
			go(undefined, async (s) => {
				s.quiet = true;
				s.arm(['pistol', 60], ['shotgun', 32]);
				const g = s.g,
					D = g.den.door;
				if (g.home.at === 'den')
					await s.black(() => {
						s.put(false);
						g.goTo(D.x + 14, D.z + 30);
					});
				s.goal('Get back to the shop', { x: D.x, z: D.z, y: 2.4 });
				await s.until(() => !g.home.at && Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 34);
				const at = V(D.x + 5, 0, D.z);
				for (let w = 0; w < 2; w++) {
					const men = s.squad(at, 5 + w, {
						dye: '#96302c',
						r: 6 + w * 5,
						hp: 90 + w * 15,
						arms: w ? ['smg', 'pistol', 'machete', 'shotgun', 'pistol', 'bat'] : ['bat', 'pistol', 'bat', 'knife', 'pistol'],
					});
					g.emit('caption', w ? 'A second car. Same coats.' : '“Mr. Sunday says you’re late.”  You aren’t.', 3200);
					await beat(s, men, w ? 'The rest of them' : 'Clear them out of the shop', at);
					await s.wait(1);
				}
				s.goal('See what’s left', s.inDen(SPOTS.enter));
				await s.until(() => g.home.at === 'den');
				s.goal(null);
				if (!s.st.flags.smashed) {
					s.st.flags.smashed = true;
					for (const p of s.st.pots) if (p.crop && p.crop !== 'old') p.g = Math.min(p.g, 0.35);
					s.st.seeds += 4;
					s.save();
				}
				await s.whisper(
					'Soil everywhere. They cut what they could reach. The thing under the sheet hasn’t been touched. They walked around it.',
					6.5,
				);
			}),
			go(undefined, async (s) => {
				await s.call(
					O,
					'“Is it standing? Is the sheet on?”',
					'“Good. Then they were told not to. He’s still afraid of it.”',
					['You', '“Who’s Emmett?”'],
					'The line hums. Somebody is snoring, a long way off.',
					'“He was my stall boy. He swept up. I’ll tell you when I can see your face.”',
					'“First, take his corners. All of them. A man like that isn’t a person, he’s a route. Break the route.”',
				);
			}),
		],
	},

	{
		title: 'Nine Lanterns',
		about: 'The second corner. They have better shoes.',
		after: (s) => {
			s.crew.cricket.on = true;
			s.flags.won1 = true;
			s.rep = 86;
			s.money += 120;
		},
		steps: [
			go(undefined, async (s) => {
				await corner(s, 1, 'cricket', [
					'“You’re the one! I sold umbrellas on this corner in a drought. Forty in a day. You know what they said about it? Nothing. They were too busy holding umbrellas.”',
					'“I keep a quarter. I’m worth a third.”',
				]);
				await s.wait(1);
			}),
			go(undefined, async (s) => {
				await s.reach('earned', 420, 'Earn money, from both corners and your own two feet');
				await s.call(
					SUN,
					'“I had a fifth. Now I have rather less than a fifth. I’ve been trying to work out what to call it.”',
					'“I’d like us to meet somewhere quiet. No? No. Well. I’ve sent a car.”',
				);
			}),
		],
	},

	{
		title: 'Copycat',
		about: 'Somebody is selling lettuce with your moth on it.',
		after: (s) => {
			s.rep = 90;
			s.money += 90;
		},
		steps: [
			go(undefined, async (s) => {
				await s.reach('sold', 5, 'Keep the business going. Sell');
				await s.call(
					'Cricket',
					'“Boss, are you selling something called Dayjar?”',
					'“Because somebody is. Yellow bags. Your moth, only it’s smiling. I bought one. It’s lettuce. It’s been painted.”',
					'“People are taking it back to *me*. A man threw a salad at me. I want it to stop.”',
				);
				const p = s.st.people;
				for (const id in p) if (p[id].known) p[id].rel = Math.max(0, p[id].rel - 4);
				s.save();
			}),
			go(undefined, async (s) => {
				const g = s.g,
					X = 144.8,
					Z = -60;
				s.quiet = true;
				s.arm(['pistol', 60], ['molotov']);
				if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 50)
					await s.black(() => {
						g.leaveCar(true);
						g.goTo(X - 3.5, Z + 1);
						g.env.hour = 21.5;
					});
				const c = g.fleet.add('bike', X, 0.05, Z, 0, 'parked');
				c.tint.set('#24483c');
				g.clearSpot(c);
				s.ride = c;
				await s.whisper('Cricket’s bike. Three stalls, all over town, and they close when the paint dries.', 4.4);
				const spots = [
						[36, -36],
						[-64, 136],
						[164, 164],
					].map(([x, z]) => s.front(x, z)),
					heap = () => {
						const G = new Geo();
						G.set({ color: '#7a5a36', layer: L.wood, rough: 0.9 }).box(0, 0, 0, 1.5, 0.75, 0.7, { faces: 'nsewt' });
						G.set({ color: '#e8c83a', layer: L.plaster, rough: 0.9 }).box(0, 0.75, 0, 1.6, 0.03, 0.8, { faces: 'nsewt' });
						for (let k = 0; k < 14; k++)
							G.set({ color: k % 3 ? '#e8c83a' : '#7fbf4a', layer: L.plaster, rough: 0.95 }).box(
								-0.62 + (k % 7) * 0.2,
								0.78 + Math.floor(k / 7) * 0.13,
								(k % 2) * 0.2 - 0.12,
								0.13,
								0.14,
								0.1,
								{ faces: 'nsewt', rot: Math.sin(k * 9) * 0.4 },
							);
						for (const m of [-1, 1]) G.set({ color: '#5a4636', layer: L.wood }).tube([m * 0.72, 0, 0.3], [m * 0.72, 2.1, 0.3], 0.03, 0.03, 7);
						G.set({ color: '#e8c83a', layer: L.plaster, rough: 0.9 }).box(0, 1.75, 0.3, 1.5, 0.36, 0.03, { faces: 'nsew' });
						return G;
					};
				const S = spots.map((q) => ({ ...q, m: prop(s, heap(), q.x, groundAt(q.x, q.z), q.z), lit: false }));
				for (const q of S) q.m.rotation.y = q.yaw;
				const next = () =>
					S.filter((q) => !q.lit).sort((a, b) => Math.hypot(a.x - g.focus.x, a.z - g.focus.z) - Math.hypot(b.x - g.focus.x, b.z - g.focus.z))[0] ||
					S[0];
				s.clock = { left: 230, over: () => g.emit('blackout', () => s.retry('They packed up and moved. Go again.')) };
				s.goal(() => `Burn the lettuce: ${S.filter((q) => q.lit).length} of 3`, {
					get x() {
						return next().x;
					},
					get z() {
						return next().z;
					},
					y: 2.6,
				});
				for (let k = 0; k < 3; k++) {
					const uses = S.filter((q) => !q.lit).map((q) => ({ at: V(q.x, groundAt(q.x, q.z), q.z), r: 3, text: 'Set light to it', q }));
					let hit = null;
					for (const u of uses) {
						u.go = () => {
							hit = u.q;
						};
						s.uses.push(u);
					}
					await s.until(() => hit);
					s.uses = [];
					hit.lit = true;
					g.sb.ignite(V(hit.x, groundAt(hit.x, hit.z), hit.z), 1.2);
					g.audio.whoosh();
					g.emit(
						'caption',
						['It smells of salad dressing.', 'The moth stops smiling.', 'Somewhere, a man in a yellow coat puts down his fork.'][k],
						3000,
					);
					if (k === 1) g.sb.police.raise(1.2, 1);
				}
				s.clock = null;
				s.goal(null);
				s.save();
				const f = V(g.focus.x, 0, g.focus.z);
				await s.wait(1.2);
				g.emit('caption', '“THAT WAS ORGANIC,” says somebody very large.', 3400);
				const men = s.squad(f, 5, { dye: '#e8c83a', arms: ['bat', 'pistol', 'machete', 'smg', 'pistol'], r: 13, hp: 85, acc: 0.24 });
				await beat(s, men, 'The Dayjar company', f);
				s.pay(90, 'from a yellow bag');
				s.st.rep += 6;
				s.save();
			}),
			go(undefined, async (s) => {
				await s.wait(1);
				await s.call('Cricket', '“A woman just apologized to me. For the salad.”', '“She said she should have known. She said yours never smiled.”');
				const p = s.st.people;
				for (const id in p) if (p[id].known) p[id].rel = Math.min(100, p[id].rel + 10);
				s.save();
			}),
		],
	},

	{
		title: 'He’s Sent a Car',
		about: 'Several, in fact.',
		after: (s) => {
			s.rep = 94;
		},
		steps: [
			go(undefined, async (s) => {
				s.quiet = true;
				s.arm(['pistol', 60], ['smg', 240]);
				const g = s.g,
					D = g.den.door,
					X = 144.8,
					Z = 210;
				if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 60)
					await s.black(() => {
						g.leaveCar(true);
						g.goTo(X - 4.5, Z + 2);
						g.env.hour = 22.4;
					});
				const c = g.fleet.add('muscle', X, 0.05, Z, 0, 'parked');
				c.tint.set('#24483c');
				g.clearSpot(c);
				s.ride = c;
				s.goal('Get in your car', { x: X, z: Z, y: 2.2 });
				await s.until(() => g.car === c);
				g.emit('caption', 'Headlights come on behind you. Then more headlights.', 3600);
				const over = () => g.emit('blackout', () => s.retry('They caught up. Go again.'));
				s.clock = { left: 100, over };
				const stops = [
					[50, 150],
					[-50, 50],
					[-150, -50],
				].map(([x, z]) => ({ x, z, done: false }));
				s.goal('Get home. Don’t stop for the men in the road', { x: D.x, z: D.z, y: 2.4 });
				let men = [];
				await s.until(() => {
					for (const q of stops)
						if (!q.done && Math.hypot(g.focus.x - q.x, g.focus.z - q.z) < 70) {
							q.done = true;
							men = men.concat(s.squad(V(q.x, 0, q.z), 3, { r: 5, dye: '#1c1c22', arms: ['smg', 'pistol', 'shotgun'], acc: 0.2, hp: 80 }));
						}
					if (c.dmg?.dead) {
						s.clock.over();
						return false;
					}
					return Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 20;
				});
				s.clock = null;
				g.leaveCar(true);
				g.sb.combat.clear('double');
				const last = s.squad(V(D.x + 5, 0, D.z), 4, { r: 9, dye: '#1c1c22', arms: ['pistol', 'smg', 'bat', 'pistol'] });
				await beat(s, last, 'They followed you home', D);
				s.save();
			}),
			go(undefined, async (s) => {
				await s.wait(1);
				await s.call(
					DELL,
					s.st.flags.dell === 2
						? '“You never sold me anything, so I’m not repaying anything. I’m just talking.”'
						: '“I heard a noise in the district I’m not in.”',
					'“Harbor Kings have a van. White. It’s got everything Sunday has taken from people this month, by weight. It never leaves the harbor side.”',
					'“I’m going to be looking the other way tomorrow. It’s where the lake is.”',
				);
			}),
		],
	},

	{
		title: 'By Weight',
		about: 'One white van, everybody’s fifth.',
		after: (s) => {
			s.crew.coat.on = true;
			s.flags.won2 = true;
			s.goods.nightjar.n += 10;
			s.goods.nightjar.q ||= 0.7;
			s.rep = 108;
			s.money += 260;
		},
		steps: [
			go(undefined, async (s) => {
				await corner(s, 2, 'coat', [
					'“I’m cold,” says Two-Coat. “I’m always cold. I’ve got two coats on.”',
					'“Kings never paid me. Three winters. I keep three in ten and I don’t get searched. Nobody wants to. They say it’s like opening a cupboard.”',
					'“Van’s round the side. Keys are in it. Who’d steal from him?”',
				]);
			}),
			go(undefined, async (s) => {
				const g = s.g,
					k = g.sb.gangs.crews[2],
					X = k.x < 300 ? 255.2 : 344.8,
					Z = k.z,
					D = g.den.door;
				if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 70)
					await s.black(() => {
						g.leaveCar(true);
						g.goTo(X + (k.x < 300 ? 4 : -4), Z + 3);
					});
				const c = g.fleet.add('van', X, 0.05, Z, 0, 'parked');
				c.tint.set('#f2f0ea');
				g.clearSpot(c);
				s.ride = c;
				s.goal('Take the white van', { x: X, z: Z, y: 2.4 });
				await s.until(() => g.car === c);
				g.sb.police.raise(3.2, 3);
				s.clock = { left: 210, over: () => g.emit('blackout', () => s.retry('You lost the van. Go again.')) };
				s.goal('Bring the van home', { x: D.x, z: D.z, y: 2.4 });
				await s.until(() => {
					if (c.dmg?.dead) {
						s.clock.over();
						return false;
					}
					return Math.hypot(c.pos.x - D.x, c.pos.z - D.z) < 18;
				});
				s.clock = null;
				await s.black(() => {
					g.leaveCar(true);
					g.sb.police.clear();
					g.fleet.remove(c);
					s.ride = null;
					s.put(true);
				});
				s.st.goods.nightjar = { n: s.st.goods.nightjar.n + 14, q: Math.max(0.6, s.st.goods.nightjar.q) };
				s.pay(240, 'under the spare wheel');
				s.st.rep += 8;
				s.save();
				await s.whisper('Fourteen bags with other people’s handwriting on them. You keep the bags. You write down the names.', 6);
			}),
		],
	},

	{
		title: 'Lights Out',
		about: 'He can’t find the plants, so he’s turned off the night.',
		after: (s) => {
			s.up.lamp = 1;
			s.rep = 114;
		},
		steps: [
			go(undefined, async (s) => {
				await inside(s);
				s.quiet = true;
				await s.wait(1.6);
				s.out = true;
				s.g.audio.boom(60);
				await s.whisper('Everything stops humming at once.', 3.4);
				await s.call(
					DELL,
					'“I’m looking at a map of the district. One street is dark. Guess whose.”',
					'“There’s a switch-house in the yards. Four men and a fuse board. Your lamps have maybe ten minutes in them before the leaf starts to turn.”',
					'“Somebody wrote the order on the back of my hand. I don’t remember it happening. It says: *green sings, blue lies, red waits.*”',
				);
			}),
			go(undefined, async (s) => {
				const g = s.g,
					X = -363,
					Z = 163,
					y = groundAt(X, Z);
				s.out = true;
				s.quiet = true;
				s.arm(['pistol', 60], ['smg', 240], ['shotgun', 24]);
				const board = [
					['#3dff8a', 'green'],
					['#ff4d55', 'red'],
					['#4fa8ff', 'blue'],
				].map(([c, n], i) => {
					const G = new Geo();
					G.set({ color: '#4a5256', layer: L.metal, metal: 0.4, rough: 0.5 }).box(0, 0, 0, 0.8, 1.9, 0.5, { faces: 'nsewt' });
					G.set({ color: '#1b1e21', rough: 0.5 }).box(0, 0.7, 0.26, 0.5, 0.8, 0.03, { faces: 'nsewt' });
					G.set({ color: c, glow: 1.4 }).sphere(0, 1.7, 0.27, 0.07, 12);
					G.set({ color: '#c9a040', metal: 0.6, rough: 0.3 }).tube([0, 0.95, 0.3], [0, 1.3, 0.42], 0.03, 0.045, 9);
					const m = prop(s, G, X + (i - 1) * 1.7, y, Z);
					return { n, m, x: X + (i - 1) * 1.7 };
				});
				s.clock = { left: 300, over: () => g.emit('blackout', () => s.retry('The leaf turned. Go again, faster.')) };
				s.goal('Find the switch-house in the yards', { x: X, z: Z, y: 2.6 });
				await s.until(() => !g.home.at && Math.hypot(g.focus.x - X, g.focus.z - Z) < 40);
				const men = s.squad(V(X, 0, Z + 3), 6, {
					dye: '#6a6e72',
					arms: ['smg', 'pistol', 'shotgun', 'bat', 'pistol', 'smg'],
					r: 6,
					acc: 0.24,
					hp: 90,
				});
				await beat(s, men, 'Deal with the men at the switch-house', { x: X, z: Z });
				const order = ['green', 'red', 'blue'];
				let n = 0;
				s.goal(() => `Throw the switches in the right order: ${n} of 3`, { x: X, z: Z + 1, y: 2.6 });
				g.emit('caption', 'Green sings. Red waits. Blue lies, so blue goes last.', 6000);
				while (n < 3) {
					let hit = null;
					for (const b of board)
						s.uses.push({
							at: V(b.x, y, Z + 0.7),
							r: 0.95,
							text: `Throw the ${b.n} switch`,
							go: () => {
								hit = b;
							},
						});
					await s.until(() => hit);
					s.uses = [];
					if (hit.n === order[n]) {
						n++;
						g.audio.gunClick('ready');
						g.audio.tone('steps', 300 + n * 160, 0.3, 0.3, { to: 420 + n * 200 });
						g.sb.sparkle(V(hit.x, y + 1.6, Z + 0.4), 14);
					} else {
						n = 0;
						g.sb.hurt(12);
						g.shake = 0.8;
						g.audio.boom(200);
						g.emit('caption', 'It bites. All three handles drop.', 2600);
					}
					await s.wait(0.5);
				}
				s.clock = null;
				s.out = false;
				s.goal(null);
				g.audio.boom(50);
				await s.whisper('Far off, one street at a time, the windows come back.', 4);
				s.st.rep += 6;
				s.save();
			}),
			go(undefined, async (s) => {
				const g = s.g,
					D = g.den.door;
				s.quiet = true;
				s.arm(['pistol', 60], ['smg', 200]);
				await s.call('Bus', '“Boss, the lights are on, so now they can see the door. They’re coming to the door.”');
				s.goal('Hold the shop', { x: D.x, z: D.z, y: 2.4 });
				if (g.home.at === 'den') s.goal('Go outside and hold the shop', { x: SPOTS.out.x, z: SPOTS.out.z, y: SPOTS.out.y + 1 });
				await s.until(() => !g.home.at && Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 34);
				const men = s.squad(V(D.x + 5, 0, D.z), 7, {
					dye: '#6a6e72',
					r: 11,
					hp: 95,
					acc: 0.26,
					arms: ['smg', 'pistol', 'shotgun', 'bat', 'pistol', 'machete', 'smg'],
				});
				await beat(s, men, 'Hold the shop', D);
				s.pay(80, 'out of grey pockets');
				await s.call(
					O,
					'“You got the lamps back on? By yourself?”',
					'She doesn’t say anything for a while. Somebody has stopped snoring.',
					'“Right,” says Odile. “Right. What time’s the first train.”',
				);
				s.save();
			}),
		],
	},

	{
		title: 'Under the Sheet',
		about: 'She came on the early train, with one bag.',
		after: (s) => {
			s.flags.oldlady = true;
			s.flags.cuttings = 0;
			s.up.blades = 1;
			s.goods.nightjar.n += 6;
			s.goods.nightjar.q = 0.85;
			s.rep = 120;
		},
		steps: [
			go(undefined, async (s) => {
				await inside(s);
				s.quiet = true;
				await s.wait(0.8);
				let p;
				await s.black(() => {
					s.g.env.hour = 5.6;
					s.put(true);
					p = visitor(s, 'f4', { h: 0.94, gear: ['glasses', 'scarf'], tint: '#7a5a9a', dye: new THREE.Color('#6a4a7a'), dx: 1.6, dz: -1.2 });
				});
				s.face = p;
				await s.lines(
					O,
					'She’s smaller than her voice.',
					'“You sat in the chair. I can tell. It doesn’t matter.”',
					'“He was fifteen. Emmett Sunday. He swept up and he had good hands, and he watched. One night he took a cutting from the old plant, and he took my scissors to do it.”',
				);
				const a = await s.say(O, '“It never took. It grows for him, but it doesn’t open. So he can’t make the quiet. He can only charge for it.”', [
					'“Why didn’t you stop him?”',
					'“He’s been taxing his own mistake.”',
				]);
				await s.lines(
					O,
					a
						? '“Forty years. A fifth of everything, because of one bad cutting.”  She almost laughs.'
						: '“I was embarrassed. You’d be surprised what that costs.”',
					'“Go on, then. Lift the sheet.”',
				);
				s.close();
				s.goal('Lift the sheet', { ...SPOTS.old, y: SPOTS.old.y + 1.2 });
				await s.use(SPOTS.old, 'Lift the sheet', 2.3);
				s.goal(null);
				s.st.flags.oldlady = true;
				s.st.flags.cuttings = Math.max(1, s.st.flags.cuttings || 0);
				s.g.audio.whoosh();
				s.g.sb.sparkle(V(SPOTS.old.x, SPOTS.old.y + 1.2, SPOTS.old.z), 50);
				s.save();
				s.face = p;
				await s.lines(
					O,
					'It’s taller than you. Every flower on it is open. The room goes so quiet you can hear the street stop.',
					'“We call her the Old Lady. She was old when I got her. Take one cutting. With my scissors, please, now that you’ve got them back.”',
				);
				s.st.up.blades = 1;
				s.close();
			}),
			go(undefined, async (s) => {
				s.quiet = false;
				if (!s.st.pots.some((p) => p.crop === 'old')) {
					if (!(s.st.flags.cuttings > 0) && !s.st.flags.oldcut) s.st.flags.cuttings = 1;
					if (s.st.flags.cuttings > 0) {
						s.goal(() => (s.st.pots.every((p) => p.crop) ? 'Free up a pot' : 'Plant the Old Lady’s cutting'), s.inDen(SPOTS.pots[0]));
						await s.until(() => s.st.pots.some((p) => p.crop === 'old'));
					}
				}
				s.goal(() => {
					const p = s.st.pots.find((q) => q.crop === 'old');
					return p ? (p.g < 1 ? `Look after the cutting: ${Math.floor(p.g * 100)}%` : 'Cut it') : 'Trim it';
				}, s.inDen(SPOTS.pots[0]));
				await s.until(() => {
					if (!s.st.pots.some((p) => p.crop === 'old')) s.st.flags.oldcut = true;
					return s.st.flags.oldcut;
				});
				s.goal(null);
				await s.wait(1);
				await s.lines(
					O,
					'“It took,” she says, and sits down in the chair. “Forty years, and it took.”',
					'“I’m staying at the hotel. Not that hotel. There’s one corner left, and it’s The Violets. After that he’ll have to come out and speak to you himself.”',
				);
				s.close();
			}),
		],
	},

	{
		title: 'The Last Corner',
		about: 'The Violets, and a dancing teacher.',
		after: (s) => {
			s.crew.pilar.on = true;
			s.flags.won3 = true;
			s.rep = 138;
			s.money += 200;
		},
		steps: [
			go(undefined, async (s) => {
				await corner(s, 3, 'pilar', [
					'“Stand up straight,” says Miss Pilar. “Better. I taught The Violets to waltz. They were better at this.”',
					'“I’ll keep a quarter, and I’ll be paid on Fridays. I’ve heard a great deal about Sundays.”',
				]);
			}),
			go(undefined, async (s) => {
				const fed = () => CREW.filter((c) => Object.values(s.st.crew[c.id].stock).some((l) => l.n) || s.st.flags['fed_' + c.id]).length,
					next = () => {
						const c = CREW.find((q) => !s.st.flags['fed_' + q.id]) || CREW[0],
							k = s.g.sb.gangs.crews[c.gang];
						return k;
					};
				s.goal(() => (s.wares.every((w) => !s.st.goods[w].n) ? 'Make more to sell' : `Stock all four corners: ${fed()} of 4`), {
					get x() {
						return next().x;
					},
					get z() {
						return next().z;
					},
					y: 2.3,
				});
				await s.until(() => fed() >= 4);
				s.goal(null);
				await s.wait(2);
				await s.whisper('For one evening nobody in the city pays anybody a fifth of anything.', 5);
				await s.call(
					SUN,
					'“I had a very nice route.”',
					'“You’ve met the plant. I can hear it in the line. She’s behind you, isn’t she? She used to do that to me when I swept.”',
					'“I have a glasshouse at Sallow Farms. I’d like you to see it. Bring her scissors.”',
				);
			}),
		],
	},

	{
		title: 'The Glasshouse',
		about: 'Four hundred plants, and not one of them open.',
		hour: 23,
		after: (s) => {
			s.rep = 160;
		},
		steps: [
			go(undefined, async (s) => {
				s.quiet = true;
				const g = s.g,
					X = 27,
					Z = 712,
					y = groundAt(X, Z);
				s.arm(['smg', 300], ['shotgun', 48], ['pistol', 80]);
				g.env.hour = 23;
				s.goal('Drive out to Sallow Farms', { x: X, z: Z, y: 3 });
				const G = new Geo(),
					fr = { color: '#dfe6e2', metal: 0.5, rough: 0.35 };
				for (let k = 0; k <= 6; k++)
					for (const q of [-1, 1]) {
						G.set(fr)
							.tube([q * 5, 0, -9 + k * 3], [q * 5, 3, -9 + k * 3], 0.05, 0.05, 6)
							.tube([q * 5, 3, -9 + k * 3], [0, 5, -9 + k * 3], 0.05, 0.05, 6);
						if (k < 6)
							G.tube([q * 5, 3, -9 + k * 3], [q * 5, 3, -6 + k * 3], 0.04, 0.04, 6).tube(
								[q * 5, 1.5, -9 + k * 3],
								[q * 5, 1.5, -6 + k * 3],
								0.03,
								0.03,
								6,
							);
					}
				G.tube([0, 5, -9], [0, 5, 9], 0.05, 0.05, 6);
				for (let r = 0; r < 4; r++)
					for (let k = 0; k < 14; k++) {
						const x = -3.6 + r * 2.4,
							z = -8 + k * 1.2;
						G.set({ color: '#a05a3a', rough: 0.9 }).tube([x, 0, z], [x, 0.24, z], 0.1, 0.15, 9);
						for (let q = 0; q < 6; q++) {
							const a = q * 1.05 + k;
							G.set({ color: '#2a3a2c', rough: 0.8 }).tube(
								[x, 0.24, z],
								[x + Math.cos(a) * 0.22, 0.75 + (q % 3) * 0.18, z + Math.sin(a) * 0.22],
								0.012,
								0.045,
								4,
							);
						}
					}
				for (let k = 0; k < 4; k++) G.set({ color: '#c08aff', glow: 1.4 }).box(-3.6 + k * 2.4, 2.7, 0, 0.2, 0.06, 16, { faces: 'nsewtb' });
				prop(s, G, X, y, Z);
				await s.until(() => !g.home.at && Math.hypot(g.focus.x - X, g.focus.z - Z) < 46);
				s.home.lamp = { x: X, y: 4, z: Z, color: '#c08aff', power: 90 };
				const at = V(39, 0, Z + 8);
				const w1 = s.squad(at, 6, { dye: '#d9d2c2', kinds: ['m4', 'g1', 'm2'], arms: ['pistol', 'smg', 'bat', 'shotgun', 'pistol', 'smg'], r: 4 });
				g.emit('caption', '“They’re only here for the deposit,” he calls from inside. “Do be quick.”', 3800);
				await beat(s, w1, 'His people', at);
				await s.wait(1.5);
				const HP = 1500,
					b = g.sb.combat.add('m4', 38, Z + 3, { team: 'double', weapon: 'revolver', dye: '#f2ecdc', hp: HP, acc: 0.44 });
				b.h = 1.06;
				b.mind.mad = b.mind.out = true;
				s.boss = { name: SUN, hp: () => b.hp / HP };
				let call = 7,
					said = 0;
				const L0 = [
					'“I only ever wanted it to open.”',
					'“You’re holding them wrong. She never let me hold them.”',
					'“A fifth! It’s such a small number!”',
					'“Do you know what it’s like, growing something that hates you?”',
				];
				s.goal('End it with Mr. Sunday', {
					get x() {
						return b.pos.x;
					},
					get z() {
						return b.pos.z;
					},
					y: 2.8,
				});
				const shots = barrage(s);
				let bolt = 4;
				await s.until((dt) => {
					call -= dt;
					bolt -= dt;
					if (b.hp > 0 && bolt < 0) {
						bolt = 3.2;
						shots.fire(V(b.pos.x, 1.7, b.pos.z), { n: 3, speed: 12, r: 0.2, spread: 0.24, dmg: 8 });
					}
					shots.step(dt);
					if (call < 0 && b.hp > 0) {
						call = 14;
						g.emit('caption', L0[said++ % 4], 3200);
						s.squad(V(b.pos.x, 0, b.pos.z), 2, { r: 9, dye: '#d9d2c2', arms: ['bat', 'pistol'], hp: 70, acc: 0.26 });
					}
					const v = g.sb.guns.inv;
					if (!v.ammo.smg && !v.mag.smg) v.ammo.smg = 120;
					return b.hp <= 0;
				});
				shots.end();
				s.boss = null;
				s.goal(null);
				g.sb.combat.clear('double');
				s.st.flags.glass = true;
				s.save();
				await s.wait(2);
			}),
			go(undefined, async (s) => {
				const g = s.g,
					X = 27,
					Z = 712;
				s.quiet = true;
				if (Math.hypot(g.focus.x - X, g.focus.z - Z) > 60 || g.home.at)
					await s.black(() => {
						g.leaveCar(true);
						g.goTo(38, Z + 5);
					});
				const p = s.person('m4', X, Z + 9.6, Math.PI, { dye: new THREE.Color('#f2ecdc'), sit: 1, seat: [0, 0.2, 0], still: true });
				s.goal('Talk to him', { x: X, z: Z + 9.6, y: 1.8 });
				await s.use(p.pos, 'Talk to Mr. Sunday', 3);
				s.goal(null);
				s.face = p;
				await s.lines(
					SUN,
					'He’s sitting in the doorway of the glasshouse with his hands in his lap. They’re good hands. You can see that.',
					'“Four hundred. I water them myself. Not one has ever opened. I thought if I had enough money it would stop mattering.”',
					'“You could light a match. Or you could have the lot. The route, the glass, everyone’s fifth. It’s all in one book. It’s very well kept.”',
				);
				const a = await s.say(SUN, '“I’d only ask that you decide quickly. It’s nearly Monday.”', ['Close the book', 'Take the book']);
				s.st.flags.book = !!a;
				s.save();
				if (!a) {
					await s.say('You', 'You take her scissors out, and put them in his good hands, and show him where to cut.');
					await s.say(SUN, '“Oh,” says Emmett. “At the joint. I always went above.”');
				} else {
					await s.say(SUN, '“Yes,” he says. “I thought so. It fits very well, doesn’t it? You’ll find people prefer it if you knock.”');
				}
				s.close();
			}),
		],
	},

	{
		title: 'Monday',
		about: 'The shop opens at nine.',
		hour: 8.8,
		after: () => {},
		steps: [
			go('den', async (s) => {
				s.quiet = true;
				const g = s.g;
				await s.black(() => {
					g.env.hour = 8.8;
					s.put(true);
				});
				const p = visitor(s, 'f4', { h: 0.94, gear: ['glasses', 'scarf'], tint: '#7a5a9a', dye: new THREE.Color('#6a4a7a'), dx: 1.6, dz: -1.2 });
				s.goal('Tell Odile', {
					get x() {
						return p.pos.x;
					},
					get z() {
						return p.pos.z;
					},
					y: p.pos.y + 1.8,
				});
				await s.use(p.pos, 'Talk to Odile', 2.4);
				s.goal(null);
				s.face = p;
				if (!s.st.flags.book)
					await s.lines(
						O,
						'“You taught him? You taught Emmett?”  She has to hold on to the bench.',
						'“No more fifths. Bus says people were giving him the extra anyway. He’s bought his mother a hat.”',
						'“I’m going back to the sea. Ring me when something won’t open. And turn the sign round, it’s nine o’clock.”',
					);
				else
					await s.lines(
						O,
						'She looks at the book under your arm for a long time.',
						'“That’s his handwriting. And that’s mine, from before. And there’s a blank page.”',
						'“I’m going back to the sea. I’ll not ring for a while, I think. You’ll be busy. Sundays, mostly.”',
					);
				s.close();
				if (s.st.flags.book) {
					s.pay(1500, 'the first fifth');
					s.st.rep += 10;
				} else {
					s.pay(400, 'left in the lily bucket, no name');
					for (const id in s.st.people) if (s.st.people[id].known) s.st.people[id].rel = Math.min(100, s.st.people[id].rel + 20);
				}
				s.g.setMode('talk');
				s.card = {
					title: s.st.flags.book ? 'Every Sunday' : 'Open at Nine',
					end: true,
					line: s.st.flags.book ? 'The corners are yours. So is the knock.' : 'The corners are yours. Nobody pays a fifth.',
				};
				s.g.emit('tale');
				await s.wait(6.5);
				s.card = null;
				s.close();
			}),
		],
	},
];
```

## Appendix C. Dealer Mode: the numbers

### C1. goods.js

The original file, only re-indented: products, buyers, sellers, people sleeping out, prices, growth, ranks and the save format. `at` values are roughly where people wait; section 7 has the exact places.

```js
/** Everything Dealer Mode trades in. All of it is invented for this game. */
export const PRODUCTS = {
	nightjar: { name: 'Nightjar', fair: 22, color: '#4fd0a0', about: 'A black-green leaf that only opens in the dark. People buy it for the quiet.' },
	porch: {
		name: 'Porchlights',
		fair: 17,
		color: '#ffae3a',
		about: 'Small orange caps that come up under buzzing streetlights. Best picked after dark.',
	},
	nightroll: {
		name: 'Night rolls',
		fair: 13,
		color: '#8fe3b0',
		about: 'Nightjar rolled in its own leaf, three to a bag. The same evening, for nearly twice the money.',
	},
	hush: { name: 'Hush', fair: 36, color: '#ff7fa8', about: 'Hard candy pressed with nightjar syrup. One, and the room turns down.' },
};
/** People who buy. `at` is roughly where they wait; they stand by the nearest shopfront. */
export const PEOPLE = [
	{
		id: 'wren',
		name: 'Wren',
		kind: 'f1',
		at: [-110, -62],
		likes: 'nightjar',
		free: true,
		about: 'Paints signs. Hears them too.',
		hi: '“The letters hum when I’m tired. Yours stops them.”',
	},
	{
		id: 'pell',
		name: 'Mr. Pell',
		kind: 'm6',
		at: [-64, 36],
		likes: 'nightjar',
		free: true,
		about: 'Piano tuner, retired. Mostly.',
		hi: '“Your grandmother gave me an extra leaf at Christmas. I mention it in passing.”',
	},
	{
		id: 'tamsin',
		name: 'Tamsin',
		kind: 'f3',
		at: [-160, 64],
		likes: 'porch',
		free: true,
		about: 'Drives the night tram.',
		hi: '“Quick, I’ve left forty people on the tram.”',
	},
	{
		id: 'ozzie',
		name: 'Ozzie Lune',
		kind: 'm3',
		at: [36, -64],
		likes: 'nightjar',
		about: 'Sells telescopes nobody can afford.',
		hi: '“The sky’s too loud lately. Don’t you find?”',
	},
	{
		id: 'bea',
		name: 'Bea',
		kind: 'f4',
		at: [64, 136],
		likes: 'hush',
		about: 'Judges cake competitions.',
		hi: '“I’ll know if you changed the sugar.”',
	},
	{
		id: 'grist',
		name: 'Grist',
		kind: 'm5',
		at: [-236, -164],
		likes: 'porch',
		about: 'Paints houses the wrong color on purpose.',
		hi: '“Got the orange ones? My ladder’s been talking.”',
	},
	{
		id: 'lark',
		name: 'The Larks',
		kind: 'f2',
		at: [136, -36],
		likes: 'hush',
		about: 'One of a pair. The other one never comes.',
		hi: '“We’ll take it. She says hello.”',
	},
	{
		id: 'hollis',
		name: 'Hollis',
		kind: 'm1',
		at: [164, 64],
		likes: 'nightjar',
		about: 'Night watchman at an empty building.',
		hi: '“Nothing happened again. All night, nothing happened.”',
	},
	{
		id: 'dove',
		name: 'Professor Dove',
		kind: 'm4',
		at: [36, 236],
		likes: 'porch',
		about: 'Gives one lecture, over and over.',
		hi: '“Purely for the slides, you understand.”',
	},
	{
		id: 'mina',
		name: 'Mina',
		kind: 'f5',
		at: [-36, -236],
		likes: 'hush',
		about: 'Swims before the sun is up.',
		hi: '“Two for me. One for the water.”',
	},
	{
		id: 'arlo',
		name: 'Arlo',
		kind: 'm2',
		at: [236, -64],
		likes: 'nightjar',
		about: 'Learning to be a ventriloquist. Not well.',
		hi: '“He wants it,” says Arlo, pointing at his own hand.',
	},
	{
		id: 'quist',
		name: 'Mrs. Quist',
		kind: 'f4',
		at: [-264, 64],
		likes: 'hush',
		about: 'Owns eleven clocks and trusts none.',
		hi: '“You’re late. Or I’m early. Give it here either way.”',
	},
];
/** People who sell for you, one to a corner. cut is what they keep; pace is seconds for each sale. */
export const CREW = [
	{ id: 'bus', name: 'Bus', kind: 'm2', gang: 0, cut: 0.2, pace: 26, about: 'Used to drive the 14. Knows every stop and everybody on it.' },
	{ id: 'cricket', name: 'Cricket', kind: 'f3', gang: 1, cut: 0.25, pace: 20, about: 'Sells umbrellas when it’s dry. People buy them.' },
	{ id: 'coat', name: 'Two-Coat', kind: 'g3', gang: 2, cut: 0.3, pace: 17, about: 'Always cold. Has never once been searched properly.' },
	{
		id: 'pilar',
		name: 'Miss Pilar',
		kind: 'f2',
		gang: 3,
		cut: 0.25,
		pace: 15,
		about: 'Taught half this city to dance. The other half owes her money.',
	},
];
/** People with nowhere to be. They have very little on them, and will take anything. `at` is roughly where they sleep. */
export const DRIFTERS = [
	{
		id: 'ferris',
		name: 'Ferris',
		kind: 'm6',
		at: [-122, -46],
		sit: true,
		about: 'Used to tune the clocks in the station.',
		hi: '“I’ve got a bit. Don’t look at it like that. It’s a bit.”',
	},
	{
		id: 'nell',
		name: 'Old Nell',
		kind: 'f4',
		at: [-52, -112],
		about: 'Talks to the pigeons. Wins.',
		hi: '“Whatever’s going, love. I’m not proud and I’m not fussy.”',
	},
	{
		id: 'captain',
		name: 'The Captain',
		kind: 'm4',
		at: [118, -44],
		sit: true,
		about: 'Says the ship leaves tonight. It has been tonight for a while.',
		hi: '“Permission to come aboard with what I have in my pocket.”',
	},
	{
		id: 'jonah',
		name: 'Jonah',
		kind: 'm5',
		at: [52, 88],
		about: 'Slept in every park in the city. Has a ranking.',
		hi: '“It’s cold and I counted it twice.”',
	},
	{
		id: 'birdie',
		name: 'Birdie',
		kind: 'f1',
		at: [-88, 112],
		sit: true,
		about: 'Knits. Mostly scarves. Mostly one scarf.',
		hi: '“I can do you a sock and some of this.”',
	},
	{
		id: 'moth',
		name: 'Moth Eddie',
		kind: 'm3',
		at: [212, 52],
		about: 'Never far from a lamp.',
		hi: '“You smell like Odile’s. She used to slip me the crooked ones.”',
	},
	{
		id: 'gus',
		name: 'Gus',
		kind: 'm6',
		at: [-212, 40],
		sit: true,
		about: 'Two winters under the same bridge. There is no bridge.',
		hi: '“That’s everything. I turned them out. See?”',
	},
	{ id: 'sal', name: 'Sal', kind: 'm1', at: [44, -188], about: 'Was somebody’s accountant.', hi: '“I’ve run the numbers. The number is small.”' },
	{
		id: 'peg',
		name: 'Peg',
		kind: 'f4',
		at: [148, 152],
		sit: true,
		about: 'Has a cart. Nobody touches the cart.',
		hi: '“Not the cart. Ask me anything but the cart.”',
	},
	{
		id: 'dov',
		name: 'Dov',
		kind: 'm5',
		at: [-160, -210],
		about: 'Whistles one tune. It’s nearly right.',
		hi: '“Any of it. The bent ones. The ones from the floor.”',
	},
];
/** What one of them pays for one of something: a bit over a third, and never more than they have. */
export const pittance = (id, q, cash) => Math.min(Math.floor(cash), Math.max(2, Math.round(PRODUCTS[id].fair * 0.4 * (0.7 + 0.6 * clamp(q)))));
/** What Nadia brings in the hearse. */
export const SUPPLY = {
	seeds: { name: 'Nightjar seeds', n: 3, price: 15, about: 'Three to a paper, already in soil.' },
	sugar: { name: 'Sugar and color', n: 1, price: 18, about: 'Enough for one pan of Hush.' },
	feed: { name: 'Plant food', n: 4, price: 24, about: 'One scoop for each plant, once. It grows faster and sells better.' },
	pot: { name: 'Another pot', price: 70, max: 6, about: 'There is room for six on the bench.' },
	lamp: { name: 'Better lamps', price: 180, max: 1, about: 'Purple ones. Everything grows half as fast again.' },
	drip: { name: 'Drip line', price: 260, max: 1, about: 'The pots water themselves.' },
	blades: { name: 'Odile’s good scissors', price: 140, max: 1, about: 'More leaf left on the leaf. Every batch gives two more.' },
};
const clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x));
/** What one person thinks a thing is worth: better goods and better friends pay more. */
export const worth = (id, q, rel = 0, liked = false) =>
	PRODUCTS[id].fair * (0.62 + 0.72 * clamp(q)) * (1 + clamp(rel, 0, 100) / 260) * (liked ? 1.12 : 1);
/** How a price goes down. mood, 0 to 1, is how much patience they have today. */
export const verdict = (price, fair, mood = 0.5) => {
	const r = price / fair;
	return r <= 0.8
		? { ok: true, say: 'A gift', rel: 5 }
		: r <= 1.04
			? { ok: true, say: 'Fair', rel: 3 }
			: r <= 1.06 + mood * 0.22
				? { ok: true, say: 'Steep', rel: -1 }
				: { ok: false, say: r > 1.6 ? 'An insult' : 'Too much', rel: r > 1.6 ? -8 : -3 };
};
/** What the price tag says before you ask. The middle band is a guess. */
export const smell = (price, fair) => {
	const r = price / fair;
	return r <= 0.8 ? 'A gift' : r <= 1.04 ? 'Fair' : r <= 1.28 ? 'Steep. They might walk' : r <= 1.6 ? 'Too much' : 'An insult';
};
/** Puts new goods in with the old: the lot takes on the average quality. */
export const mixIn = (lot, n, q) => {
	const a = lot?.n || 0;
	return n <= 0 ? lot || { n: 0, q: 0 } : { n: a + n, q: +(((lot?.q || 0) * a + q * n) / (a + n)).toFixed(3) };
};
/** One pot, dt seconds later. Dry pots nearly stop; care remembers how well it was looked after. */
export const grow = (pot, dt, { lamp = 0, drip = 0 } = {}, T = 150) => {
	if (!pot?.crop) return pot;
	if (drip) pot.w = Math.max(pot.w, 0.7);
	const wet = clamp(pot.w / 0.3),
		d = Math.min(1 - pot.g, (dt / T) * (0.12 + 0.88 * wet) * (lamp ? 1.5 : 1) * (pot.fed ? 1.3 : 1) * (1 - 0.45 * (pot.bug || 0)) * (pot.fast || 1));
	if (d > 0) {
		pot.care = (pot.care * pot.g + wet * (1 - 0.7 * (pot.bug || 0)) * d) / (pot.g + d || 1);
		pot.g += d;
	}
	pot.w = Math.max(0, pot.w - dt / 95);
	return pot;
};
/** Leaf cut from a finished pot. */
export const crop = (pot, up = {}) => ({
	n: (pot.crop === 'old' ? 7 : 4) + Math.round(pot.care * 2) + (up.blades ? 2 : 0) + (pot.pinch ? 2 : 0),
	q: clamp((pot.crop === 'old' ? 0.75 + pot.care * 0.25 : 0.3 + pot.care * 0.5) + (pot.fed ? 0.08 : 0)),
});
export const PINCH = [0.35, 0.85];
export const RANKS = [
	[0, 'Nobody'],
	[12, 'Somebody’s grandchild'],
	[30, 'The flower person'],
	[55, 'A name'],
	[90, 'The name'],
	[140, 'Weather'],
];
export const rank = (rep) => RANKS.filter(([n]) => rep >= n).at(-1)[1];
/** Checks a save from disk. */
export const cleanDeal = (s) => {
	const num = (v, d = 0, a = 0, b = 1e7) => (Number.isFinite(v) ? Math.min(b, Math.max(a, v)) : d),
		lot = (l) => ({ n: Math.floor(num(l?.n, 0, 0, 9999)), q: num(l?.q, 0, 0, 1) }),
		o = {
			v: 1,
			ch: num(s?.ch) | 0,
			s: num(s?.s) | 0,
			done: s?.done && typeof s.done === 'object' ? s.done : {},
			money: num(s?.money, 40) | 0,
			flags: s?.flags && typeof s.flags === 'object' ? s.flags : {},
			inv: s?.inv,
		};
	o.pots = (Array.isArray(s?.pots) ? s.pots : [{}, {}])
		.slice(0, 6)
		.map((p) =>
			['nightjar', 'old'].includes(p?.crop)
				? {
						crop: p.crop,
						g: num(p.g, 0, 0, 1),
						w: num(p.w, 0, 0, 1),
						care: num(p.care, 0, 0, 1),
						fed: p.fed ? 1 : 0,
						pinch: p.pinch ? 1 : 0,
						bug: num(p.bug, 0, 0, 1),
						...(p.fast ? { fast: num(p.fast, 1, 1, 20) } : {}),
					}
				: { crop: null, g: 0, w: 0, care: 0 },
		);
	while (o.pots.length < 2) o.pots.push({ crop: null, g: 0, w: 0, care: 0 });
	o.raw = lot(s?.raw);
	o.feed = num(s?.feed) | 0;
	for (const l of Array.isArray(s?.line) ? s.line.slice(0, 8) : []) {
		const q = lot(l);
		if (q.n) o.raw = mixIn(o.raw, q.n, q.q);
	}
	/* saves from 2.1, when leaf hung up to dry */ o.drift = Object.fromEntries(
		DRIFTERS.map((p, i) => {
			const q = s?.drift?.[p.id];
			return [
				p.id,
				{
					cash: num(q?.cash, 5 + ((i * 7) % 13), 0, 60) | 0,
					t: num(q?.t, 0, 0, 1e4),
					rel: num(q?.rel, 0, 0, 100),
					given: num(q?.given, 0, 0, 1e4) | 0,
				},
			];
		}),
	);
	o.goods = Object.fromEntries(Object.keys(PRODUCTS).map((k) => [k, lot(s?.goods?.[k])]));
	o.seeds = num(s?.seeds) | 0;
	o.sugar = num(s?.sugar) | 0;
	o.up = Object.fromEntries(['lamp', 'drip', 'blades', 'press'].map((k) => [k, s?.up?.[k] ? 1 : 0]));
	o.rep = num(s?.rep);
	o.heat = num(s?.heat, 0, 0, 3);
	o.hour = num(s?.hour, 19, 0, 24);
	o.count = Object.fromEntries(
		['sold', 'earned', 'cut', 'porch', 'hush', 'made', 'taken', 'picked', 'rolled', 'street', 'smoked'].map((k) => [k, num(s?.count?.[k])]),
	);
	o.people = Object.fromEntries(
		PEOPLE.map((p) => {
			const q = s?.people?.[p.id];
			return [
				p.id,
				{
					known: !!(q?.known ?? false),
					rel: num(q?.rel, 0, 0, 100),
					want: PRODUCTS[q?.want?.id]
						? {
								id: q.want.id,
								n: Math.max(1, num(q.want.n, 1, 1, 9) | 0),
								mood: num(q.want.mood, 0.5, 0, 1),
								no: num(q.want.no) | 0,
								t: num(q.want.t),
								hold: !!q.want.hold,
							}
						: null,
					wait: num(q?.wait, 0, 0, 1e4),
				},
			];
		}),
	);
	o.crew = Object.fromEntries(
		CREW.map((c) => {
			const q = s?.crew?.[c.id];
			return [
				c.id,
				{ on: !!q?.on, stock: Object.fromEntries(Object.keys(PRODUCTS).map((k) => [k, lot(q?.stock?.[k])])), till: num(q?.till) | 0, t: num(q?.t) },
			];
		}),
	);
	return o;
};
```

## Appendix D. Every item, gun, vehicle, effect and setting

Written out by the original game itself.

### D1. Guns

Damage is on the 100 HP scale. Kick is climb, sideways, push back. "Through" is how much of a bullet’s force is left behind a body or thin wall.

| Id | Name | Damage | Rounds a minute | Magazine | Reload s | Spread | Kick | Zoom | Special | Fire modes | Parts | Through |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| pistol | Pistol | 34 | 400 | 12 | 1.55 | 0.006 | 0.017 / 0.35 / 0.9 | 1.2 |  | single | optic, muzzle, side, mag, trigger, auto |  |
| smg | SMG | 19 | 850 | 30 | 1.9 | 0.014 | 0.0078 / 0.75 / 0.5 | 1.25 | auto | auto, burst, semi | optic, muzzle, under, side, mag |  |
| shotgun | Shotgun | 14 × 9 | 74 | 6 | 0.52 each | 0.042 | 0.05 / 0.25 / 2.3 | 1.15 |  | single | optic, side |  |
| rifle | Assault rifle | 30 | 660 | 30 | 2.05 | 0.007 | 0.0115 / 0.6 / 0.75 | 1.45 | auto | auto, burst, semi | muzzle, under, side, mag | 0.55 |
| sniper | Sniper rifle | 140 | 46 | 5 | 2.4 | 0.0004 | 0.06 / 0.2 / 2.8 | 6 | scope | single | muzzle, side, mag | 0.85 |
| launcher | Rocket launcher | 0 | 50 | 1 | 2.6 | 0.002 | 0.045 / 0.3 / 2.2 | 1.4 | rocket | single |  |  |
| revolver | Revolver | 72 | 150 | 6 | 2.3 | 0.004 | 0.048 / 0.25 / 2.1 | 1.3 | . Six heavy rounds | single | optic | 0.4 |
| stun | Stun gun | 6 | 40 | 1 | 1.3 | 0.004 | 0.004 / 0.2 / 0.2 | 1.15 | stun. Drops people without killing them | single |  |  |
| sawnoff | Sawn-off | 15 × 13 | 190 | 2 | 0.62 each | 0.085 | 0.075 / 0.3 / 3.1 | 1.1 | . Two barrels, one doorway | single |  |  |
| battle | Battle rifle | 38 | 590 | 30 | 2.2 | 0.009 | 0.0155 / 0.85 / 1.05 | 1.35 | auto. Hits hard, climbs harder | auto, semi | optic, muzzle, under, side, mag | 0.62 |
| lmg | Machine gun | 32 | 760 | 100 | 3.6 | 0.012 | 0.0088 / 0.9 / 0.8 | 1.3 | auto slows you to 0.8. A hundred rounds before you stop | auto, burst | optic, muzzle, side | 0.55 |
| minigun | Minigun | 24 | 2100 | 400 | 4.6 | 0.022 | 0.0022 / 0.8 / 0.28 | 1.12 | auto, spin slows you to 0.62. Hold the trigger while it spins up | auto |  |  |
| gl | Grenade launcher | 0 | 95 | 6 | 0.7 each | 0.004 | 0.04 / 0.3 / 2.2 | 1.2 | lob. Six arcing rounds that burst on impact | single |  |  |
| magnum | Hand cannon | 78 | 190 | 7 | 1.8 | 0.005 | 0.055 / 0.3 / 2.5 | 1.3 | . Seven rounds, each one a statement | single | optic | 0.5 |
| mpistol | Machine pistol | 15 | 1150 | 32 | 1.6 | 0.022 | 0.0088 / 1 / 0.5 | 1.15 | auto. Empties itself before you notice | auto, burst | muzzle, mag |  |
| bullpup | Bullpup rifle | 28 | 780 | 36 | 2.2 | 0.0075 | 0.0098 / 0.5 / 0.65 | 1.5 | auto. Short, steady and quick on target | auto, burst, semi | muzzle, side, mag | 0.5 |
| marksman | Marksman rifle | 74 | 210 | 10 | 2.3 | 0.0012 | 0.03 / 0.3 / 1.6 | 4 | scope. Ten careful shots, no bolt to work | single | muzzle, side, mag | 0.75 |
| drum | Drum shotgun | 12 × 8 | 280 | 20 | 2.9 | 0.05 | 0.026 / 0.7 / 1.6 | 1.15 | auto slows you to 0.9. Holds the trigger down for you | auto, semi | optic, side |  |
| crossbow | Crossbow | 135 | 60 | 1 | 1.7 | 0.0015 | 0.012 / 0.1 / 0.8 | 2.6 | quiet. Nobody hears it but them | single |  | 0.6 |
| railgun | Rail gun | 260 | 42 | 4 | 2.8 | 0.0004 | 0.05 / 0.2 / 2.8 | 3 | beam slows you to 0.85. Goes through people, cars and the people behind the cars | single |  | 0.98 |
| flamer | Flamethrower | 5 | 1100 | 200 | 3.2 | 0.05 | 0.0006 / 0.3 / 0.06 | 1.1 | auto, flame slows you to 0.85. Short range, long consequences | auto |  |  |
| chowmein | Chow Chow Mein | 17 | 620 | 60 | 1.9 | 0.012 | 0 / 0 / 0 | 1.2 | auto, quiet. Lo mein with intent. Hold right mouse to wind up a big one, then click to throw it | auto |  |  |

What each part changes (before → after):

| Slot | Part | Fits | Example of the effect |
|---|---|---|---|
| Sight | Closed red dot | pistol only | Pistol: spread 0.006 → 0.0051; zoom 1.2 → 1.32 |
| Sight | Holo sight | pistol, smg, shotgun, battle, lmg, revolver, magnum, drum | Pistol: spread 0.006 → 0.0055; zoom 1.2 → 1.296 |
| Sight | 3× scope | pistol, smg, shotgun, battle, lmg, revolver, magnum, drum | Pistol: spread 0.006 → 0.0042; zoom 1.2 → 3 |
| Muzzle | Suppressor | pistol, smg, rifle, battle, lmg, sniper, mpistol, bullpup, marksman | Pistol: dmg 34 → 31.96; kick 0.017/0.35/0.9 → 0.0153/0.35/0.9; quiet |
| Muzzle | Brake | pistol, smg, rifle, battle, lmg, sniper, mpistol, bullpup, marksman | Pistol: kick 0.017/0.35/0.9 → 0.0126/0.28/0.9 |
| Muzzle | Compensator | pistol only | Pistol: kick 0.017/0.35/0.9 → 0.0116/0.2975/0.9 |
| Under the barrel | Foregrip | smg, rifle, battle | SMG: kick 0.0078/0.75/0.5 → 0.0066/0.525/0.5 |
| Side rail | Laser | pistol, smg, shotgun, rifle, battle, lmg, sniper, bullpup, marksman, drum | Pistol: looks and light only |
| Side rail | Torch | pistol, smg, shotgun, rifle, battle, lmg, sniper, bullpup, marksman, drum | Pistol: looks and light only |
| Side rail | Weapon light | pistol only | Pistol: looks and light only |
| Magazine | Extended | pistol, smg, rifle, battle, sniper, mpistol, bullpup, marksman | Pistol: mag 12 → 18; reload 1.55 → 1.736 |
| Magazine | 50-round drum | pistol only | Pistol: mag 12 → 50; reload 1.55 → 2.0925 |
| Trigger | Gold, short pull | pistol only | Pistol: rpm 400 → 500; spread 0.006 → 0.0055 |
| Switch | Full auto | pistol only | Pistol: rpm 400 → 1100; kick 0.017/0.35/0.9 → 0.0136/0.35/0.675; auto |


### D2. Everything else you can carry

| Id | Name | Kind | Details | Text |
|---|---|---|---|---|
| bat | Baseball bat | melee | blunt 26, pace 0.62 | Knocks people off their feet |
| knife | Knife | melee | blade 38, pace 0.4 | Fast and quiet |
| machete | Machete | melee | blade 62, pace 0.55 | Takes more than a slice |
| grenade | Grenade | throw |  |  |
| molotov | Molotov | throw | fire | Sets the ground alight for a while |
| cigarette | Cigarette | smoke | puffs 6 |  |
| joint | Joint | smoke | puffs 5 |  |
| blunt | Blunt | smoke | puffs 6 |  |
| cigar | Cigar | smoke | puffs 9, gain 1.6, acts as cigarette | A long, slow smoke |
| vape | Vape | smoke | puffs 1, gain 0.8, cloud 2.4, forever, acts as cigarette | Huge sweet clouds |
| yart | Yart, box battery | smoke | puffs 1, forever, yart, acts as joint | A slim block with a fire button, a screen and a key each way for the heat. Screw a weed cart into the top |
| yartpen | Yart, pen battery | smoke | puffs 1, forever, yart, acts as joint | A slim tube with one button. Screw a weed cart into the top and click for a pull |
| cart | Weed cart | cart |  | A glass cart of oil. It has the effects of the strain it was made from |
| pipe | Glass pipe | smoke | puffs 1, gain 0.4, forever, acts as joint | One small bowl at a time |
| papers | Rolling kit | roll |  | Papers, tray and enough for a joint each time |
| bong | Bong | bong | dose 0.42, acts as joint | Never runs out |
| brownie | Brownie | eat | slow 1.8, acts as blunt | Slow to arrive, long to leave |
| tea | Shroom tea | eat | slow 0.6, acts as shrooms | Shrooms, but faster and gentler |
| pill | Pill | eat |  |  |
| lsd | LSD tab | eat |  |  |
| shrooms | Shrooms | eat |  |  |
| dmt | DMT | smoke | puffs 2, gain 1, glass | Ten minutes that feel like a year somewhere else |
| meth | Crystal | smoke | puffs 4, glass | Fast, bright and jagged. The crash is not kind. |
| coke | Cocaine | eat | snort | Loud confidence that keeps its hand out for more |
| ketamine | Ketamine | eat | snort | The room walks away from you |
| down | Down | eat | snort | Heavy, warm and very easy to not wake up from |
| fent | Fentanyl | eat |  | A pressed blue pill. One can stop your breathing. |
| bars | Bars | eat |  | Smooths everything flat, memory included |
| lean | Lean | eat |  | Slow purple syrup |
| nitrous | Nitrous balloon | eat | snort | Thirty seconds of wah-wah-wah |
| mescaline | Cactus | eat |  | Bitter, long and full of light |
| study | Study pills | eat |  | Locked in. Everything you earn is doubled until they wear off. |
| twocb | 2C-B | eat |  | Neon edges, giggles and very deep carpets |
| opium | Opium | smoke | puffs 3, gain 1, glass | Old, sweet and in no hurry at all |
| crack | Crack | smoke | puffs 2, gain 1, glass | Ninety seconds of being the most important person alive |
| pcp | PCP | eat |  | You stop feeling hits. You also stop making good decisions. |
| salvia | Salvia | smoke | puffs 1, gain 1, glass | You may briefly become a piece of furniture |
| gummies | Weed gummies | eat | slow 1.5, acts as joint | Fruit flavored, and stronger than the bag says |
| beer | Beer | eat | amount 0.42, acts as booze | Cold. One is fine. Six is a story. |
| wine | Red wine | eat | amount 0.7, acts as booze | With a screw cap, and proud of it |
| whiskey | Whiskey | eat | amount 1, acts as booze | Warm all the way down |
| energy | Energy drink | eat |  | You run a little faster and blink a little less |
| soda | Soda | eat | heal 15 | Fizzy. Gives back a little health. |
| nightjar | Nightjar | eat | amount 0.55, snort, acts as joint, strain nightjar | A bag of black-green leaf. Open it and breathe in, or roll it up |
| nightroll | Night roll | smoke | puffs 7, gain 1.15, acts as joint, strain nightjar | Nightjar, rolled in its own leaf. Worth more than the bag it came from |
| porch | Porchlight | eat | amount 0.9, acts as shrooms, strain porch | A small orange cap that is still switched on |
| hush | Hush | eat | amount 0.9, acts as joint, strain hush | A boiled sweet. One, and the room turns down |
| chips | Chips | eat | heal 20 | Mostly air. Gives back some health. |
| sandwich | Sandwich | eat | heal 45 | From the back of the fridge. Gives back plenty of health. |
| lomein | Lo mein | meal | heal 70 | Noodles in a folded box, with chopsticks. Five bites. |
| orange | Orange chicken | meal | heal 80 | Sticky, crisp and very orange. Five bites. |
| friedrice | Fried rice | meal | heal 60 | Egg, peas and three good shrimp. Five bites. |
| naloxone | Naloxone | eat | cure | A nose spray that reverses an opioid overdose |


### D3. Substances in the game

Pure game effects. `on`, `hold`, `off` are seconds of rising, lasting and fading. `sway` moves the camera, `slow` below 0 speeds you up, `lids` closes your eyes, `tough` scales damage taken, `pay` scales money earned, `opioid` adds up: past the limit you stop breathing until naloxone. `fx` are strengths in the hallucination engine (D9).

| Id | Name | Text | on / hold / off | Body | fx |
|---|---|---|---|---|---|
| cigarette | Nicotine rush | A short head rush: edges soften, pulse picks up, gone in under a minute | 5 / 20 / 22 | sway 0.28, heart 1.15 | halo 0.3 xray, aberration 0.4, radial 0.07 ×0.7, saturation 0.2 ×0.6 |
| joint | Stoned | Warm haze, heavy eyelids, time drags a little, sound opens up | 14 / 110 / 55 | sway 0.4, slow 0.14, lids 0.35, heart 1.1 | halo 0.65 molten, trails 0.2 mycelium, slowmo 0.22, breathetex 0.3 ×0.5, ooze 0.07 ×0.4, vibrance 0.4 ×0.3, depthpulse 0.14 ×0.5 |
| blunt | Very stoned | The same high, slower and thicker, with doubled vision | 9 / 150 / 75 | sway 0.75, slow 0.26, lids 0.6, heart 1.2 | halo 0.9 molten, trails 0.32 mycelium, slowmo 0.4, ghost 0.3 ×0.4, breathetex 0.5 ×0.5, breathe 0.12 ×0.4, ooze 0.13 ×0.4, vibrance 0.5 ×0.3, depthpulse 0.28 ×0.4 |
| pill | Rolling | Glowing warmth, racing heart, lights bloom and jitter, colors sing | 20 / 130 / 65 | sway 0.15, slow -0.04, wiggle 1, heart 1.65 | halo 1.2 blotter, vibrance 1, aberration 0.45, pulse 0.45 blotter ×1.3, trails 0.3 blotter, motionwarp 0.4, rainbow 0.18 pastel |
| lsd | LSD | Slow onset, then breathing walls, crisp geometry, trails and shifting color | 36 / 230 / 110 | sway 0.15, slow 0.05, heart 1.25 | breathe 0.45, wallpulse 0.4, breathetex 1, mandala 0.6 spectrum, fractal 0.5 blotter, sacred 0.4 neon, trails 0.45, vibrance 0.85, huecycle 0.28 ×0.4, aberration 0.4, kaleido 0.12 ×0.4 |
| shrooms | Shrooms | Queasy come-up, then the city turns organic: soft, breathing and alive | 30 / 200 / 100 | sway 0.55, slow 0.08, heart 1.1 | morph 0.65 ×0.7, breathe 0.6 ×0.7, ripple 0.3 ×0.5, veins 0.9 mycelium ×0.6, cells 0.4 reef, flow 0.6 ×0.6, biolum 0.7 reef, ooze 0.16 ×0.5, saturation 0.4 ×0.5, lean 0.14 ×0.4 |
| coke | Wired | Everything sharp, fast and far too interesting, then flat | 4 / 45 / 25 | sway 0.05, slow -0.12, heart 1.75, up true | vibrance 0.55, aberration 0.35, radial 0.16 ×1.6, outline 0.18 xray, halo 0.4 xray |
| meth | Tweaking | Too bright, too quick, shapes at the edges of things | 6 / 120 / 60 | sway 0.1, slow -0.18, wiggle 0.7, heart 1.9, up true | outline 0.42 neon, vibrance 0.8, stutter 0.22, aberration 0.7, motionwarp 0.5, saturation 0.4 ×1.6, solarize 0.12 ×1.4 |
| ketamine | In the hole | Distance stretches, the floor tilts, and your body is somewhere below | 9 / 80 / 40 | sway 1.1, slow 0.42, lids 0.3, heart 0.95 | depthpulse 0.9 ×0.4, corridor 0.4 ×0.35, lean 0.7 ×0.4, twist 0.45 ×0.4, slowmo 0.6, ghost 0.6 ×0.4, gradientmap 0.3 aurora, horizon 0.6 ×0.4, pixel 0.12 ×0.3 |
| down | Nodding | Warm and heavy. Your eyes keep closing without asking. | 10 / 110 / 60 | sway 0.7, slow 0.38, lids 1.15, heart 0.7, opioid 1 | halo 1.1 molten, gradientmap 0.35 molten, slowmo 0.6, ooze 0.14 ×0.3, saturation 0.3 ×0.2, breathetex 0.3 ×0.3 |
| fent | Sinking | The strongest thing here. More than one, or one on top of another downer, stops your breathing. | 5 / 90 / 50 | sway 0.9, slow 0.48, lids 1.5, heart 0.55, opioid 1.7 | gradientmap 0.5 xray, halo 1 xray, slowmo 0.75, ghost 0.5 ×0.3, depthpulse 0.4 ×0.3, ooze 0.2 ×0.3 |
| bars | Barred out | Flat, soft and forgetful | 14 / 140 / 60 | sway 0.8, slow 0.25, lids 0.7, heart 0.85, opioid 0.5 | gradientmap 0.28 pastel, ghost 0.35 ×0.3, slowmo 0.4, posterize 0.15 ×0.2 |
| lean | Leaning | The whole street tips over, slowly and in purple | 16 / 150 / 70 | sway 0.95, slow 0.34, lids 0.75, heart 0.8, opioid 0.6 | lean 0.9 ×0.35, gradientmap 0.45 pastel, ooze 0.35 ×0.4, trails 0.35 pastel, slowmo 0.5, halo 0.8 pastel |
| nitrous | Wah-wah | Sound and sight pulse together, then it is over | 1.5 / 14 / 9 | sway 0.6, slow 0.35, heart 1.2 | echoes 0.8, feedback 0.5 aurora, radial 0.5 ×2, pulse 0.9 neon ×1.6, depthpulse 0.8 ×2.2, swirl 0.35 |
| dmt | Breakthrough | The world folds up and something behind it looks back | 5 / 48 / 16 | sway 0.1, slow 0.15, heart 1.5 | fold 0.9 ×0.7, fractal 1.2 temple, impossible 0.8 neon, recursion 0.9 spectrum, mandala 1 temple, kaleido 0.5 ×0.8, droste 0.2, vibrance 1, feedback 0.4 temple |
| study | Locked in | Edges sharpen, the noise drops away, and every dollar you earn counts twice | 7 / 200 / 30 | slow -0.04, heart 1.35, pay 2, up true | outline 0.2 xray ×0.5, vibrance 0.35, halo 0.25 xray |
| twocb | 2C-B | Neon outlines, soft carpets and a body made of static | 18 / 170 / 70 | sway 0.2, wiggle 0.3, heart 1.35 | outline 0.5 neon ×1.2, cells 0.5 blotter, breathetex 0.9, tessellate 0.45 neon, huecycle 0.35 ×0.8, vibrance 1, trails 0.4 neon, ripple 0.2 |
| opium | Pipe dream | Gold smoke, silk and somebody else’s memories | 9 / 150 / 70 | sway 0.6, slow 0.34, lids 0.9, heart 0.75, opioid 0.8 | gradientmap 0.4 temple, halo 1.2 temple, flow 0.6 ×0.3, ooze 0.25 ×0.3, mandala 0.28 temple ×0.3, slowmo 0.5 |
| crack | Ringing | A bell goes off behind your eyes and you want it to again | 2 / 24 / 16 | sway 0.1, slow -0.24, wiggle 0.9, heart 2.1, up true | radial 0.4 ×2.4, vibrance 1, aberration 0.9, halo 1.3 xray, pulse 0.5 xray ×2.4, motionwarp 0.6, stutter 0.2 |
| pcp | Untouchable | Numb, enormous and very far from your own hands. Hits hurt you half as much. | 8 / 110 / 50 | sway 0.7, slow 0.12, lids 0.1, heart 1.7, tough 0.5 | stutter 0.4, solarize 0.3 ×0.6, ghost 0.7 ×0.7, corridor 0.3 ×0.6, posterize 0.3, twist 0.25 ×0.5, gradientmap 0.3 molten, depthpulse 0.5 ×0.8 |
| salvia | Furniture | The world peels like a page and you are on the other side of it | 3 / 34 / 14 | sway 1.2, slow 0.3, heart 1.3 | fold 0.7 ×1.1, twist 0.8 ×0.8, echoes 0.8, impossible 0.7 reef, swirl 0.5, lean 1 ×0.8, gradientmap 0.35 reef, tessellate 0.8 reef |
| booze | Drunk | Two of everything, and all of it is hilarious | 10 / 90 / 60 | sway 1.25, slow 0.12, lids 0.25, heart 1.1, opioid 0.35 | ghost 0.65 ×0.4, lean 0.45 ×0.5, halo 0.5 molten, ooze 0.12 ×0.4, swirl 0.1 ×0.4, saturation 0.3 ×0.4 |
| energy | Buzzing | Fast legs, dry eyes | 5 / 60 / 25 | slow -0.05, wiggle 0.15, heart 1.45, up true, run 1.22 | vibrance 0.4, motionwarp 0.2, aberration 0.15 |
| mescaline | Cactus light | Slow gold geometry and colors that hum | 40 / 260 / 120 | sway 0.3, slow 0.05, heart 1.2 | tessellate 0.7 molten, sacred 0.6 temple, biolum 0.9 molten, breathe 0.4 ×0.6, vibrance 1, halo 0.8 blotter, spirals 0.35 molten |


### D4. Strains

For joints, blunts, the bong and carts. The names of real plants are only names here: every effect is invented. `wild` ones belong to Dealer Mode.

| Id | Name | Text | Body | fx |
|---|---|---|---|---|
| static | Purple Static | Heavy and violet, with a hum in it. Hits hurt you a third less | sway 0.75, slow 0.2, lids 0.7, tough 0.66 | gradientmap 0.5 violet, vhs 0.4 ×0.6, ooze 0.26 ×0.4, trails 0.7 violet, ghost 0.4 ×0.4, pulse 0.5 violet ×0.6 |
| lemon | Lemon Fog | Bright, giggly and quick. You run faster and jump higher | sway 0.1, slow -0.08, wiggle 0.25, heart 1.35, run 1.3, leap 1.7 | vibrance 1.1, gradientmap 0.3 lemon, rainbow 0.5 lemon ×1.4, halo 1.1 lemon, morphobj 0.35 ×1.4, radial 0.14 ×1.3 |
| couch | Old Couch | You will not be going anywhere, but you’ll feel better. Slow, sleepy, and it heals you | sway 0.5, slow 0.36, lids 1.05, heart 0.8, run 0.78, heal 2 | slowmo 0.65, breathetex 1 ×0.4, breathe 0.45 ×0.35, melt 0.22 ×0.4, depthpulse 0.5 ×0.4, veins 0.35 mycelium ×0.4 |
| ogkush | OG Kush | Pine, fuel and very still hands. Guns kick and wander half as much | sway 0.05, slow 0.12, lids 0.45, heart 0.9, steady 0.45 | sacred 0.55 temple ×0.4, breathetex 0.75 ×0.5, halo 0.85 molten, corridor 0.2 ×0.3, trails 0.4 temple |
| bluedream | Blue Dream | Berries, then your feet stop mattering. You fall slowly and drift when you jump | sway 0.3, slow 0.08, lids 0.2, float 0.38, leap 1.2 | floating 0.95 ×0.5, gradientmap 0.4 abyss, flow 0.7 ×0.5, halo 0.9 reef, wallpulse 0.3 ×0.5 |
| sour | Sour Diesel | Sharp as a gas station. Your hands are quick, and you reload in half the time | sway 0.05, slow -0.06, wiggle 0.2, heart 1.3, reload 2 | rgbsplit 0.5, spirals 0.5 lemon ×1.4, outline 0.38 neon ×1.2, vibrance 0.8, stutter 0.1 |
| northern | Northern Lights | Green curtains over everything, and a long warm quiet. It heals you, and people hear you less | sway 0.35, slow 0.22, lids 0.8, heart 0.85, heal 1.4, quiet 0.6 | rainbow 0.75 aurora ×0.5, layers 0.5 aurora ×0.4, biolum 0.7 aurora, horizon 0.35 ×0.3, slowmo 0.35 |
| widow | White Widow | Frost on the leaf and frost on the clock. The whole world runs slower, and you get to aim | sway 0.1, slow 0, lids 0.1, heart 1.15, time 0.62 | veins 0.85 xray ×0.4, afterimage 0.65, weave 0.5 xray ×0.4, gradientmap 0.32 xray, breathe 0.25 ×0.3 |
| granddaddy | Granddaddy Purple | Grapes, and a body like a parked bus. Hits hurt half as much, but you’re slow on your feet | sway 0.55, slow 0.24, lids 0.9, heart 0.8, tough 0.5, run 0.86 | cells 0.7 violet, melt 0.32 ×0.4, breathe 0.65 ×0.4, gradientmap 0.34 violet, depthpulse 0.4 ×0.3 |
| durban | Durban Poison | Aniseed and no brakes at all. You run 50% faster | sway 0.05, slow -0.12, wiggle 0.35, heart 1.5, run 1.55 | motionwarp 0.75, radial 0.24 ×1.6, vibrance 1, echoes 0.35, saturation 0.4 ×1.4 |
| gold | Acapulco Gold | Toffee-colored, and so is the light. You earn 50% more | sway 0.15, slow 0, wiggle 0.1, heart 1.1, pay 1.5 | mandala 0.65 temple ×0.5, halo 1.2 molten, gradientmap 0.42 lemon, morphobj 0.3 ×0.7, solarize 0.08 ×0.5 |
| pineapple | Pineapple Express | Fruit salad with a grudge. Your punches land three times as hard | sway 0.2, slow -0.04, wiggle 0.3, heart 1.25, fist 3 | comic 0.6, ripple 0.4 ×0.9, vibrance 0.9, kaleido 0.12 ×0.4, huecycle 0.18 ×0.5 |
| train | Trainwreck | It arrives all at once and takes the bend too fast. Anything you drive pulls much harder | sway 0.8, slow 0.04, wiggle 0.2, heart 1.3, motor 1.6 | stretch 0.5 ×0.8, corridor 0.5 ×0.8, trails 0.85 molten, lean 0.45 ×0.6, depthpulse 0.55 |
| maui | Maui Wowie | Pineapple, salt and a long way up. You jump two and a half times as high | sway 0.2, slow 0, heart 1.1, leap 2.5 | liquid 0.55 ×0.6, flow 0.9 ×0.7, ripple 0.45 ×0.6, gradientmap 0.42 reef, halo 1 reef, rainbow 0.4 reef ×0.6 |
| haze | Amnesia Haze | What were you doing? They’ve forgotten too. Police lose track of you three times as fast | sway 0.4, slow 0.1, lids 0.3, calm 3 | ghost 0.9 ×0.4, afterimage 0.9, halo 1.05 pastel, saturation 0.5 ×0.3, feedback 0.2 pastel |
| cheese | Cheese | Smells exactly like it. You’re starving, and food heals you three times as much | sway 0.3, slow 0.1, lids 0.35, wiggle 0.15, food 3 | scale 0.5 ×0.6, tessellate 0.55 lemon, cells 0.55 lemon, morphobj 0.5 ×0.6, posterize 0.2 ×0.3 |
| glasseye | Glass Eye | You can’t stop looking, and walls don’t help them. You see people through anything | sway 0.15, slow 0.05, heart 1.2, sight 1 | outline 0.6 xray, lattice 0.45 xray ×0.5, aberration 0.55, recursion 0.35 abyss ×0.4, impshadow 0.4 ×0.4 |
| tuesday | Red Tuesday | It’s that kind of day. Your guns hit 50% harder | sway 0.2, slow -0.02, heart 1.6, gun 1.5 | pulse 0.7 molten ×1.3, zones 0.4, gradientmap 0.42 molten, twist 0.28 ×0.5, impossible 0.3 molten |
| nightjar | Nightjar (wild) | It only opens in the dark, and then you can see in it | sway 0.25, slow 0.12, lids 0.15 | nightvis 0.3, halo 0.8 aurora, biolum 0.8 aurora, outline 0.22 aurora, trails 0.45 aurora |
| porch | Porchlight (wild) | Everything has a light on inside it | sway 0.3, slow 0.05, heal 1 | halo 1.3 molten, biolum 1 molten, vibrance 0.8, breathe 0.35 ×0.6, cells 0.3 molten |
| hush | Hush (wild) | The room turns down. People take less notice of the noise you make | sway 0.2, slow 0.22, lids 0.3, heart 0.85, quiet 0.35 | saturation 0.6 ×0.3, slowmo 0.5, gradientmap 0.5 pastel, halo 1 pastel, breathe 0.3 ×0.3, layers 0.25 pastel ×0.4 |


### D5. Yarts, papers

Heat settings [name, dose for a pull, oil used, cloud size, volts]: Low / 0.2 / 0.033 / 1 / 2.8V; Medium / 0.32 / 0.05 / 1.5 / 3.2V; High / 0.5 / 0.083 / 2.3 / 3.7V.

Shells: Black, White, Chrome, Rainbow, Red, Teal, Violet. Mouthpieces: White ceramic, Clear glass, Flared metal, Black, Gold.

| Paper | Text | Gives | Puffs |
|---|---|---|---|
| Classic | A short paper, quick to roll | joint | 5 |
| King size | Long and slim, for sharing | joint | 8 |
| Blunt wrap | Thick brown leaf that burns slowly | blunt | 9 |


### D6. Vehicles

Mass in kg, size in blocks (length × width × height), torque in Nm. Top speed is the gearing limit.

| Id | Name | Mass | Size | Drive | Torque | Top km/h | Grip | Notes | Text |
|---|---|---|---|---|---|---|---|---|---|
| sedan | Marlow Sedan | 1450 | 4.7 × 1.84 × 1.44 | front | 270 | 249 | 1.02 |  | Calm and predictable |
| coupe | Vesper GT | 1320 | 4.45 × 1.9 × 1.24 | rear | 470 | 330 | 1.28 |  | Fast, low and sharp |
| hatch | Pico Hatch | 1050 | 3.85 × 1.7 × 1.5 | front | 175 | 213 | 1.08 |  | Tiny and eager |
| suv | Ridgeback | 2150 | 4.85 × 1.98 × 1.82 | all | 480 | 262 | 0.98 |  | Heavy, tall, climbs kerbs |
| pickup | Tallgrass | 2050 | 5.4 × 1.98 × 1.82 | rear | 520 | 272 | 0.92 |  | Loose rear end, big torque |
| police | Patrol Car | 1700 | 4.95 × 1.9 × 1.47 | rear | 560 | 279 | 1.2 | police | Quick, tough, and has a siren |
| swat | Response Van | 2900 | 5.6 × 2.06 × 2.4 | all | 760 | 242 | 1.05 | police | A wall on wheels |
| van | Parcel Van | 2300 | 5.3 × 2 × 2.35 | rear | 380 | 203 | 0.88 |  | Top-heavy, handle with care |
| muscle | Bandolier 68 | 1620 | 4.95 × 1.92 × 1.33 | rear | 640 | 219 | 0.95 |  | All torque, slides on demand |
| hyper | Nocturne | 1390 | 4.55 × 2.02 × 1.13 | all | 820 | 461 | 1.5 | hyper car, dev menu only | Eight hundred horses and no patience |
| roadster | Lark Spider | 1080 | 4 × 1.78 × 1.22 | rear | 260 | 294 | 1.2 |  | No roof, light feet |
| taxi | City Cab | 1620 | 4.85 × 1.86 × 1.48 | front | 300 | 240 | 1 | fixed paint | Two million miles on the clock |
| limo | Marquess | 2650 | 7.9 × 1.94 × 1.48 | rear | 610 | 244 | 0.98 | fixed paint | Eight metres of somebody else’s money |
| truck | Hauler 7T | 5200 | 7.1 × 2.3 × 2.55 | rear | 1150 | 195 | 0.86 |  | Slow to start, slower to stop |
| bus | Route 9 Bus | 9800 | 10.6 × 2.5 × 3.05 | rear | 1700 | 123 | 0.86 | fixed paint | Ten tonnes. Mind the doors |
| ambulance | Ambulance | 2950 | 5.7 × 2.08 × 2.5 | rear | 620 | 230 | 1.02 | fixed paint | Siren on the horn key |
| monster | Old Tremor | 3600 | 5.3 × 2.3 × 2.75 | all | 1500 | 341 | 1.12 |  | Drives over the problem |
| buggy | Dune Rat | 780 | 3.5 × 1.86 × 1.62 | rear | 230 | 213 | 1.05 |  | A cage, an engine and four big tyres |
| wagon | Marlow Estate | 1580 | 4.85 × 1.85 × 1.49 | front | 290 | 245 | 1.02 |  | Room for a dog, two bikes and a body |
| rally | Gravel Hawk | 1240 | 4.1 × 1.86 × 1.46 | all | 460 | 270 | 1.26 | fixed paint | Happiest sideways with mud on it |
| vintage | Starliner 59 | 2050 | 5.65 × 2.04 × 1.42 | rear | 540 | 197 | 0.86 | fixed paint | Chrome, fins and the turning circle of a ferry |
| wedge | Halcyon 84 | 1290 | 4.35 × 1.98 × 1.1 | rear | 560 | 270 | 1.34 |  | A bedroom poster you can crash |
| drag | Quarter Past | 1180 | 5.2 × 1.86 × 1.24 | rear | 1500 | 294 | 1.3 | fixed paint | Goes in one direction, extremely |
| boulder | Boulder 4x4 | 2100 | 4.2 × 1.94 × 1.92 | all | 470 | 234 | 1.04 |  | Square, stubborn and good at hills |
| kei | Bento Box | 860 | 3.35 × 1.48 × 1.86 | rear | 110 | 188 | 0.94 |  | Fits in places that aren’t roads |
| icecream | Mr. Drizzle | 2700 | 5.4 × 2.06 × 2.5 | rear | 360 | 200 | 0.88 | fixed paint | The tune never stops, even in your sleep |
| hearse | Last Call | 2450 | 6.2 × 1.94 × 1.62 | rear | 520 | 232 | 0.95 | fixed paint | Everyone moves out of the way, eventually |
| vault | Vault Runner | 6400 | 6.4 × 2.3 × 2.75 | all | 1350 | 164 | 0.98 | fixed paint | Built to be robbed and never has been |
| fire | Engine 7 | 8200 | 8.4 × 2.44 × 2.85 | rear | 1800 | 144 | 0.95 | fixed paint | Siren on the horn key, ladder on the roof |
| gt | Belvedere GT | 1690 | 4.8 × 1.96 × 1.34 | rear | 690 | 349 | 1.24 |  | Crosses a continent, then parks outside dinner |
| volt | Quiet One | 1980 | 4.7 × 1.94 × 1.56 | all | 620 | 330 | 1.14 |  | No engine note, no small talk |
| lowrider | Sunday Slow | 1880 | 5.5 × 1.98 × 1.32 | rear | 470 | 189 | 0.9 | fixed paint | Low, loud and in no hurry at all |
| camper | Slow Horizon | 3600 | 6.6 × 2.2 × 2.95 | rear | 430 | 191 | 0.86 | fixed paint | Everything you own, at forty miles an hour |
| trophy | Dust Prophet | 1900 | 4.9 × 2.12 × 1.92 | all | 900 | 323 | 1.12 | fixed paint | Takes the direct route, whatever is on it |
| tow | Hook and Sinker | 4300 | 6.4 × 2.2 × 2.3 | rear | 980 | 154 | 0.92 | fixed paint | Turns up before you’ve even crashed |
| horizon | Event Horizon | 1090 | 4.85 × 2.08 × 1.06 | all | 1180 | 599 | 1.9 | hyper car, dev menu only | Light goes in. It doesn’t come out |
| seraph | Seraph | 1260 | 4.7 × 2.06 × 1.12 | all | 1080 | 510 | 1.75 | hyper car, dev menu only | Wings folded, for now |
| kilowatt | Kilowatt Nine | 1720 | 4.75 × 2.04 × 1.14 | all | 1900 | 255 | 1.8 | hyper car, dev menu only | Two thousand horses, all of them silent |
| mantis | Mantis R | 880 | 4.3 × 2.02 × 1.12 | rear | 820 | 546 | 1.85 | hyper car, dev menu only | No roof, no doors, no excuses |
| redshift | Red Shift | 1420 | 5.5 × 2.04 × 1.1 | all | 1650 | 723 | 1.6 | hyper car, dev menu only | Everything behind you turns a different color |
| chopper | Long Goodbye | 330 | 2.55 × 0.82 × 1.45 | rear | 150 | 210 | 1.05 | motorbike | Low, loud and in no rush |
| bike | Switchblade 600 | 260 | 2.1 × 0.72 × 1.5 | rear | 118 | 276 | 1.25 | motorbike | Two wheels. Falling off is optional |

Paints: #b01818 #e8e6e0 #15181b #5e666c #1d3f73 #a9adb0 #27573f #c9a227 #7c2d4a #d86a1f #3f7f8c #8a7258.

Tuning ranges: power 0.3 to 5, top 0.6 to 2.2, grip 0.3 to 3, brake 0.3 to 3, stiff 0.5 to 3, damp 0.4 to 2.5, height -0.1 to 0.35, steer 0.6 to 1.6, weight 0.4 to 3, down 0 to 6, balance 0.2 to 0.8. Plus driven wheels, nitro, driver aids, wheels, underglow. Ready-made setups:

| Setup | Changes |
|---|---|
| Stock | standard |
| Street racer | power 1.7, grip 1.35, brake 1.4, stiff 1.5, damp 1.3, height -0.05, top 1.25, down 2 |
| Drift | power 1.8, grip 0.82, steer 1.45, drive rear, stiff 1.4, balance 0.62, assist false |
| Off-road | height 0.22, stiff 0.75, damp 0.9, grip 1.2, drive all, power 1.2 |
| Lowrider | height -0.1, stiff 0.6, damp 0.5, glow #8d5bff |
| Rocket | power 5, top 2.2, grip 2.2, brake 2.4, down 5, nitro true, drive all |

Crash settings start at: on true, soft 1, resist 1, elastic 0.12, spread 1, fragile 1, glass true, parts true, wheels true, engine true, fire true, crease 1, shove 1, hurt 1, sparks 1, cabin 0.4. Ranges: soft 0.2 to 3, resist 0.2 to 4, elastic 0 to 1, spread 0.5 to 2.5, fragile 0.2 to 4, crease 0 to 2.5, shove 0.2 to 4, hurt 0 to 3, sparks 0 to 3, cabin 0.05 to 1.2. Presets:

| Preset | Changes |
|---|---|
| Realistic | standard |
| Glass cannon | soft 1.7, resist 0.7, fragile 3 |
| Tank | soft 0.35, resist 3.2, fragile 0.35 |
| Demolition derby | soft 1.2, resist 1.4, fragile 0.7, shove 1.6, hurt 0.25, fire false, sparks 2 |
| Jelly | crease 0, soft 2.2, resist 0.5, elastic 0.92, spread 1.9, parts false, wheels false, fire false |
| Paper car | soft 3, resist 0.3, fragile 4, spread 1.4 |

Explosions start at: size 1, debris 1, smoke 1, shake 1, wave true.

### D7. Shops

Prices are [item, dollars, how many you get].

**corner** (CORNER STORE / 24 HR MARKET, sign #1f8a5b):
- From the shelves: Soda $2, Energy drink $4, Chips $3, Sandwich $7, Beer $4
- Behind the counter: Cigarette $9 for 10, Cigar $8, Rolling kit $6, Vape $25, Weed gummies $12 for 2
- Under the counter: Study pills $20 for 2, Naloxone $15, Baseball bat $20, Knife $18
- Yarts: Yart, box battery $45, Yart, pen battery $20, Blue Dream cart $25, OG Kush cart $25, Lemon Fog cart $25, Sour Diesel cart $25, Pineapple Express cart $25, Cheese cart $25

**liquor** (LIQUOR / BOTTLE SHOP, sign #a3202c):
- Bottles: Beer $4, Red wine $12, Whiskey $22, Energy drink $4
- Smokes: Cigarette $9 for 10, Cigar $8, Blunt $10, Glass pipe $14, Yart, pen battery $20
- Carts: Northern Lights cart $25, Granddaddy Purple cart $25, White Widow cart $25, Old Couch cart $25, Maui Wowie cart $25, Acapulco Gold cart $25
- Ask quietly: Nitrous balloon $6 for 3, Molotov $15, Stun gun $60, Sawn-off $120

**wok** (LUCKY CARTON / NIGHT NOODLES, sign #b3121f):
- From the wok, boxed to go: Lo mein $11, Orange chicken $13, Fried rice $9
- Cold drinks: Soda $2, Beer $4, Energy drink $4
- Not on the menu: Chow Chow Mein $88

**Alley dealers**, 12 of them, each with 9 of these: Cocaine $30, Crack $20, Crystal $25, Down $25, Fentanyl $15, PCP $25, Opium $30, Ketamine $25, DMT $35, Bars $12 for 2, Lean $15, Study pills $18 for 2, 2C-B $15, Salvia $14, LSD tab $12 for 2, Pill $10 for 2. And 3 of these: Pistol $90, SMG $220, Revolver $160, Machete $35, Grenade $40 for 2, Naloxone $10. And 5 carts at $14. Names: Half-Moon, Teeth, Uncle Static, Slim, The Dentist, Quarters, Mothman, Lefty, Cousin Ray, Nine Lives, Wet Paul, Sundial.

### D8. Places

Landmarks (x, z): Your house (61, 106), Central park (0, 50), Sky tower (66, 0), Gallery (-100, 38), Car park (58, -100), Fountain plaza (0, -76), The yards (-340, 240), Neon Strip (55, -545), Marrow Hills (-45, 545), The harbor (545, 55), Stunt Flats (-545, 155), Boardwalk (45, -745), Big wheel (0, -678), Sallow Farms (45, 745), Airfield (-745, 45), Outer docks (745, 145). Top of the tower: (100, 8), 188 blocks up.

Shop doors (x, z): **corner** (-66, 71) (109, 68) (-65, -118) (34, 229) (164, -116) (-219, -34) (-164, 216) (284, 36) (206, 236) (32, -264) (-192, -236) (-36, 384). **liquor** (-66, 119) (-65, -73) (166, 71) (105, -164) (-234, 29) (92, 264) (-219, 236) (-234, -168) (300, -64). **wok** (-119, 66) (109, 132) (164, -68) (-16, -164) (-68, 264) (-236, -108) (329, 64) (164, 332).

Gangs: Moss Street #39704a, turf centre (-200, 100), carries pistol, bat, smg, pistol, knife, sawnoff. Nine Lanterns #96302c, turf centre (200, -100), carries smg, pistol, knife, revolver, bat, smg. Harbor Kings #b98a2c, turf centre (300, 200), carries shotgun, bat, battle, pistol, bat, revolver. The Violets #64488f, turf centre (-100, -200), carries pistol, smg, pistol, knife, shotgun, bat.

Weather: Clear, Cloudy, Overcast, Fog, Rain, Downpour. Sky moods: Natural (natural, #ffffff, 0), Amber haze (amber, #ffb46a, 0.55), Violet dusk (violet, #a26bff, 0.55), Mint (mint, #5fffc0, 0.5), Rose (rose, #ff7aa8, 0.5), Black sun (void, #1c2230, 0.88).

### D9. The hallucination engine: 66 effects

Each has: on, and intensity 0 to 1.5, speed 0 to 4, scale 0.25 to 4, frequency 0.25 to 4, direction 0 to 360, wander 0 to 1, style 0 to 5, blend 0 to 7, seed 0 to 1000, two colors, a palette. Styles: Steady, Breathe, Pulse, Drift, Heartbeat, Music. Blends: Normal, Add, Screen, Multiply, Overlay, Difference, Soft light, Hue only. Stages: `world` bends geometry, `surface` paints on it, `screen` warps or recolors the picture, `time` uses earlier frames.

| Id | Name | Group | Stage | What it does |
|---|---|---|---|---|
| fractal | Fractal bloom | Geometry | surface | Nested glowing fractals on every surface |
| mandala | Mandalas | Geometry | surface | Turning rosettes tiled over walls and roads |
| sacred | Sacred geometry | Geometry | surface | Interlocking circle lattice |
| spirals | Spirals | Geometry | surface | Logarithmic spirals winding forever |
| tessellate | Tessellation | Geometry | surface | Hexagon tiles that shift and light up |
| recursion | Infinite squares | Geometry | surface | Frames within frames, falling inward |
| impossible | Impossible cubes | Geometry | surface | Stacked cubes that flip inside out |
| weave | Woven lines | Geometry | surface | Truchet ribbons threading through each other |
| lattice | Hyper lattice | Geometry | surface | A 3D grid that slices through the whole city |
| kaleido | Kaleidoscope | Geometry | screen | Mirrors your whole view into wedges |
| breathe | Breathing buildings | World bending | world | Blocks swell and contract around you |
| wallpulse | Bulging walls | World bending | world | Walls push out and pull back in waves |
| ripple | Rippling roads | World bending | world | Rings roll outward under the streets |
| liquid | Liquid ground | World bending | world | The street moves like open water |
| stretch | Stretching | World bending | world | Buildings and objects grow and squash |
| twist | Twisted towers | World bending | world | Towers corkscrew into impossible shapes |
| melt | Melting | World bending | world | Everything sags and drips toward the street |
| fold | Folding city | World bending | world | The city curls up and over your head |
| morph | Morphing matter | World bending | world | Slow, lumpy deformation of all geometry |
| lean | Leaning streets | World bending | world | Perspective tips over sideways |
| corridor | Infinite corridor | World bending | screen | Your view becomes an endless hallway |
| vibrance | Vivid color | Color | screen | Pushes color far past normal |
| huecycle | Color cycling | Color | screen | Every hue rotates over time |
| rgbsplit | RGB split | Color | screen | Red, green and blue drift apart |
| aberration | Chromatic aberration | Color | screen | Lens fringes that grow toward the edges |
| rainbow | Rainbow gradient | Color | surface | Bands of color sweep through the streets |
| gradientmap | Palette remap | Color | screen | Rebuilds the picture from your palette |
| invert | Inversion | Color | screen | Flips light and dark in drifting regions |
| saturation | Saturation tide | Color | screen | Color drains away and floods back |
| zones | Random color zones | Color | surface | Pieces of the city pick their own colors |
| outline | Neon outlines | Color | surface | Glowing tube light on every edge |
| posterize | Poster bands | Color | screen | Smooth shading breaks into flat steps |
| halo | Dream haze | Color | screen | Light spills softly out of bright places |
| solarize | Solarize | Color | screen | Bright tones fold back on themselves |
| trails | Light trails | Motion | time | Moving things leave streaks behind |
| ghost | Ghosting | Motion | time | A faint double floats beside the world |
| afterimage | Afterimages | Motion | time | Opposite colors linger where you looked |
| echoes | Motion echoes | Motion | time | Tinted copies of the last second |
| stutter | Frame shards | Motion | time | Tiles of the view replay earlier frames |
| slowmo | Slow motion | Motion | time | City time slows and smears together |
| motionwarp | Motion warp | Motion | screen | Moving fast bends the edges of the world |
| radial | Radial distortion | Motion | screen | The view bulges and pinches like a lens |
| feedback | Camera feedback | Motion | time | The picture films itself into a spiral |
| breathetex | Breathing textures | Organic | surface | Surface detail inhales and exhales |
| flow | Flowing surfaces | Organic | surface | Materials stream across walls and roads |
| cells | Living cells | Organic | surface | Membranes and nuclei crawl over surfaces |
| veins | Growing veins | Organic | surface | Root-like threads pulse through the city |
| pulse | Pulse waves | Organic | surface | Rings of light race out from where you stand |
| biolum | Bioluminescence | Organic | surface | Glowing spores and moss, strongest at night |
| ooze | Liquid lens | Organic | screen | As if looking through moving water |
| morphobj | Morphing objects | Organic | world | Cars, trees and people swell and shrink |
| depthpulse | Depth breathing | Space | engine | Distance itself stretches, like a dolly zoom |
| impshadow | Impossible shadows | Space | world | Shadows drift away from what casts them |
| floating | Floating objects | Space | world | Loose things lift off and tumble |
| horizon | Warped horizon | Space | world | The far city rises and falls like a wave |
| scale | Giant and tiny | Space | world | You grow to a giant, then shrink to an ant |
| tiles | Infinite repetition | Space | screen | The view repeats in a mirrored grid |
| droste | World inside world | Space | screen | Falls endlessly into its own picture |
| swirl | Swirl | Space | screen | Space winds around the point you look at |
| layers | Depth contours | Space | surface | Distance shown as drifting contour lines |
| pixel | Pixel art | Filters | screen | Chunky pixels, like an old console |
| vhs | VHS tape | Filters | screen | Tracking lines, bleed and wobble |
| nightvis | Night vision | Filters | screen | Green light amplification |
| thermal | Thermal | Filters | screen | Cold blues to white heat |
| comic | Comic ink | Filters | screen | Black outlines and printed dots |
| noir | Film noir | Filters | screen | Hard black and white with grain |

Palettes: Spectrum (spectrum) #ff2a4d #ffb300 #3dff6e #00c8ff #8a3dff; Mycelium (mycelium) #3b1f12 #c9833a #f0d9a6 #6f9a52 #1f4a3a; Blotter (blotter) #ff006e #ffbe0b #06d6a0 #118ab2 #f72585; Reef (reef) #003f5c #00a6a6 #7fffd4 #ff7f6b #ffd6a5; Aurora (aurora) #04122e #00ff9d #00b3ff #b14dff #0a2a4a; Neon tube (neon) #ff00c8 #00f0ff #fff200 #00ff66 #ff3b00; Molten (molten) #1a0000 #b31200 #ff6a00 #ffe14d #ff2e00; Temple (temple) #ffd23f #ee4266 #540d6e #0ead69 #3bceac; Soft focus (pastel) #ffc8dd #bde0fe #caffbf #fdffb6 #cdb4db; Abyss (abyss) #000814 #001d6e #0096c7 #00f5d4 #3a0ca3; Oil slick (oilslick) #0b0c2a #5b2a86 #00a19d #d9a441 #c2185b; X-ray (xray) #000000 #5f7a8a #ffffff #9fd3e6 #1b2b34; Violet hour (violet) #1a0830 #5a1fa8 #a04cff #e6b0ff #3a1470; Lemon light (lemon) #4a5a00 #c8d800 #fff23a #fffbc0 #a8e000.

Ready-made presets:

| Name | Text | Effects on |
|---|---|---|
| Mushroom dream | Slow organic breathing, flowing surfaces, earthy color | breathe 0.55, ripple 0.22, morph 0.6, vibrance 0.45, saturation 0.25, breathetex 0.7, flow 0.45, cells 0.45, veins 1.1, biolum 0.7, ooze 0.12 |
| LSD trip | Electric color, recursive patterns, mirrors and trails | fractal 0.65, mandala 0.7, sacred 0.45, kaleido 0.22, breathe 0.5, wallpulse 0.6, ripple 0.4, vibrance 0.9, huecycle 0.5, aberration 0.5, trails 0.35, echoes 0.15, breathetex 0.8 |
| DMT dimension | The city folds into fractal architecture | fractal 1, recursion 0.75, impossible 0.7, lattice 0.5, kaleido 0.35, twist 0.8, fold 0.75, vibrance 0.8, outline 0.45, feedback 0.3, impshadow 0.7, droste 0.12 |
| Liquid city | Buildings, roads and cars melt and run together | ripple 0.4, liquid 0.8, melt 0.8, morph 0.4, vibrance 0.5, rainbow 0.4, slowmo 0.35, breathetex 0.9, flow 1, ooze 0.5, morphobj 0.7 |
| Neon nightmare | Glowing edges, split color, a hostile future | weave 0.5, wallpulse 0.8, lean 0.35, vibrance 1, rgbsplit 0.6, aberration 0.8, invert 0.12, outline 1.1, trails 0.7, radial 0.2, pulse 0.9, layers 0.4 |
| Dream state | Soft focus, floating things, wrong distances | lean 0.25, gradientmap 0.32, halo 1, ghost 0.5, slowmo 0.5, flow 0.35, biolum 0.8, ooze 0.15, depthpulse 0.5, impshadow 0.5, floating 0.8, horizon 0.5, scale 0.25 |
| Custom | Your own mix, starting from clear sight |  |


### D10. The 19 woods of Trippy Walks

| Name | What grows | Plants a cell | Hour | Sky tint | Fog | Ground | Glow | Line |
|---|---|---|---|---|---|---|---|---|
| The Green Church | oak 5, birch 3 | 7 | 17.1 | #ffd9a0 0.25 | 0.3 | #8fae62 | #ffe08a | Somebody planted all of this in one afternoon. |
| Cap Country | shroomA 3, shroomB 3, shroomC 3, curl 1 | 6 | 18.7 | #a26bff 0.5 | 0.4 | #6a5a9a | #ff7ad9 | They lean in when you stop talking. |
| The Black Pines | pine 9, lamp 1 | 8 | 22.5 | #5fffc0 0.45 | 0.45 | #3f6a5a | #7fffe0 | The lamps grew here first. |
| Glass Grove | crystal 5, birch 3 | 6 | 6.7 | #ff7aa8 0.45 | 0.3 | #c0a0c8 | #9fe8ff | Every one of these is a word you nearly said. |
| The Watchers | eye 4, curl 3, birch 1 | 6 | 18.3 | #ffb46a 0.55 | 0.35 | #b07a4a | #ffd23a | They are only looking because you are. |
| The Ribs | curl 3, crystal 1, pine 2, giant ribs over the path | 5 | 19.4 | #ff5a5a 0.5 | 0.5 | #8a4a4a | #ff8a5a | You are walking down its throat, and it is purring. |
| Door Orchard | door 4, oak 3, birch 2 | 6 | 8.6 | #bfe8ff 0.3 | 0.3 | #9ac06a | #ffffff | Count them if you like. |
| Slow Lightning | curl 5, shroomB 2, crystal 2 | 7 | 0.5 | #6a8aff 0.6 | 0.35 | #4a5aa0 | #8affff | Your hands left a while ago. They’re up ahead. |
| Low Moons | moon 5, birch 2, pine 1 | 6 | 23.4 | #ffe6a8 0.35 | 0.4 | #5a6a8a | #fff0c0 | They were let down on strings so you could reach. |
| The Drowned Garden | coral 6, curl 2, shroomB 1 | 7 | 10.2 | #3ad0e0 0.6 | 0.5 | #4aa0a0 | #8affff | You have been breathing water for a mile. It suits you. |
| The Lending Wood | book 6, oak 2, lamp 1 | 6 | 16.4 | #ffca7a 0.4 | 0.3 | #a08a5a | #ffe08a | All of these are overdue. Nobody minds. |
| Applause | hand 6, birch 1, curl 1 | 6 | 19.1 | #ff8a9a 0.5 | 0.4 | #a86a6a | #ffb0c0 | They only want to know if you’d like a hand. |
| Paper Season | paper 7, door 1 | 8 | 7.6 | #ffffff 0.3 | 0.35 | #d8d0c8 | #ff9ad0 | Fold along the dotted line. The dotted line is the horizon. |
| Half Past | clock 5, pine 1, curl 1 | 6 | 18 | #ffb87a 0.45 | 0.4 | #8a7a52 | #ffe6a0 | They all tell the right time. It’s just not always the same day. |
| Candle Hill | candle 6, birch 2 | 6 | 21.6 | #ff9a5a 0.5 | 0.4 | #6a4a4a | #ffb84a | One for every night you stayed up. Don’t blow. |
| The Hum | hive 5, oak 2 | 6 | 16.9 | #ffc83a 0.55 | 0.35 | #a8923a | #ffd23a | The bees are in a meeting. It’s about you, and it’s going well. |
| Umbrella Weather | brolly 7, lamp 1 | 7 | 14.2 | #9ac8ff 0.45 | 0.5 | #6a9a8a | #bfe8ff | It has never once rained here. They live in hope. |
| The Pipes | organ 5, crystal 1, pine 1 | 5 | 5.8 | #c8a0ff 0.5 | 0.45 | #7a6a9a | #ffd98a | If you breathe in time with it, it plays your side of the conversation. |
| Sweet Tooth | lolly 5, cane 3, shroomA 1 | 7 | 9.8 | #ffb0e0 0.5 | 0.3 | #c89ac0 | #ff9ad0 | Everything here tastes of the colour it is. |

Lines you hear while walking: “The path was here before the ground was.” “A tree remembers your name and gets it slightly wrong.” “You have been walking for as long as there has been walking.” “Breathe out. The leaves were waiting for it.” “Somewhere behind you, the same trees are practising.” “It isn’t far. It has never been far.” “The moss is thinking about you, kindly.” “You could stop. The path wouldn’t.” “Everything here is waving. Wave back.” “This is the good part. So was that.” “The path has stopped pretending to go somewhere.” “You left a version of yourself at the last bend. He’s fine.” “The birds here only know one song, and it’s about you.” “There’s nothing in your pockets but warm.” “If you listen, the ground is counting your steps, and rounding up.”

The five voices the hallucination drifts between, each picking a few at a time: (1) fractal 0.7, mandala 0.75, sacred 0.6, spirals 0.65, tessellate 0.55, weave 0.5, lattice 0.45, impossible 0.45, recursion 0.5; (2) breathetex 0.9, flow 0.8, cells 0.6, veins 1, biolum 1, pulse 0.7; (3) breathe 0.7, ripple 0.4, liquid 0.5, morph 0.55, melt 0.35, twist 0.35, floating 0.45, wallpulse 0.5; (4) huecycle 0.55, rainbow 0.45, halo 0.7, gradientmap 0.35, outline 0.5, zones 0.35, saturation 0.5, vibrance 0.8; (5) trails 0.4, ghost 0.35, echoes 0.22, afterimage 0.35, ooze 0.2, depthpulse 0.35, swirl 0.2, kaleido 0.24, feedback 0.22, droste 0.1, horizon 0.35, impshadow 0.5.

### D11. Settings

Keys: Move forward / accelerate: KeyW; Move back / brake and reverse: KeyS; Move left / steer left: KeyA; Move right / steer right: KeyD; Sprint / hold breath / nitro: ShiftLeft; Jump / handbrake: Space; Walk slowly: ControlLeft; Get in or out, talk, pick up, use lifts: KeyF; Map and waypoints: KeyM; Switch camera: KeyV; Look behind: KeyC; Headlights: KeyL; Horn: KeyH; Lean right / shift up: KeyE; Lean left / shift down: KeyQ; Automatic / manual gearbox: KeyG; Reload / flip car upright: KeyR; Garage: KeyB; Inventory: KeyI; Fire mode: KeyY; Next slot: KeyZ; Drop what you hold: KeyJ; Inventory and dev menu: Tab; Laptop, in Dealer Mode: KeyK; Hallucination editor: Backquote; Normal vision on / off: KeyN; Randomize effects: KeyX; Next preset: Period; Previous preset: Comma; Stronger: BracketRight; Weaker: BracketLeft; Quick effect bar: KeyT; Hide interface: KeyU; Play / pause music: KeyP.

Dev menu switches start at: god false, fly false, ammo false, noReload false, explosive false, superPunch false, speed 1, jump 1, gravity 1, time 1, freezePeople false, freezeTraffic false, riot false, ceasefire false, neverWanted false, ragdollCalm false, heads 1, boost 1, grip 1, carProof false, wire false, rainbow false, oneHit false, rapid false, vampire false, hover false, field false, rush false, nitro false.

Gun feel starts at: recoil 1, kick 1, spread 1, sway 1, settle 1. Ranges: recoil 0 to 3, kick 0 to 2.5, spread 0 to 3, sway 0 to 3, settle 0 to 1.08.

Blood and gore starts at: on true, blood 1, spray 1, size 1, limbs true, ease 0.5, chunks true, wounds true, pools true, walls true, lens true, last 90, style real, color #420303, liquid true, flow 1, dry 75, bleed 1, prints true. Ranges: blood 0.1 to 3, spray 0.3 to 3, size 0.4 to 2.5, ease 0 to 1, last 10 to 300, flow 0.2 to 4, dry 8 to 300, bleed 0 to 4. Presets: None {on false}; Light {blood 0.4, spray 0.7, size 0.7, limbs false, chunks false, pools false, lens false}; Realistic {}; Brutal {bleed 1.8, blood 1.9, spray 1.5, size 1.4, ease 0.8, last 200}; Ridiculous {flow 2.5, bleed 3, blood 3, spray 3, size 2.2, ease 1, last 300}; Paint {flow 1.6, dry 30, blood 1.8, spray 1.7, size 1.6, style paint}.

Graphics presets: Potato, Low, Medium, High, Ultra, Cinematic, Custom. What High switches: scale 1, aa max, fx 2, shadow true, shadowQ 2, soft true, golden true, sunMove true, ao true, ssr true, ssrQ 1, sss true, fog true, shafts true, atmo true, vclouds true, bloom true, blur true, dof false, dofAmt 1, aces true, grade true, look natural, autoExp true, vignette true, ca false, grain false, tex 2, parts 2, smokeQ 2, view 900, detail 1, crowd 1, trip 2.

Sound effects tied to the hallucination: Reverb (everything rings in a huge space), Echo (sounds repeat and fade), Pitch drift (pitch slides slowly up and down), Filter sweep (muffles and opens like breathing), Flanger (a hollow, jet-like shimmer), Stereo swirl (sound circles around your head).

## Appendix E. Test values

Worked out with the original code. Match them to 4 decimals.

| Call | Result |
|---|---|
| `worth('nightjar', 0.6, 0, false)` | 23.1440 |
| `worth('nightjar', 0.8, 40, true)` | 34.0032 |
| `worth('hush', 1, 100, true)` | 74.8091 |
| `worth('porch', 0.5, 15, false)` | 17.6212 |
| `verdict(16, 20, 0.5)` | accepted, A gift, +5 |
| `verdict(20, 20, 0.5)` | accepted, Fair, +3 |
| `verdict(23, 20, 0.5)` | accepted, Steep, −1 |
| `verdict(24, 20, 0.5)` | refused, Too much, −3 |
| `verdict(33, 20, 0.5)` | refused, An insult, −8 |
| `pittance('nightjar', 0.8, 26)` | 10 |
| `pittance('hush', 0.8, 26)` | 17 |
| `pittance('hush', 0.8, 6)` | 6 |
| `mixIn({n: 4, q: 0.5}, 2, 0.8)` | 6 pieces, quality 0.6 |

One plant from seed (`g` 0.001, `w` 0.12, `care` 0), stepped at 0.05 s, watered to 1 whenever `w` is below 0.72. Allow one second and 0.001 either way:

| Set-up | Ripe after | Leaves | Quality |
|---|---|---|---|
| Nothing extra | 150 s | 6 | 0.7995 |
| Better lamps | 100 s | 6 | 0.7995 |
| Lamps, food, pinched, scissors | 77 s | 10 | 0.8795 |
| The Old Lady's cutting | 150 s | 9 | 0.9998 |
| The first seed (`fast` 9) | 17 s | 6 | 0.7995 |
| Never watered | 1232 s | 4 | 0.3027 |
