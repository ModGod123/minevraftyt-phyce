# Build PHYCE Dealer Mode in Minecraft

You are building a Minecraft mod that recreates the **Dealer Mode** story of my game PHYCE. Same story, same words, same order, same numbers, same city layout, told with Minecraft blocks, entities and screens. Work until the finish line in section 16 is met. This file holds everything you need: the plan first, then the complete original story script (Appendix A), the original numbers (Appendix B) and test values (Appendix C).

## 1. Where things are

- **GitHub repo:** https://github.com/ModGod123/minevraftyt-phyce (that spelling is correct). The mod’s source goes here. When this prompt was written the repo had no commits, so expect an empty repo and don’t be surprised by it.
- **Modrinth modpack:** I have put the project in a Modrinth modpack. Find it before you write any code, in this order:
  1. In the repo: a `.mrpack` file (a zip with `modrinth.index.json` inside) or an unpacked `modrinth.index.json`. Its `dependencies` block names the Minecraft version and the loader.
  2. On this computer, in the Modrinth App’s instances: `%AppData%\ModrinthApp\profiles\` on Windows, `~/Library/Application Support/ModrinthApp/profiles/` on macOS, `~/.local/share/ModrinthApp/profiles/` on Linux. Look for a name like "phyce" or "minevraftyt". `logs/latest.log` states the exact Minecraft version and loader, and the jars in `mods/` confirm the loader (`fabric.mod.json` or `META-INF/neoforge.mods.toml`).
- **Reference folder (optional):** if `reference/` exists beside this file, it has the original source of Dealer Mode and 13 screenshots. Use the pictures for how each room and screen should feel. If it isn’t there, carry on: this file is enough. The original game’s own GitHub repo may be missing Dealer Mode, so don’t rely on it.

**Match the pack exactly:** its Minecraft version, its loader, its Java version. If you find neither a pack nor a version, ask me one question, "Which Minecraft version and loader?", and wait. If I say "you choose", use Fabric on the newest Minecraft version that has a stable Fabric API.

Minecraft modding changes quickly. Version 26.1 and later need Java 25 and use Mojang’s own names with no mappings; 1.21.x uses Java 21 and does need mappings. Read the loader’s current documentation and official template for the exact version you found. Don’t write version-specific code from memory.

## 2. What "1:1" means

| Must be identical | Made in Minecraft’s style |
|---|---|
| All 20 acts, 51 steps, their order, choices and both endings | Buildings, people, cars and items: blocks, voxel models, 16× to 32× textures |
| Every line of dialogue, caption, goal and toast, character for character, curly quotes included | Animations: simple Minecraft-like poses |
| Every price, timer, count, formula, reward and unlock | Mouse minigames become custom screens with the same steps and scoring |
| Where everything stands in the city (1 metre = 1 block, same x and z) | Aiming, driving and hits: tuned to feel good in Minecraft |
| Names, colors and descriptions | Sound: vanilla sounds or ones you make yourself |

If you must differ from the original, choose the closest thing that is fun, and add one line to `DIFFERENCES.md` saying what and why. Never silently leave something out or shorten the script.

## 3. Rules

1. **Everything sold is invented** (Nightjar, Porchlights, Night rolls, Hush). Keep it that way. No real drugs, and no real growing, dosing or making instructions.
2. All art, models and sounds are made by you in code or drawn by you, or are CC0/MIT and listed in `CREDITS.md`. No real brands, no characters from other games, nothing copied from other mods.
3. Don’t touch my playing instance until the end. Back it up first, never change my existing worlds, never remove my mods. Test in the development client or in a copy.
4. **Don’t publish anything to Modrinth.** Its content rules don’t allow projects made mostly by AI to be published publicly. This is for my own pack. Tell me if you think I’m about to break that rule.
5. Commit to the repo after every milestone with a clear message, and push. Never force-push. Never commit other people’s mod jars, secrets, `run/`, `build/` or `reference/`.
6. Add another mod as a dependency only if it is already in my pack or I say yes. If the pack already has a gun, vehicle or animation library mod, tell me and suggest whether to use it.
7. Keep it small and readable. One generic system driven by data is better than twenty special cases.
8. This job is longer than one sitting. First copy this file into the repo as `docs/DEALER.md`, write a short `CLAUDE.md` that points to it, and keep a `PROGRESS.md` with what is done, what is next and how to run the tests. After any break, read those three first.

## 4. Shape of the mod

Mod id `phyce_dealer`, display name "PHYCE: Dealer".

- `core`: plain Java with **no Minecraft imports**. Numbers, formulas, growth, haggling, crew, saving, the story state. This is what the unit tests cover.
- `story`: the script runner and the 20 acts. Put the dialogue in a data file (JSON), and the logic in code.
- `world`: the city generator, the back room, map positions.
- `entity`: buyers, crew, drifters, visitors, enemies, police, vehicles.
- `client`: HUD, dialogue, haggling, laptop, map, minigames, effects.

The server owns all state: money, goods, prices, story progress. The client only sends what the player pressed, and the server checks it (distance, stock, money). Make it a single-player story. On a shared world, the story belongs to the player who started it.

**Starting it:** a **Dealer** button on the title screen that opens (or creates) a world called "PHYCE Dealer" from the mod’s world preset. It shows the list of acts: finished acts and the next one can be played, later ones are locked. It has its own save and its own money.

In this world: adventure mode, no block breaking, no natural mobs, no hunger, no phantoms, no vanilla HUD hearts. Health is 100 HP shown as a bar (5 HP = 1 vanilla health point). It refills at 14 HP a second after 5 seconds without being hurt. One full day takes 24 real minutes. Starting an act replaces the inventory with the act’s own.

## 5. The city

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

## 6. The back room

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

## 7. What is on the screen

- **Top left:** money in teal, what you are carrying with a colored dot for each product, then the current goal. A marker in the world and on the map shows where the goal is.
- **Bottom left:** a small round map that turns with you: buyers as colored dots, strangers as pale dots, your corners, the shop as a house with a green dollar sign.
- **Right:** short messages that fade, for example "Wren wants 1 Nightjar" with the place under it.
- **Bottom:** captions for things nobody is seen to say.
- **Dialogue:** speaker’s name, one line at a time, a key to continue, buttons for choices. The camera turns gently to the speaker. A phone call works anywhere: a chime, "Odile is calling", then the lines.
- **Act title card** when an act starts, and an ending card at the end.
- **Laptop (K, or the desk):** a dark green machine called "Marsh Flowers" with cash, money taken in all, number sold, what you are known as, and the clock. Pages: Today (rank bar, one tile per pot, a "Needs you" list), People (name, how much they like you, what they want and what it’s worth, where, a Mark button), Stock, Order (from Nadia), Corners (who, where, still to sell, to collect, Mark) and Street (people sleeping out).
- **Map (M):** the city from above with names, dots, a waypoint you can set and a route to it.

Colors: night `#130a1a`, panel `#1d1227`, text `#f8f1fc`, yellow `#ffc629` for the main button, teal `#2fd3c2`, pink `#ff5597`, red `#ff4d55`. Laptop: green `#1f4a3c` on `#f2f4ea`. Everything must be usable with the keyboard, and readable at GUI scales 2, 3 and 4.

Keys, all rebindable: **F** use, **K** laptop, **M** map.

## 8. Growing

Everything in this section is in Appendix B as code. Copy the formulas exactly.

- Look at a pot and press F: the prompt offers the one thing that pot needs, in this order: plant (or "Empty pot. No seeds left", which opens the Order page), cut when ripe, brush the moths off, water when below 72%, feed, pinch out the small shoots, otherwise "NN% grown. Leave it be". Actions take 1.1 to 1.9 seconds with a small animation. **Cutting is one press**, not a minigame.
- A watered plant takes 150 seconds. Water runs out in about 95 seconds. A dry plant nearly stops, and lowers its care. Better lamps ×1.5, plant food ×1.3, moths up to −45%.
- The very first seed is special: it grows 9 times as fast.
- Leaves from a plant: 4 (7 from the Old Lady) + round(care × 2) + 2 with Odile’s scissors + 2 if pinched. Pinching is possible from 35% to 85% grown.
- **Moths** start once Nadia is supplying you, every 110 to 240 seconds, on one random plant between 15% and 95% grown. They start at 30% and get worse over about 40 seconds until brushed off.
- **Sleeping on the cot:** to 8:00 at night, to 20:00 by day. Every pot gets 75 seconds of growth, buyers' waits drop by 90 seconds, your sellers get 160 seconds of selling, the police forget you, health is full.
- **Nobody is ever stuck:** with under $15 and no seeds, leaf, plants, goods or takings anywhere, two seeds turn up: "Two seeds, stuck to the bottom of a drawer".

## 9. Making: three minigames at the long table

Each is a custom screen drawn as a view down onto the table, played with the mouse: step names along the top, one sentence of help, a progress or gauge bar, "Leave the table" always there. Let the player go on early where the original does. At the end show the quality, the score of each part and one line of advice. `band(v, lo, hi, soft)` = 1 inside lo to hi, falling to 0 over `soft` on either side.

**Trimming** turns every cut leaf into a bag of Nightjar. Bag quality = 60% leaf quality + 40% your score.
Strip the stem (drag 8 leaves away; yanking tears, −0.13 each) → Clip (click 15 stray tips; hitting a flower head costs 8%) → Weigh (hold to sprinkle; the last pinch keeps falling; aim for 0.94 to 1.06, soft 0.3) → Fold the bag (drag the top down three times) → Seal (run the iron along the fold; too long in one spot burns). Weights: strip 1, clip 1.4, weigh 1.2, seal 1. Results: over 0.9 "Odile would nod", over 0.7 "Good clean bags", over 0.45 "They’ll do", else "Bags, technically".

**Rolling** (from act 5) turns 1 bag into 3 Night rolls. Quality = half the bag’s, half your score.
Break it up → Grind (5 to 9.5 turns, soft 4.5) → Roll the filter → Lay the paper → Set the filter → Fill (evenly) → Shape it (0.72 to 1.06, soft 0.55) → Tuck → Lick → Seal → Pack (3 to 6 taps, soft 4) → Twist (1.4 to 3.6 turns, soft 1.6). Weights: grind 1, filter 0.6, fill 1.6, tight 1.6, tuck 0.8, gum 0.8, seal 1.4, pack 0.6, twist 0.8. Results: "You could frame it", "Beautifully rolled", "They’ll burn", "They look nervous".

**The candy press** (from act 9) turns 1 sugar and 2 bags into 8 Hush. Quality = 45% the bags', 55% your score.
Pour the syrup (0.62 to 0.8, soft 0.35) → Stir (6 to 10 turns, soft 5; more turns it grainy) → Color (3 drops; a fourth costs 30%) → Press (pull the lever three times as a needle crosses the green) → Knock them out (click all 8). Weights: pour 1, stir 1.3, color 0.7, press 1.5. Results: "Like shop glass", "Good and round", "Mostly round", "Shapes".

New goods mix with old ones: the lot takes the average quality.

**Using your own goods** is allowed and only does game things for about three minutes, fading in and out: Nightjar and Night rolls give night vision, soft glowing edges and slight sway; Porchlights a warm glow and slow healing; Hush quiets the sound and darkens the edges. Give the effects a strength setting and an off switch for people who get motion sick.

## 10. Selling

- **Known buyers** order one product at a time: `1 + floor(random × (1.4 + like/24))` pieces, what they like 70% of the time. Ordinary orders lapse after 270 seconds. Story orders wait forever. After a sale they wait 55 to 135 seconds.
- **Haggling:** walk up, press F, set a price each with a slider. It starts at the fair price (`worth`), and a hint reads A gift / Fair / Steep. They might walk / Too much / An insult. `verdict` decides. The third refusal sends them off for 150 seconds.
- A sale adds reputation `n × (0.5 + quality × 0.6)` and `round((quality − 0.4) × 12)` to how much they like you.
- **Strangers** (pale dots, from act 6) must be given a free taste first: like = round(8 + quality × 26), reputation +2.
- **Heat:** each piece sold adds 0.05, half at night, ×0.6 once you know Inspector Dell. It fades by 0.004 a second. Over 1, or if a police officer is within 26 blocks when you sell, you get one star and "Somebody called the police about you" or "The police saw that".
- **People sleeping out** always buy one of anything for what’s in their pocket (`pittance`). They start with $5 to $17 and find $2 to $7 every 75 seconds, up to $26. A sale adds 3 to how much they trust you, a gift 12. Every third gift to the same person, they name a buyer you don’t know yet. Write these people with dignity, as the script does.
- **Nadia’s prices** and everything else for sale are in Appendix B.

Spoken lines used all the time:
Accepted: “Pleasure.” / “Same time next week.” / “You’re a good kid.” / “I didn’t see you. You didn’t see me.” / “Oh, that’s the good one.” Above 85% quality: “Where have you been hiding this?” Below 40%: “It’ll have to do.”
Refused: “For that I could buy a hat.” / “Your grandmother would never.” / “Try again. Lower.” / “I’m tired, not stupid.”
Leaving: “Forget it. I’ll lie awake.” / “I know somebody else.” They don’t. / “Come back when you’ve calmed down.”
Sleeping out, sold: “Bless you. I mean that. I don’t mean it often.” / “That’s tonight sorted, then.” / “You didn’t see me smile.” / “I’ll sleep. I’ll actually sleep.” / Counts out the coins twice, so that you know it’s all there.
Sleeping out, given: “For nothing?”  A long look. “Nobody does nothing for nothing. Thank you.” / “I’ll remember that. I don’t remember much.” / “My mother would have liked you.”
Sleeping out, no money left: “That was the last of it. Come back tomorrow, I’ll have been lucky.” / “I’d only be buying it with buttons.”

## 11. Your sellers, and trouble

Take a corner from its gang and one of your people sells there, also while you are elsewhere: one piece every `pace` seconds, always from their biggest pile, putting `round(worth × (1 − cut))` in the till. You hand them goods ("Give 5", "Give all") and collect the takings in person.

Once Cricket works for you, every 7 to 12 minutes a gang comes back to one corner. You have 150 seconds. Win: +$60, reputation +6. Too late: that seller’s goods and takings are gone. This never happens during a mission.

**Police:** 0 to 5 stars. One or two stars bring officers on foot and a patrol car. Three or more bring roadblocks and more cars. Lose them by staying out of sight for 14 to 50 seconds, longer with more stars. At one star they hold their fire unless you have a weapon in your hands. Stand still next to one and you are arrested.

**Knocked out or arrested:** the screen goes solid black at once, with no text and no transition. Then it fades in and you wake in the back room, at the start of the current step, without 12% of your cash and 30% of the bags you carried. Nothing in the back room is ever lost. Failing a mission’s timer costs nothing and starts that step again.

## 12. Fighting and driving

**Weapons**, given by the script when needed. Damage is on the 100 HP scale:

| Weapon | Damage | Notes |
|---|---|---|
| Pistol | 34 | 12 rounds, 400 a minute, reload 1.55 s |
| SMG | 19 | 30 rounds, automatic, 850 a minute, reload 1.9 s |
| Shotgun | 14 × 9 | 6 shells, 74 a minute, one shell at a time, 0.52 s each |
| Revolver | 72 | 6 rounds, 150 a minute, reload 2.3 s |
| Sawn-off | 15 × 13 | 2 shells |
| Bat / Knife / Machete | 26 / 38 / 62 | a swing every 0.62 / 0.4 / 0.55 s |
| Molotov | fire | burns the ground for a few seconds, never spreads to buildings |

Right mouse aims, R reloads. Recoil, muzzle flash, tracers, hit sounds. No gore.

**Enemies** walk and take cover, use the listed weapon, and hit with the listed accuracy (0.2 to 0.44). They come in rings around a point. Beaten people drop $4.

**Vehicles:** the hearse, Cricket’s green bike, your green muscle car, the white van. Custom entities with arcade steering, up to about 28 blocks a second, a handbrake, damage, and no way to get stuck on a kerb. Getting in and out is instant, with no animation. The driver is visible, sitting properly. Parked cars and light traffic elsewhere are only decoration. Load chunks ahead of the car, so that driving never outruns the city.

## 13. The story engine

Each act has a title, an "about" line, sometimes a start hour, and steps. **A step is the save point:** progress, money and goods are saved when a step starts, and dying, quitting or failing returns you to the start of that step. Playing a later act from the list first applies the `after` results of every act before it.

The original script in Appendix A is JavaScript. Read it as a screenplay with exact stage directions. Most of the odd-looking code in it only builds 3D models, which you replace with blocks and entities. The rest means:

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

## 14. The 20 acts at a glance

A map to Appendix A, which always wins if the two differ.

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

## 15. Order of work

Finish each milestone, test it, commit it, then start the next. Send me a screenshot or a short note after each one, and keep going without waiting unless something in section 3 needs my answer.

1. **Set-up.** Find the pack, set up the project from the official template, an empty mod that loads in the pack’s version. `core` with Appendix B’s formulas and Appendix C’s values passing.
2. **A playable slice: act 1 from beginning to end.** Title-screen button, the back room, telephone, dialogue, plant, water, cut, the trimming minigame, saving. Plain art is fine. Show me this before building wide.
3. **The city:** generator, park, shopfront, exact places, map and round map, day and night.
4. **Selling:** buyers, haggling, laptop, people sleeping out, heat and police. Acts 2 and 3.
5. **Making:** porchlights, rolling, candy press, moths, ordering.
6. **Fighting and driving:** weapons, enemies, corners, sellers, raids, vehicles.
7. **Acts 4 to 20**, in order, both endings.
8. **Looks and sound:** models, textures, animations, effects, screens.
9. **Into the pack:** section 16.

## 16. Finish line

Don’t tell me it’s done until all of this is true. Show the command and its result for each check.

- [ ] Unit tests for `core` pass, with every value in Appendix C.
- [ ] A **script test** pulls every line passed to `say`, `lines`, `call`, `whisper`, `goal`, `caption` and `toast` out of Appendix A and fails if one is missing from the mod or differs by a single character. Appendix A has 20 acts, 51 steps and 158 passages in “curly quotes”.
- [ ] A **playthrough test** runs the whole story in a real game server (game tests or a scripted player), act 1 to act 20, once for each ending, doing what each goal asks. It also dies once in a fight, lets one timer run out, and quits and reloads in the middle of an act.
- [ ] A test for each minigame: a perfect run, a bad run, and leaving halfway loses nothing.
- [ ] No errors or missing textures in the log. The client starts with my whole pack, not only with this mod.
- [ ] At least 60 frames a second in the city on a normal PC at 12 chunks, or an honest note of what you measured and on what.
- [ ] You looked at screenshots of: the back room, the pots, each minigame, every laptop page, the shopfront by day and night, the park at night, haggling, a person sleeping out, each vehicle, a corner fight, the switch-house, the glasshouse and both ending cards. Fix what looks wrong.
- [ ] A jar in the pack: put it in the instance’s `mods/` folder after making a backup, and also build a `.mrpack` that has the jar in `overrides/mods/` and lists the pack’s other mods as they were. Attach both to a GitHub release, not to Modrinth.
- [ ] `README.md` (how to install, how to play, how to build), `DIFFERENCES.md`, `CREDITS.md` and `PROGRESS.md` are up to date and pushed.

If something can’t be tested where you are running, say so plainly instead of guessing.

**Start now:** find the pack and tell me in two or three sentences which Minecraft version, loader and mods you found. Then begin milestone 1.

---

## Appendix A. The complete story script

The original `acts.js`, unchanged. All dialogue is final. `SPOTS` are the places in the back room (section 6).

```js
import { V, barrage, prop, Geo, L, groundAt, THREE } from '../story/bits.js';
import { SPOTS } from './den.js';
import { CREW } from './goods.js';

const O = 'Odile', SUN = 'Mr. Sunday', NAD = 'Nadia Quill', DELL = 'Inspector Dell', go = (at, run) => ({ at, run }), KNOCK = V(SPOTS.enter.x + 0.9, SPOTS.enter.y, SPOTS.enter.z);
/** Somebody standing in the back room when the lights come up. */
const visitor = (s, kind, o = {}) => s.person(kind, KNOCK.x + (o.dx || 0.6), KNOCK.z + (o.dz || -0.4), 1.2, { y: SPOTS.enter.y, still: !!o.still, ...o });
const inside = async (s, text = 'Go back to the back room') => { if (s.g.home.at === 'den') return; s.goal(text, s.inDen(SPOTS.enter)); await s.until(() => s.g.home.at === 'den'); s.goal(null); };
const beat = async (s, list, text, at) => { s.goal(() => `${text}: ${s.left(list)} left`, { get x() { return list.find((q) => q.hp > 0 && !q.gone)?.pos.x ?? at.x; }, get z() { return list.find((q) => q.hp > 0 && !q.gone)?.pos.z ?? at.z; }, y: 2.4 }); await s.until(() => !s.left(list)); s.goal(null); };
const crewman = (id) => CREW.find((c) => c.id === id);
/** Take a corner from a gang, then put one of your own people on it. */
const corner = async (s, i, id, talk) => {
  const c = s.g.sb.gangs.crews[i], w = crewman(id); s.quiet = true; s.arm(['pistol', 60], ['smg', 200]); if (!s.st.flags['won' + i]) { s.crew(i); const n = c.d.name; s.goal(`Go to ${n}`, { x: c.x, z: c.z, y: 2.4 }); await s.until(() => Math.hypot(s.g.focus.x - c.x, s.g.focus.z - c.z) < 34 || c.mad); await beat(s, c.men, `Take the corner from ${n}`, c); s.st.flags['won' + i] = true; c.keep = false; }
  await s.wait(1.2); s.hire(id); s.st.rep += 8; await s.wait(0.4); s.goal(`Talk to ${w.name}`, { x: c.x, z: c.z, y: 2.2 }); const p = () => s.stood[id]; await s.until(() => !!p()); await s.use(V(c.x, groundAt(c.x, c.z), c.z), `Talk to ${w.name}`, 3); s.goal(null); s.face = p(); await s.lines(w.name, ...talk); s.close(); s.quiet = false; s.save();
};

/** Dealer Mode's story. Mistakes cost money rather than chapters, so every step can be picked up again from wherever you wake. `after` is what skipping an act should leave you with. */
export const ACTS = [
  { title: 'Marsh Flowers', about: 'A shop that has been shut since spring, and a telephone.', hour: 19.4, at: 'den', after: (s) => { s.flags.trade = true; s.goods.nightjar = { n: 6, q: 0.6 }; }, steps: [
    go('den', async (s) => {
      s.quiet = true; s.locked = 'Not yet. Answer the telephone.'; await s.whisper('Marsh Flowers. Shut since spring. Somebody still changes the water in the buckets.', 5); s.goal('Answer the telephone', s.inDen(SPOTS.desk)); s.g.audio.chime(); await s.use(SPOTS.desk, 'Answer the telephone', 1.7); s.goal(null);
      await s.lines(O, '“You took your time. Is the roof still on? Good. Don’t sit in the chair, the chair’s only for looking at.”', '“I’m by the sea, with my sister, who snores. I am not coming back. So the shop’s yours, and I’ll tell you what the shop is.”', '“Forty years of flowers paid for the string. What paid for the shop is the pot at the back. We call it nightjar. It opens in the dark and people smoke it for the quiet.”'); const a = await s.say(O, '“You’re making a face. I can hear it.”', ['“You were a dealer?”', '“How much quiet?”']); await s.lines(O, a ? '“Enough to hear yourself. Most people only want the one evening of it.”' : '“I was a florist with regulars.”', '“There are seeds in the drawer. One pot, press it in with your thumb. Go on. I’ll wait.”'); s.close(); s.st.seeds = Math.max(2, s.st.seeds); s.st.flags.quick = true;
    }),
    go('den', async (s) => {
      s.quiet = true; s.locked = 'The plant comes first.'; const pots = () => s.st.pots.some((p) => p.crop); if (!pots()) { s.st.seeds = Math.max(1, s.st.seeds); s.goal('Plant a seed on the bench', s.inDen(SPOTS.pots[0])); await s.until(pots); } s.goal('Water it', s.inDen(SPOTS.pots[0])); await s.until(() => s.st.pots.some((p) => p.crop && p.w > 0.6)); s.goal(null); await s.lines(O, '“Now leave it alone. That’s the whole trick. Water it when it droops, and don’t stand over it like a policeman.”', '“That first one’s from my own drawer, so it’ll be up in a minute. The rest take their time. If you’re bored, there’s a cot.”'); s.close();
      s.goal(() => { const p = s.st.pots.find((q) => q.crop); return p && p.g < 1 ? `Let it grow: ${Math.floor(p.g * 100)}%` : 'Cut the plant'; }, s.inDen(SPOTS.pots[0])); await s.until(() => s.st.raw.n > 0 || s.st.goods.nightjar.n > 0); s.goal(null);
    }),
    go('den', async (s) => {
      s.quiet = true; s.locked = 'Trim it first.'; if (!s.st.goods.nightjar.n) { if (!s.st.raw.n) s.st.raw = { n: 5, q: 0.6 }; s.goal('Trim the leaf at the long table', s.inDen(SPOTS.trim)); await s.until(() => s.st.goods.nightjar.n > 0); } s.goal(null); await s.wait(0.6); await s.lines(O, '“Paper bags. Not plastic. Plastic’s for goldfish.”', s.st.goods.nightjar.q > 0.7 ? '“And they sound neat. I can tell from how you’re breathing.”' : '“They sound crooked. You’ll get better, or you’ll get cheaper.”', '“You can’t sell to a room. So: three names. Write them in the laptop. It’s on the desk. My sister’s boy set it up, and it comes with you.”'); s.close(); s.st.flags.trade = true;
    }),
  ] },

  { title: 'Three Names', about: 'Wren, Mr. Pell, and a tram with nobody driving it.', at: undefined, after: (s) => { for (const id of ['wren', 'pell', 'tamsin']) Object.assign(s.people[id], { known: true, rel: 15 }); s.money += 60; s.seeds += 3; s.rep = 8; }, steps: [
    go(undefined, async (s) => { s.meetAll('wren', 'pell', 'tamsin'); for (const [id, n] of [['wren', 1], ['pell', 2], ['tamsin', 1]]) if (!s.st.people[id].want && !s.st.flags['first_' + id]) s.order(id, 'nightjar', n, false, true); for (const id of ['wren', 'pell', 'tamsin']) s.st.flags['first_' + id] = true; const near = () => ['wren', 'pell', 'tamsin'].filter((id) => s.st.people[id].want).map((id) => s.spot(id))[0]; await s.reach('sold', 4, 'Sell to the names Odile gave you', { get x() { return (near() || s.spot('wren')).x; }, get z() { return (near() || s.spot('wren')).z; }, y: 2.3 }); }),
    go(undefined, async (s) => { await s.wait(2); await s.call(O, '“Well? Did you say hello, or did you just hold it out like a parking ticket?”', '“People pay you for the leaf. They come back for the hello. It’s on the laptop, next to each name, how much they like you. I used to do hearts. You do what you want.”', '“Look behind the third photograph from the left. That’s seed money. That’s a joke. It’s also seeds.”'); s.pay(60, 'from behind a photograph'); s.st.seeds += 3; s.save(); s.goal('Go back and plant something', s.inDen(SPOTS.pots[0])); await s.until(() => s.st.pots.some((p) => p.crop)); s.goal(null); }),
  ] },

  { title: 'A Fifth', about: 'He always knocks. It’s the worst thing about him.', after: (s) => { s.flags.fifth = true; s.rep = 14; s.money += 40; }, steps: [
    go(undefined, async (s) => {
      await inside(s); s.quiet = true; await s.wait(1.2); s.g.audio.door(); await s.whisper('Three knocks. Then the door opens anyway.', 3.4); let p; await s.black(() => { s.put(true); p = visitor(s, 'm4', { dye: new THREE.Color('#d9d2c2') }); }); s.face = p;
      await s.lines(SUN, '“Good evening. I’m so sorry about the hour. I’m Mr. Sunday. I was very fond of your grandmother.”', '“I look after the corners. All of them. People who sell on my corners give me a fifth, and in return nothing happens to them.”'); const a = await s.say(SUN, '“You’ve sold a little already. Four, I think. To three people.”', ['“A fifth of what?”', '“And if I don’t?”']); await s.lines(SUN, a ? '“Then something happens. I’m told it’s usually the hands.”  He says it the way you’d mention rain.' : '“Of all of it. I’m not greedy. I’m consistent.”', '“Two hundred and fifty, to begin. A welcome. I’ll be outside the piano shop when you have it. Don’t get up.”'); s.close(); await s.black(() => s.unvisit()); s.quiet = false;
    }),
    go(undefined, async (s) => { s.goal(() => `Have $250 for Mr. Sunday: $${Math.min(250, s.st.money)}`); await s.until(() => s.st.money >= 250); const at = s.front(-36, -36), p = s.person('m4', at.x, at.z, at.yaw, { dye: new THREE.Color('#d9d2c2') }); s.goal('Take it to Mr. Sunday', { ...at, y: 2.4 }); await s.use(p.pos, 'Pay Mr. Sunday', 2.6); s.goal(null); s.face = p; if (s.st.money < 250) { await s.say(SUN, '“That isn’t two hundred and fifty. I’ll wait. I’m very good at it.”'); s.close(); s.retry(); return s.until(() => false); } s.pay(-250, 'to Mr. Sunday'); p.count = 1; await s.lines(SUN, 'He counts it without looking at it.', '“Thank you. You’d be amazed how many people try to be interesting about this part.”', '“Give her my love, when she rings. Tell her I still have the scissors.”'); s.close(); s.st.flags.fifth = true; s.save(); }),
    go(undefined, async (s) => { await s.wait(1.5); await s.call(O, '“He said what?”', 'It’s the longest you’ve ever heard her not talk.', '“Pay him for now. Never be late, and never be early, early makes him curious. And don’t tell him anything about the old plant.”', ['You', '“What old plant?”'], '“The one under the sheet. Don’t lift the sheet. How’s the weather?”'); }),
  ] },

  { title: 'Porchlights', about: 'Orange, small, and only there if you go at night.', after: (s) => { s.flags.porch = true; s.goods.porch = { n: 6, q: 0.7 }; s.rep = 20; }, steps: [
    go(undefined, async (s) => { await s.call('Tamsin', '“It’s Tamsin, from the tram. Quick, I’m at a red light.”', '“There’s something growing in the park. Little orange caps, all lit up, like somebody left the porch light on. I ate one on my break and the whole number 9 went very, very kind.”', '“They’re only there at night. If you can get me some more, I know four people who’d never ask where from.”'); s.st.flags.porch = true; s.save(); }),
    go(undefined, async (s) => { s.lit = true; if (s.g.env.hour > 6 && s.g.env.hour < 19) { s.goal('Wait for dark, or sleep until evening', s.inDen(SPOTS.cot)); let t = 0; await s.until((dt) => { t += dt; return s.g.env.hour >= 19 || s.g.env.hour < 6 || t > 45; }); } const near = () => s.beds.filter((b) => s.t > b.back).sort((a, b) => Math.hypot(a.x - s.g.focus.x, a.z - s.g.focus.z) - Math.hypot(b.x - s.g.focus.x, b.z - s.g.focus.z))[0] || s.beds[0], got = s.tally('picked'); s.goal(() => `Pick porchlights in the park: ${Math.min(4, got())} of 4`, { get x() { return near().x; }, get z() { return near().z; }, y: 1 }); await s.until(() => got() >= 4); s.goal(null); }),
    go(undefined, async (s) => { s.lit = true; s.quiet = true; s.arm(['bat'], ['pistol', 40]); const f = s.g.focus, at = V(f.x, 0, f.z); if (Math.hypot(at.x, at.z - 50) > 90 || s.g.home.at) { at.set(0, 0, 40); s.goal('Go back to the park', { x: 0, z: 40, y: 2 }); await s.until(() => !s.g.home.at && Math.hypot(s.g.focus.x, s.g.focus.z - 40) < 26); } await s.whisper('Torches, coming through the trees. Somebody else has been eating these.', 3.6); const list = s.squad(at, 4, { arms: ['bat', 'knife', 'bat', 'pistol'], hp: 70, acc: 0.22, r: 15, dye: '#7a4a1a', kinds: ['m5', 'm3', 'g2'] }); s.g.emit('caption', '“That’s our patch. We named them.”', 3000); await beat(s, list, 'See off the pickers', at); s.st.rep += 4; s.save(); }),
    go(undefined, async (s) => { s.lit = true; for (const id of ['tamsin', 'pell']) if (!s.st.flags['caps_' + id]) { s.st.flags['caps_' + id] = true; s.order(id, 'porch', 2, false, true); } const who = () => (s.st.people.tamsin.want ? s.spot('tamsin') : s.spot('pell')); await s.reach('porch', 4, 'Sell porchlights', { get x() { return who().x; }, get z() { return who().z; }, y: 2.3 }); }),
  ] },

  { title: 'Papers', about: 'One bag is one evening. Three rolls is three.', after: (s) => { s.flags.rolls = true; s.goods.nightroll = { n: 6, q: 0.7 }; s.rep = 25; s.money += 40; }, steps: [
    go(undefined, async (s) => { await s.call(O, '“How much are you getting for a bag? Don’t tell me. I’ll only have to sit down.”', '“You’re selling flour to people who want bread. Roll it. One bag, three rolls, and nobody has ever haggled over a thing that’s already the right shape.”', '“There’s a tray in the middle of the long table. My papers are on it. They’re leaf, not paper. It burns slower and it looks expensive.”'); s.st.flags.rolls = true; s.save(); }),
    go(undefined, async (s) => { const got = s.tally('rolled'); s.goal(() => (s.st.goods.nightjar.n || got() ? 'Roll a bag of nightjar at the long table' : 'You need a bag of nightjar to roll'), s.inDen(SPOTS.roll)); await s.until(() => got() >= 3); s.goal(null); await s.lines(O, s.st.goods.nightroll.q > 0.7 ? '“Read me the ends. Tight? Good. My hands were never that good before noon.”' : '“Loose at one end. It’s fine. You’ll sell the first ones to people who love you.”', '“And try one yourself. You can’t describe a thing you’ve only ever counted.”'); s.close(); }),
    go(undefined, async (s) => { const ids = ['pell', 'wren', 'tamsin']; for (const [i, id] of ids.entries()) if (!s.st.flags['rolls_' + id]) { s.st.flags['rolls_' + id] = true; s.order(id, 'nightroll', i ? 1 : 2, false, true); } const left = () => ids.filter((id) => s.st.people[id].want?.hold), T = () => s.spot(left()[0] || 'pell'); s.goal(() => (s.st.goods.nightroll.n ? `Take the rolls round: ${3 - left().length} of 3` : 'Roll some more nightjar'), { get x() { return (s.st.goods.nightroll.n ? T() : s.inDen(SPOTS.roll)).x; }, get z() { return (s.st.goods.nightroll.n ? T() : s.inDen(SPOTS.roll)).z; }, get y() { return s.st.goods.nightroll.n ? 2.3 : s.inDen(SPOTS.roll).y; } }); await s.until(() => !left().length); s.goal(null); await s.call('Mr. Pell', '“I smoked one on the bench outside the hall. I heard the whole second movement, and nobody was playing.”', '“Whatever you charged me, you were wrong. Forty, for the pair. I’ve left the difference with the lady at the kiosk.”'); s.pay(40, 'the difference'); s.st.rep += 3; s.save(); }),
  ] },

  { title: 'The Hearse', about: 'Nadia Quill delivers. Nobody pulls over a hearse.', after: (s) => { s.flags.supply = true; s.flags.names = true; s.up.lamp = 1; while (s.pots.length < 3) s.pots.push({ crop: null, g: 0, w: 0, care: 0 }); s.seeds += 6; s.rep = 30; s.money += 80; }, steps: [
    go(undefined, async (s) => {
      const g = s.g, X = 255.2, Z = 158, c = g.fleet.add('hearse', X, 0.05, Z, 0, 'parked'); g.clearSpot(c); s.ride = c; const at = V(X + 3.4, groundAt(X + 3.4, Z), Z), p = s.person('f5', at.x, at.z, 1.5, { dye: new THREE.Color('#1c1c22') }); await s.call(O, '“You can’t run a shop on two pots. Ring Nadia. No, she won’t answer. Go and stand near her car. It’s the long one.”'); s.goal('Find Nadia Quill', { x: at.x, z: at.z, y: 2.3 }); await s.use(p.pos, 'Talk to Nadia', 2.6); s.goal(null); s.face = p;
      await s.lines(NAD, '“You’re Odile’s. You have the eyebrows.”', '“Soil, seed, lamps, sugar. I move it in the coffin. You know how many times I’ve been stopped? People take their hats off.”'); const a = await s.say(NAD, '“I’ve one problem tonight. That car’s been reported stolen. It isn’t. It’s a disagreement with my brother.”', ['“I’ll drive it.”', '“What’s in the coffin?”']); if (a) await s.say(NAD, '“Your lamps. A third pot. And a hundredweight of the best soil in the city. It’s from a very good neighborhood.”'); await s.say(NAD, '“Get it to your back door before they work out which road you’re on, and it’s all yours.”'); s.close();
    }),
    go(undefined, async (s) => {
      const g = s.g, X = 255.2, Z = 158, D = g.den.door; if (Math.hypot(g.focus.x - X, g.focus.z - Z) > 40) await s.black(() => { g.leaveCar(true); g.goTo(X + 3.4, Z + 1); }); const c = g.fleet.add('hearse', X, 0.05, Z, 0, 'parked'); g.clearSpot(c); s.ride = c; s.goal('Get in the hearse', { x: X, z: Z, y: 2.2 }); await s.until(() => g.car === c); g.sb.police.raise(2.2, 2); s.clock = { left: 170, over: () => g.emit('blackout', () => s.retry('Her brother got to it first. Go again.')) }; s.goal('Drive the hearse to the back room', { x: D.x, z: D.z, y: 2.4 });
      await s.until(() => { if (c.dmg?.dead) { s.clock.over(); return false; } return Math.hypot(c.pos.x - D.x, c.pos.z - D.z) < 17; }); s.clock = null; await s.black(() => { g.leaveCar(true); g.sb.police.clear(); g.fleet.remove(c); s.ride = null; s.put(true); }); s.st.up.lamp = 1; if (s.st.pots.length < 3) s.st.pots.push({ crop: null, g: 0, w: 0, care: 0 }); s.st.seeds += 6; s.st.flags.supply = true; s.st.flags.names = true; s.save(); await s.whisper('Purple lamps. A third pot. Six seeds. The coffin was empty when she took it back, and she seemed disappointed.', 6);
      await s.call(NAD, '“You drive like the bereaved. Good.”', '“From now on you order on the laptop and I leave it by the back door. Cash in the bucket with the lilies.”', '“And there are people out there who don’t know your name yet. Pale marks on your map. Give one of them a taste. Free. It’s the only thing I’ve ever seen work.”');
    }),
    go(undefined, async (s) => { const n = () => Object.entries(s.st.people).filter(([id, q]) => q.known && !['wren', 'pell', 'tamsin'].includes(id)).length, next = () => s.pins().find((p) => p.faint) || s.spot('ozzie'); s.goal(() => `Give a taste to people who don’t know you: ${Math.min(2, n())} of 2`, { get x() { return next().x; }, get z() { return next().z; }, y: 2.3 }); await s.until(() => n() >= 2); s.goal(null); await s.wait(2); }),
  ] },

  { title: 'The 14', about: 'A bus driver without a bus, on a corner that isn’t his.', after: (s) => { s.crew.bus.on = true; s.flags.won0 = true; s.rep = 42; s.money += 100; }, steps: [
    go(undefined, async (s) => { await s.reach('earned', 160, 'Earn money'); await s.wait(1); await s.call('A voice you don’t know', '“Is this the flower people? They call me Bus. I drove the 14 for nineteen years. I know everybody on it.”', '“I want to sell for you. Only I’m on the corner of Moss Street and I asked the wrong lads, and now I’m sort of not allowed to leave.”'); }),
    go(undefined, async (s) => { await corner(s, 0, 'bus', ['“You came. Nobody comes. Do you know how many times I’ve waited for somebody running, and held the doors?”', '“Here’s how it goes. You bring me bags. I sell them. I keep a fifth. A real fifth, not his kind.”', '“I’ll be here every day. I’m very good at being in the same place.”']); }),
    go(undefined, async (s) => { const c = s.g.sb.gangs.crews[0], T = { x: c.x, z: c.z, y: 2.2 }; if (!s.st.flags.fed_bus) { s.goal('Give Bus some bags to sell', T); await s.until(() => s.st.flags.fed_bus); } await s.reach('taken', 25, 'Collect Bus’s first takings, in dollars', T); await s.call(O, '“You’ve an employee. My goodness. Pay him on time and ask about his mother.”', '“But that was one of Mr. Sunday’s corners. You know that. He’ll know it by breakfast.”'); }),
  ] },

  { title: 'Loose Change', about: 'Ten people nobody looks at, who see everything.', after: (s) => { s.flags.street = true; s.feed += 4; s.seeds += 3; s.rep = 48; s.count.street = 3; }, steps: [
    go(undefined, async (s) => { await s.call('Bus', '“Boss, there’s a fella asleep against the wall round from me. Ferris. He wants to know what he can have for what’s in his pocket.”', '“I told him that’s not how prices work. He said that’s exactly how prices work.”', '“You could say no. They’re out there every night, though. They see who goes in where.”'); s.st.flags.street = true; const got = s.tally('street'), near = () => ['ferris', 'nell', 'captain', 'jonah', 'gus'].map((id) => s.street.spot(s.street.who(id))).sort((a, b) => Math.hypot(a.x - s.g.focus.x, a.z - s.g.focus.z) - Math.hypot(b.x - s.g.focus.x, b.z - s.g.focus.z))[0]; s.goal(() => (Object.values(s.st.goods).some((l) => l.n) || got() >= 3 ? `Sell or give something to people sleeping out: ${Math.min(3, got())} of 3` : 'Make something to sell first'), { get x() { return near().x; }, get z() { return near().z; }, y: 2 }); await s.until(() => got() >= 3); s.goal(null); s.save(); }),
    go(undefined, async (s) => {
      const g = s.g, N = s.street.spot(s.street.who('nell')), at = V(N.x + Math.sin(N.ry) * 2.4, 0, N.z + Math.cos(N.ry) * 2.4); s.quiet = true; s.arm(['bat'], ['pistol', 40]); await s.wait(1.4); await s.call('Moth Eddie', '“It’s Eddie. I borrowed a phone. Don’t ask from who.”', '“There’s men in grey jackets going round with a cart. They’re tidying. That’s the word they’re using. Everybody’s blankets, straight in the cart.”', '“They’re at Nell’s now. She’s ninety pounds and she’s got a spoon.”'); s.goal('Get to Old Nell', { x: at.x, z: at.z, y: 2.2 }); await s.until(() => !g.home.at && Math.hypot(g.focus.x - at.x, g.focus.z - at.z) < 26);
      for (let w = 0; w < 2; w++) { const men = s.squad(at, 4 + w, { kinds: ['m2', 'm5', 's1'], dye: '#6a6e72', arms: w ? ['bat', 'pistol', 'bat', 'knife', 'pistol'] : ['bat', 'bat', 'knife', 'bat'], hp: 75 + w * 10, acc: 0.2, r: 8 + w * 5 }); g.emit('caption', w ? 'The ones with the cart have come back for it.' : '“Mr. Sunday likes his pavements clear.”', 3200); await beat(s, men, w ? 'The rest of the grey jackets' : 'Stop the grey jackets', at); await s.wait(0.8); }
      s.st.rep += 4; s.save();
    }),
    go(undefined, async (s) => { const N = s.street.spot(s.street.who('nell')), at = V(N.x + Math.sin(N.ry) * 0.8, groundAt(N.x, N.z), N.z + Math.cos(N.ry) * 0.8); s.quiet = true; s.goal('Talk to Old Nell', { x: at.x, z: at.z, y: 2 }); await s.use(at, 'Talk to Old Nell', 2.8); s.goal(null); s.face = s.street.here.nell || null; await s.lines('Old Nell', '“Sit down, you’re making the place look official.”', '“Odile brought me soup in this. Every Thursday, eleven years. I kept the jar. I’ve been keeping things in it.”', '“Food for your plants. It’s mostly eggshell and spite. And three seeds that fell out of her coat.”', '“That boy with the scissors used to come with her. Emmett. He never could look at us. Some people think it’s catching.”'); s.close(); s.st.feed += 4; s.st.seeds += 3; for (const id of ['nell', 'moth', 'ferris']) s.st.drift[id].rel = Math.max(40, s.st.drift[id].rel); s.g.emit('toast', '4 scoops of plant food, 3 seeds'); s.save(); }),
  ] },

  { title: 'Hush', about: 'Odile’s recipe, and the machine that used to make mints.', after: (s) => { s.up.press = 1; s.sugar += 2; s.goods.hush = { n: 6, q: 0.7 }; s.rep = 55; }, steps: [
    go(undefined, async (s) => { await s.call(O, '“Not everybody smokes. Half my best customers were choirs. For them I made Hush.”', '“It’s a boiled sweet. Sugar, color, and a syrup of the leaf. Out in the dark behind the long table there’s a candy press. It made mints for a hotel. The hotel is gone. The mints were terrible.”', '“It’s seized. Nadia’s cousin will want a hundred and twenty for the part.”'); s.goal(() => `Have $120 for the press: $${Math.min(120, s.st.money)}`); await s.until(() => s.st.money >= 120); await inside(s); s.goal('Fix the candy press', s.inDen(SPOTS.press)); await s.use(V(SPOTS.press.x - 1.1, SPOTS.press.y - 0.946, SPOTS.press.z), 'Fit the new part. $120', 1.4); s.pay(-120, 'for the part'); s.st.up.press = 1; s.st.sugar += 2; s.g.audio.gunClick('ready'); s.g.sb.sparkle(V(SPOTS.press.x, SPOTS.press.y + 0.3, SPOTS.press.z), 22); s.goal(null); s.save(); await s.whisper('It wakes up smelling of mint.', 3.4); }),
    go(undefined, async (s) => { if (s.st.up.press && !s.st.sugar) s.st.sugar = 1; const got = s.tally('hush'); s.goal(() => (s.st.goods.nightjar.n < 2 ? 'You need two bags of nightjar for a pan' : 'Press a pan of Hush'), s.inDen(SPOTS.press)); await s.until(() => got() >= 8); s.goal(null); await s.lines(O, '“Read me one. What color did you do? No, don’t tell me. It’s pink. It’s always pink the first time.”'); s.close(); }),
    go(undefined, async (s) => { s.meetAll('bea', 'mina'); for (const id of ['bea', 'mina']) if (!s.st.flags['tin_' + id]) { s.st.flags['tin_' + id] = true; s.order(id, 'hush', 2, false, true); } await s.call('Bea', '“I judge cakes. I’ve had sugar from forty countries and I haven’t slept since the regional finals. Odile used to send me a tin.”', '“There’s a woman at the pool who needs one too. She talks to the water. I don’t think it’s talking back.”'); const T = () => (s.st.people.bea.want?.hold ? s.spot('bea') : s.st.people.mina.want?.hold ? s.spot('mina') : s.spot('bea')); await s.until(() => { s.aim || s.goal(() => { const n = ['bea', 'mina'].filter((id) => s.st.people[id].want?.hold).length; return `Take Hush to Bea and Mina: ${2 - n} of 2`; }, { get x() { return T().x; }, get z() { return T().z; }, y: 2.3 }); return !s.st.people.bea.want?.hold && !s.st.people.mina.want?.hold; }); s.goal(null); }),
  ] },

  { title: 'Somebody Who Can’t Sleep', about: 'He’s a policeman. He’s also very tired.', after: (s) => { s.flags.dell = true; s.rep = 64; s.money += 150; }, steps: [
    go(undefined, async (s) => {
      await inside(s); s.quiet = true; await s.wait(1); await s.whisper('Somebody is standing outside the door, not knocking.', 3.6); let p; await s.black(() => { s.put(true); p = visitor(s, 's1', { dye: new THREE.Color('#2c3444') }); }); s.face = p; await s.lines(DELL, '“Dell. Inspector. I’m not here.”', '“I’ve been awake nineteen days. I found one of your sweets in an evidence bag. I ate the evidence.”', '“I slept for eleven hours. I dreamed about a lake. I don’t know any lakes.”');
      const a = await s.say(DELL, '“I could close this place with a phone call. I would rather have six more.”', ['Sell to him', 'Show him the door']); if (!a) { const k = s.st.goods.hush.n >= 6 ? 'hush' : 'nightjar', n = Math.min(6, s.st.goods[k].n); s.st.goods[k].n -= n; if (n) s.pay(n * 30, 'from an inspector'); await s.lines(DELL, n ? '“This is more than I make in a day. That’s a joke. It’s quite close, though.”' : '“You’re out? Then I’ll come back. I’ve nothing but time.”'); s.st.flags.dell = 1; } else { await s.lines(DELL, '“That’s fair. That’s what I’d do.”  He doesn’t move. “I’m going to help you anyway. Then you’ll owe me, and I’ll sleep.”'); s.st.flags.dell = 2; }
      await s.lines(DELL, '“Sunday has a friend at the lock-up in the yards. There’s a crate there with your grandmother’s name on it. From before I was born.”', '“I’d want to know what was in that, if I were you. The lads guarding it can’t aim.”'); s.close(); await s.black(() => s.unvisit()); s.save();
    }),
    go(undefined, async (s) => { s.quiet = true; const X = -336.9, Z = 236.9, y = groundAt(X, Z); s.arm(['pistol', 60], ['smg', 180]); const G = new Geo(); G.set({ color: '#7a5a36', layer: L.wood, rough: 0.8 }).box(0, 0, 0, 1.1, 0.7, 0.75, { faces: 'nsewtb' }); G.set({ color: '#c9a040', metal: 0.7, rough: 0.4 }).box(0, 0.12, 0, 1.13, 0.05, 0.78, { faces: 'nsewtb' }).box(0, 0.52, 0, 1.13, 0.05, 0.78, { faces: 'nsewtb' }); prop(s, G, X, y, Z); s.goal('Find the lock-up in the yards', { x: X, z: Z, y: 2.4 }); await s.until(() => !s.g.home.at && Math.hypot(s.g.focus.x - X, s.g.focus.z - Z) < 40); const men = s.squad(V(X, 0, Z), 6, { kinds: ['s1', 'm2', 'm5'], dye: '#3a4a6a', arms: ['pistol', 'bat', 'smg', 'pistol', 'bat', 'shotgun'], r: 6, acc: 0.24 }); await beat(s, men, 'Deal with the lock-up’s friends', { x: X, z: Z }); s.goal('Open the crate', { x: X, z: Z, y: 1.4 }); await s.use(V(X, y, Z), 'Open the crate', 2.4); s.goal(null); await s.lines('The crate', 'A pair of long black scissors, wrapped in a tea towel. A photograph: Odile, young, and a boy of about fifteen holding a cutting in a jam jar.', 'On the back, in her writing: Emmett, first week. Good hands. Don’t let him near the sheet.'); s.close(); s.st.flags.photo = true; s.st.rep += 6; s.save(); }),
  ] },

  { title: 'Broken Glass', about: 'The door is open. You didn’t leave it open.', after: (s) => { s.rep = 74; s.seeds += 4; }, steps: [
    go(undefined, async (s) => { await s.reach('sold', 8, 'Keep the business going. Sell'); await s.call('Bus', '“Boss? I’m looking at your shop. From the bus shelter. There’s a lot of people in it and none of them are buying flowers.”'); }),
    go(undefined, async (s) => {
      s.quiet = true; s.arm(['pistol', 60], ['shotgun', 32]); const g = s.g, D = g.den.door; if (g.home.at === 'den') await s.black(() => { s.put(false); g.goTo(D.x + 14, D.z + 30); }); s.goal('Get back to the shop', { x: D.x, z: D.z, y: 2.4 }); await s.until(() => !g.home.at && Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 34); const at = V(D.x + 5, 0, D.z); for (let w = 0; w < 2; w++) { const men = s.squad(at, 5 + w, { dye: '#96302c', r: 6 + w * 5, hp: 90 + w * 15, arms: w ? ['smg', 'pistol', 'machete', 'shotgun', 'pistol', 'bat'] : ['bat', 'pistol', 'bat', 'knife', 'pistol'] }); g.emit('caption', w ? 'A second car. Same coats.' : '“Mr. Sunday says you’re late.”  You aren’t.', 3200); await beat(s, men, w ? 'The rest of them' : 'Clear them out of the shop', at); await s.wait(1); }
      s.goal('See what’s left', s.inDen(SPOTS.enter)); await s.until(() => g.home.at === 'den'); s.goal(null); if (!s.st.flags.smashed) { s.st.flags.smashed = true; for (const p of s.st.pots) if (p.crop && p.crop !== 'old') p.g = Math.min(p.g, 0.35); s.st.seeds += 4; s.save(); } await s.whisper('Soil everywhere. They cut what they could reach. The thing under the sheet hasn’t been touched. They walked around it.', 6.5);
    }),
    go(undefined, async (s) => { await s.call(O, '“Is it standing? Is the sheet on?”', '“Good. Then they were told not to. He’s still afraid of it.”', ['You', '“Who’s Emmett?”'], 'The line hums. Somebody is snoring, a long way off.', '“He was my stall boy. He swept up. I’ll tell you when I can see your face.”', '“First, take his corners. All of them. A man like that isn’t a person, he’s a route. Break the route.”'); }),
  ] },

  { title: 'Nine Lanterns', about: 'The second corner. They have better shoes.', after: (s) => { s.crew.cricket.on = true; s.flags.won1 = true; s.rep = 86; s.money += 120; }, steps: [
    go(undefined, async (s) => { await corner(s, 1, 'cricket', ['“You’re the one! I sold umbrellas on this corner in a drought. Forty in a day. You know what they said about it? Nothing. They were too busy holding umbrellas.”', '“I keep a quarter. I’m worth a third.”']); await s.wait(1); }),
    go(undefined, async (s) => { await s.reach('earned', 420, 'Earn money, from both corners and your own two feet'); await s.call(SUN, '“I had a fifth. Now I have rather less than a fifth. I’ve been trying to work out what to call it.”', '“I’d like us to meet somewhere quiet. No? No. Well. I’ve sent a car.”'); }),
  ] },

  { title: 'Copycat', about: 'Somebody is selling lettuce with your moth on it.', after: (s) => { s.rep = 90; s.money += 90; }, steps: [
    go(undefined, async (s) => { await s.reach('sold', 5, 'Keep the business going. Sell'); await s.call('Cricket', '“Boss, are you selling something called Dayjar?”', '“Because somebody is. Yellow bags. Your moth, only it’s smiling. I bought one. It’s lettuce. It’s been painted.”', '“People are taking it back to *me*. A man threw a salad at me. I want it to stop.”'); const p = s.st.people; for (const id in p) if (p[id].known) p[id].rel = Math.max(0, p[id].rel - 4); s.save(); }),
    go(undefined, async (s) => {
      const g = s.g, X = 144.8, Z = -60; s.quiet = true; s.arm(['pistol', 60], ['molotov']); if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 50) await s.black(() => { g.leaveCar(true); g.goTo(X - 3.5, Z + 1); g.env.hour = 21.5; }); const c = g.fleet.add('bike', X, 0.05, Z, 0, 'parked'); c.tint.set('#24483c'); g.clearSpot(c); s.ride = c; await s.whisper('Cricket’s bike. Three stalls, all over town, and they close when the paint dries.', 4.4);
      const spots = [[36, -36], [-64, 136], [164, 164]].map(([x, z]) => s.front(x, z)), heap = () => { const G = new Geo(); G.set({ color: '#7a5a36', layer: L.wood, rough: 0.9 }).box(0, 0, 0, 1.5, 0.75, 0.7, { faces: 'nsewt' }); G.set({ color: '#e8c83a', layer: L.plaster, rough: 0.9 }).box(0, 0.75, 0, 1.6, 0.03, 0.8, { faces: 'nsewt' }); for (let k = 0; k < 14; k++) G.set({ color: k % 3 ? '#e8c83a' : '#7fbf4a', layer: L.plaster, rough: 0.95 }).box(-0.62 + (k % 7) * 0.2, 0.78 + Math.floor(k / 7) * 0.13, (k % 2) * 0.2 - 0.12, 0.13, 0.14, 0.1, { faces: 'nsewt', rot: Math.sin(k * 9) * 0.4 }); for (const m of [-1, 1]) G.set({ color: '#5a4636', layer: L.wood }).tube([m * 0.72, 0, 0.3], [m * 0.72, 2.1, 0.3], 0.03, 0.03, 7); G.set({ color: '#e8c83a', layer: L.plaster, rough: 0.9 }).box(0, 1.75, 0.3, 1.5, 0.36, 0.03, { faces: 'nsew' }); return G; };
      const S = spots.map((q) => ({ ...q, m: prop(s, heap(), q.x, groundAt(q.x, q.z), q.z), lit: false })); for (const q of S) q.m.rotation.y = q.yaw; const next = () => S.filter((q) => !q.lit).sort((a, b) => Math.hypot(a.x - g.focus.x, a.z - g.focus.z) - Math.hypot(b.x - g.focus.x, b.z - g.focus.z))[0] || S[0]; s.clock = { left: 230, over: () => g.emit('blackout', () => s.retry('They packed up and moved. Go again.')) };
      s.goal(() => `Burn the lettuce: ${S.filter((q) => q.lit).length} of 3`, { get x() { return next().x; }, get z() { return next().z; }, y: 2.6 }); for (let k = 0; k < 3; k++) { const uses = S.filter((q) => !q.lit).map((q) => ({ at: V(q.x, groundAt(q.x, q.z), q.z), r: 3, text: 'Set light to it', q })); let hit = null; for (const u of uses) { u.go = () => { hit = u.q; }; s.uses.push(u); } await s.until(() => hit); s.uses = []; hit.lit = true; g.sb.ignite(V(hit.x, groundAt(hit.x, hit.z), hit.z), 1.2); g.audio.whoosh(); g.emit('caption', ['It smells of salad dressing.', 'The moth stops smiling.', 'Somewhere, a man in a yellow coat puts down his fork.'][k], 3000); if (k === 1) g.sb.police.raise(1.2, 1); } s.clock = null; s.goal(null); s.save();
      const f = V(g.focus.x, 0, g.focus.z); await s.wait(1.2); g.emit('caption', '“THAT WAS ORGANIC,” says somebody very large.', 3400); const men = s.squad(f, 5, { dye: '#e8c83a', arms: ['bat', 'pistol', 'machete', 'smg', 'pistol'], r: 13, hp: 85, acc: 0.24 }); await beat(s, men, 'The Dayjar company', f); s.pay(90, 'from a yellow bag'); s.st.rep += 6; s.save();
    }),
    go(undefined, async (s) => { await s.wait(1); await s.call('Cricket', '“A woman just apologized to me. For the salad.”', '“She said she should have known. She said yours never smiled.”'); const p = s.st.people; for (const id in p) if (p[id].known) p[id].rel = Math.min(100, p[id].rel + 10); s.save(); }),
  ] },

  { title: 'He’s Sent a Car', about: 'Several, in fact.', after: (s) => { s.rep = 94; }, steps: [
    go(undefined, async (s) => {
      s.quiet = true; s.arm(['pistol', 60], ['smg', 240]); const g = s.g, D = g.den.door, X = 144.8, Z = 210; if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 60) await s.black(() => { g.leaveCar(true); g.goTo(X - 4.5, Z + 2); g.env.hour = 22.4; }); const c = g.fleet.add('muscle', X, 0.05, Z, 0, 'parked'); c.tint.set('#24483c'); g.clearSpot(c); s.ride = c; s.goal('Get in your car', { x: X, z: Z, y: 2.2 }); await s.until(() => g.car === c); g.emit('caption', 'Headlights come on behind you. Then more headlights.', 3600); const over = () => g.emit('blackout', () => s.retry('They caught up. Go again.')); s.clock = { left: 100, over };
      const stops = [[50, 150], [-50, 50], [-150, -50]].map(([x, z]) => ({ x, z, done: false })); s.goal('Get home. Don’t stop for the men in the road', { x: D.x, z: D.z, y: 2.4 }); let men = []; await s.until(() => { for (const q of stops) if (!q.done && Math.hypot(g.focus.x - q.x, g.focus.z - q.z) < 70) { q.done = true; men = men.concat(s.squad(V(q.x, 0, q.z), 3, { r: 5, dye: '#1c1c22', arms: ['smg', 'pistol', 'shotgun'], acc: 0.2, hp: 80 })); } if (c.dmg?.dead) { s.clock.over(); return false; } return Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 20; }); s.clock = null; g.leaveCar(true); g.sb.combat.clear('double'); const last = s.squad(V(D.x + 5, 0, D.z), 4, { r: 9, dye: '#1c1c22', arms: ['pistol', 'smg', 'bat', 'pistol'] }); await beat(s, last, 'They followed you home', D); s.save();
    }),
    go(undefined, async (s) => { await s.wait(1); await s.call(DELL, s.st.flags.dell === 2 ? '“You never sold me anything, so I’m not repaying anything. I’m just talking.”' : '“I heard a noise in the district I’m not in.”', '“Harbor Kings have a van. White. It’s got everything Sunday has taken from people this month, by weight. It never leaves the harbor side.”', '“I’m going to be looking the other way tomorrow. It’s where the lake is.”'); }),
  ] },

  { title: 'By Weight', about: 'One white van, everybody’s fifth.', after: (s) => { s.crew.coat.on = true; s.flags.won2 = true; s.goods.nightjar.n += 10; s.goods.nightjar.q ||= 0.7; s.rep = 108; s.money += 260; }, steps: [
    go(undefined, async (s) => { await corner(s, 2, 'coat', ['“I’m cold,” says Two-Coat. “I’m always cold. I’ve got two coats on.”', '“Kings never paid me. Three winters. I keep three in ten and I don’t get searched. Nobody wants to. They say it’s like opening a cupboard.”', '“Van’s round the side. Keys are in it. Who’d steal from him?”']); }),
    go(undefined, async (s) => {
      const g = s.g, k = g.sb.gangs.crews[2], X = k.x < 300 ? 255.2 : 344.8, Z = k.z, D = g.den.door; if (g.home.at || Math.hypot(g.focus.x - X, g.focus.z - Z) > 70) await s.black(() => { g.leaveCar(true); g.goTo(X + (k.x < 300 ? 4 : -4), Z + 3); }); const c = g.fleet.add('van', X, 0.05, Z, 0, 'parked'); c.tint.set('#f2f0ea'); g.clearSpot(c); s.ride = c; s.goal('Take the white van', { x: X, z: Z, y: 2.4 }); await s.until(() => g.car === c); g.sb.police.raise(3.2, 3); s.clock = { left: 210, over: () => g.emit('blackout', () => s.retry('You lost the van. Go again.')) }; s.goal('Bring the van home', { x: D.x, z: D.z, y: 2.4 }); await s.until(() => { if (c.dmg?.dead) { s.clock.over(); return false; } return Math.hypot(c.pos.x - D.x, c.pos.z - D.z) < 18; }); s.clock = null; await s.black(() => { g.leaveCar(true); g.sb.police.clear(); g.fleet.remove(c); s.ride = null; s.put(true); }); s.st.goods.nightjar = { n: s.st.goods.nightjar.n + 14, q: Math.max(0.6, s.st.goods.nightjar.q) }; s.pay(240, 'under the spare wheel'); s.st.rep += 8; s.save(); await s.whisper('Fourteen bags with other people’s handwriting on them. You keep the bags. You write down the names.', 6);
    }),
  ] },

  { title: 'Lights Out', about: 'He can’t find the plants, so he’s turned off the night.', after: (s) => { s.up.lamp = 1; s.rep = 114; }, steps: [
    go(undefined, async (s) => { await inside(s); s.quiet = true; await s.wait(1.6); s.out = true; s.g.audio.boom(60); await s.whisper('Everything stops humming at once.', 3.4); await s.call(DELL, '“I’m looking at a map of the district. One street is dark. Guess whose.”', '“There’s a switch-house in the yards. Four men and a fuse board. Your lamps have maybe ten minutes in them before the leaf starts to turn.”', '“Somebody wrote the order on the back of my hand. I don’t remember it happening. It says: *green sings, blue lies, red waits.*”'); }),
    go(undefined, async (s) => {
      const g = s.g, X = -363, Z = 163, y = groundAt(X, Z); s.out = true; s.quiet = true; s.arm(['pistol', 60], ['smg', 240], ['shotgun', 24]); const board = [['#3dff8a', 'green'], ['#ff4d55', 'red'], ['#4fa8ff', 'blue']].map(([c, n], i) => { const G = new Geo(); G.set({ color: '#4a5256', layer: L.metal, metal: 0.4, rough: 0.5 }).box(0, 0, 0, 0.8, 1.9, 0.5, { faces: 'nsewt' }); G.set({ color: '#1b1e21', rough: 0.5 }).box(0, 0.7, 0.26, 0.5, 0.8, 0.03, { faces: 'nsewt' }); G.set({ color: c, glow: 1.4 }).sphere(0, 1.7, 0.27, 0.07, 12); G.set({ color: '#c9a040', metal: 0.6, rough: 0.3 }).tube([0, 0.95, 0.3], [0, 1.3, 0.42], 0.03, 0.045, 9); const m = prop(s, G, X + (i - 1) * 1.7, y, Z); return { n, m, x: X + (i - 1) * 1.7 }; });
      s.clock = { left: 300, over: () => g.emit('blackout', () => s.retry('The leaf turned. Go again, faster.')) }; s.goal('Find the switch-house in the yards', { x: X, z: Z, y: 2.6 }); await s.until(() => !g.home.at && Math.hypot(g.focus.x - X, g.focus.z - Z) < 40); const men = s.squad(V(X, 0, Z + 3), 6, { dye: '#6a6e72', arms: ['smg', 'pistol', 'shotgun', 'bat', 'pistol', 'smg'], r: 6, acc: 0.24, hp: 90 }); await beat(s, men, 'Deal with the men at the switch-house', { x: X, z: Z });
      const order = ['green', 'red', 'blue']; let n = 0; s.goal(() => `Throw the switches in the right order: ${n} of 3`, { x: X, z: Z + 1, y: 2.6 }); g.emit('caption', 'Green sings. Red waits. Blue lies, so blue goes last.', 6000); while (n < 3) { let hit = null; for (const b of board) s.uses.push({ at: V(b.x, y, Z + 0.7), r: 0.95, text: `Throw the ${b.n} switch`, go: () => { hit = b; } }); await s.until(() => hit); s.uses = []; if (hit.n === order[n]) { n++; g.audio.gunClick('ready'); g.audio.tone('steps', 300 + n * 160, 0.3, 0.3, { to: 420 + n * 200 }); g.sb.sparkle(V(hit.x, y + 1.6, Z + 0.4), 14); } else { n = 0; g.sb.hurt(12); g.shake = 0.8; g.audio.boom(200); g.emit('caption', 'It bites. All three handles drop.', 2600); } await s.wait(0.5); }
      s.clock = null; s.out = false; s.goal(null); g.audio.boom(50); await s.whisper('Far off, one street at a time, the windows come back.', 4); s.st.rep += 6; s.save();
    }),
    go(undefined, async (s) => { const g = s.g, D = g.den.door; s.quiet = true; s.arm(['pistol', 60], ['smg', 200]); await s.call('Bus', '“Boss, the lights are on, so now they can see the door. They’re coming to the door.”'); s.goal('Hold the shop', { x: D.x, z: D.z, y: 2.4 }); if (g.home.at === 'den') s.goal('Go outside and hold the shop', { x: SPOTS.out.x, z: SPOTS.out.z, y: SPOTS.out.y + 1 }); await s.until(() => !g.home.at && Math.hypot(g.focus.x - D.x, g.focus.z - D.z) < 34); const men = s.squad(V(D.x + 5, 0, D.z), 7, { dye: '#6a6e72', r: 11, hp: 95, acc: 0.26, arms: ['smg', 'pistol', 'shotgun', 'bat', 'pistol', 'machete', 'smg'] }); await beat(s, men, 'Hold the shop', D); s.pay(80, 'out of grey pockets'); await s.call(O, '“You got the lamps back on? By yourself?”', 'She doesn’t say anything for a while. Somebody has stopped snoring.', '“Right,” says Odile. “Right. What time’s the first train.”'); s.save(); }),
  ] },

  { title: 'Under the Sheet', about: 'She came on the early train, with one bag.', after: (s) => { s.flags.oldlady = true; s.flags.cuttings = 0; s.up.blades = 1; s.goods.nightjar.n += 6; s.goods.nightjar.q = 0.85; s.rep = 120; }, steps: [
    go(undefined, async (s) => {
      await inside(s); s.quiet = true; await s.wait(0.8); let p; await s.black(() => { s.g.env.hour = 5.6; s.put(true); p = visitor(s, 'f4', { h: 0.94, gear: ['glasses', 'scarf'], tint: '#7a5a9a', dye: new THREE.Color('#6a4a7a'), dx: 1.6, dz: -1.2 }); }); s.face = p; await s.lines(O, 'She’s smaller than her voice.', '“You sat in the chair. I can tell. It doesn’t matter.”', '“He was fifteen. Emmett Sunday. He swept up and he had good hands, and he watched. One night he took a cutting from the old plant, and he took my scissors to do it.”');
      const a = await s.say(O, '“It never took. It grows for him, but it doesn’t open. So he can’t make the quiet. He can only charge for it.”', ['“Why didn’t you stop him?”', '“He’s been taxing his own mistake.”']); await s.lines(O, a ? '“Forty years. A fifth of everything, because of one bad cutting.”  She almost laughs.' : '“I was embarrassed. You’d be surprised what that costs.”', '“Go on, then. Lift the sheet.”'); s.close(); s.goal('Lift the sheet', { ...SPOTS.old, y: SPOTS.old.y + 1.2 }); await s.use(SPOTS.old, 'Lift the sheet', 2.3); s.goal(null); s.st.flags.oldlady = true; s.st.flags.cuttings = Math.max(1, s.st.flags.cuttings || 0); s.g.audio.whoosh(); s.g.sb.sparkle(V(SPOTS.old.x, SPOTS.old.y + 1.2, SPOTS.old.z), 50); s.save(); s.face = p; await s.lines(O, 'It’s taller than you. Every flower on it is open. The room goes so quiet you can hear the street stop.', '“We call her the Old Lady. She was old when I got her. Take one cutting. With my scissors, please, now that you’ve got them back.”'); s.st.up.blades = 1; s.close();
    }),
    go(undefined, async (s) => { s.quiet = false; if (!s.st.pots.some((p) => p.crop === 'old')) { if (!(s.st.flags.cuttings > 0) && !s.st.flags.oldcut) s.st.flags.cuttings = 1; if (s.st.flags.cuttings > 0) { s.goal(() => (s.st.pots.every((p) => p.crop) ? 'Free up a pot' : 'Plant the Old Lady’s cutting'), s.inDen(SPOTS.pots[0])); await s.until(() => s.st.pots.some((p) => p.crop === 'old')); } } s.goal(() => { const p = s.st.pots.find((q) => q.crop === 'old'); return p ? (p.g < 1 ? `Look after the cutting: ${Math.floor(p.g * 100)}%` : 'Cut it') : 'Trim it'; }, s.inDen(SPOTS.pots[0])); await s.until(() => { if (!s.st.pots.some((p) => p.crop === 'old')) s.st.flags.oldcut = true; return s.st.flags.oldcut; }); s.goal(null); await s.wait(1); await s.lines(O, '“It took,” she says, and sits down in the chair. “Forty years, and it took.”', '“I’m staying at the hotel. Not that hotel. There’s one corner left, and it’s The Violets. After that he’ll have to come out and speak to you himself.”'); s.close(); }),
  ] },

  { title: 'The Last Corner', about: 'The Violets, and a dancing teacher.', after: (s) => { s.crew.pilar.on = true; s.flags.won3 = true; s.rep = 138; s.money += 200; }, steps: [
    go(undefined, async (s) => { await corner(s, 3, 'pilar', ['“Stand up straight,” says Miss Pilar. “Better. I taught The Violets to waltz. They were better at this.”', '“I’ll keep a quarter, and I’ll be paid on Fridays. I’ve heard a great deal about Sundays.”']); }),
    go(undefined, async (s) => { const fed = () => CREW.filter((c) => Object.values(s.st.crew[c.id].stock).some((l) => l.n) || s.st.flags['fed_' + c.id]).length, next = () => { const c = CREW.find((q) => !s.st.flags['fed_' + q.id]) || CREW[0], k = s.g.sb.gangs.crews[c.gang]; return k; }; s.goal(() => (s.wares.every((w) => !s.st.goods[w].n) ? 'Make more to sell' : `Stock all four corners: ${fed()} of 4`), { get x() { return next().x; }, get z() { return next().z; }, y: 2.3 }); await s.until(() => fed() >= 4); s.goal(null); await s.wait(2); await s.whisper('For one evening nobody in the city pays anybody a fifth of anything.', 5); await s.call(SUN, '“I had a very nice route.”', '“You’ve met the plant. I can hear it in the line. She’s behind you, isn’t she? She used to do that to me when I swept.”', '“I have a glasshouse at Sallow Farms. I’d like you to see it. Bring her scissors.”'); }),
  ] },

  { title: 'The Glasshouse', about: 'Four hundred plants, and not one of them open.', hour: 23, after: (s) => { s.rep = 160; }, steps: [
    go(undefined, async (s) => {
      s.quiet = true; const g = s.g, X = 27, Z = 712, y = groundAt(X, Z); s.arm(['smg', 300], ['shotgun', 48], ['pistol', 80]); g.env.hour = 23; s.goal('Drive out to Sallow Farms', { x: X, z: Z, y: 3 }); const G = new Geo(), fr = { color: '#dfe6e2', metal: 0.5, rough: 0.35 }; for (let k = 0; k <= 6; k++) for (const q of [-1, 1]) { G.set(fr).tube([q * 5, 0, -9 + k * 3], [q * 5, 3, -9 + k * 3], 0.05, 0.05, 6).tube([q * 5, 3, -9 + k * 3], [0, 5, -9 + k * 3], 0.05, 0.05, 6); if (k < 6) G.tube([q * 5, 3, -9 + k * 3], [q * 5, 3, -6 + k * 3], 0.04, 0.04, 6).tube([q * 5, 1.5, -9 + k * 3], [q * 5, 1.5, -6 + k * 3], 0.03, 0.03, 6); } G.tube([0, 5, -9], [0, 5, 9], 0.05, 0.05, 6); for (let r = 0; r < 4; r++) for (let k = 0; k < 14; k++) { const x = -3.6 + r * 2.4, z = -8 + k * 1.2; G.set({ color: '#a05a3a', rough: 0.9 }).tube([x, 0, z], [x, 0.24, z], 0.1, 0.15, 9); for (let q = 0; q < 6; q++) { const a = q * 1.05 + k; G.set({ color: '#2a3a2c', rough: 0.8 }).tube([x, 0.24, z], [x + Math.cos(a) * 0.22, 0.75 + (q % 3) * 0.18, z + Math.sin(a) * 0.22], 0.012, 0.045, 4); } } for (let k = 0; k < 4; k++) G.set({ color: '#c08aff', glow: 1.4 }).box(-3.6 + k * 2.4, 2.7, 0, 0.2, 0.06, 16, { faces: 'nsewtb' }); prop(s, G, X, y, Z);
      await s.until(() => !g.home.at && Math.hypot(g.focus.x - X, g.focus.z - Z) < 46); s.home.lamp = { x: X, y: 4, z: Z, color: '#c08aff', power: 90 }; const at = V(39, 0, Z + 8); const w1 = s.squad(at, 6, { dye: '#d9d2c2', kinds: ['m4', 'g1', 'm2'], arms: ['pistol', 'smg', 'bat', 'shotgun', 'pistol', 'smg'], r: 4 }); g.emit('caption', '“They’re only here for the deposit,” he calls from inside. “Do be quick.”', 3800); await beat(s, w1, 'His people', at); await s.wait(1.5);
      const HP = 1500, b = g.sb.combat.add('m4', 38, Z + 3, { team: 'double', weapon: 'revolver', dye: '#f2ecdc', hp: HP, acc: 0.44 }); b.h = 1.06; b.mind.mad = b.mind.out = true; s.boss = { name: SUN, hp: () => b.hp / HP }; let call = 7, said = 0; const L0 = ['“I only ever wanted it to open.”', '“You’re holding them wrong. She never let me hold them.”', '“A fifth! It’s such a small number!”', '“Do you know what it’s like, growing something that hates you?”']; s.goal('End it with Mr. Sunday', { get x() { return b.pos.x; }, get z() { return b.pos.z; }, y: 2.8 }); const shots = barrage(s); let bolt = 4;
      await s.until((dt) => { call -= dt; bolt -= dt; if (b.hp > 0 && bolt < 0) { bolt = 3.2; shots.fire(V(b.pos.x, 1.7, b.pos.z), { n: 3, speed: 12, r: 0.2, spread: 0.24, dmg: 8 }); } shots.step(dt); if (call < 0 && b.hp > 0) { call = 14; g.emit('caption', L0[said++ % 4], 3200); s.squad(V(b.pos.x, 0, b.pos.z), 2, { r: 9, dye: '#d9d2c2', arms: ['bat', 'pistol'], hp: 70, acc: 0.26 }); } const v = g.sb.guns.inv; if (!v.ammo.smg && !v.mag.smg) v.ammo.smg = 120; return b.hp <= 0; }); shots.end(); s.boss = null; s.goal(null); g.sb.combat.clear('double'); s.st.flags.glass = true; s.save(); await s.wait(2);
    }),
    go(undefined, async (s) => {
      const g = s.g, X = 27, Z = 712; s.quiet = true; if (Math.hypot(g.focus.x - X, g.focus.z - Z) > 60 || g.home.at) await s.black(() => { g.leaveCar(true); g.goTo(38, Z + 5); }); const p = s.person('m4', X, Z + 9.6, Math.PI, { dye: new THREE.Color('#f2ecdc'), sit: 1, seat: [0, 0.2, 0], still: true }); s.goal('Talk to him', { x: X, z: Z + 9.6, y: 1.8 }); await s.use(p.pos, 'Talk to Mr. Sunday', 3); s.goal(null); s.face = p; await s.lines(SUN, 'He’s sitting in the doorway of the glasshouse with his hands in his lap. They’re good hands. You can see that.', '“Four hundred. I water them myself. Not one has ever opened. I thought if I had enough money it would stop mattering.”', '“You could light a match. Or you could have the lot. The route, the glass, everyone’s fifth. It’s all in one book. It’s very well kept.”');
      const a = await s.say(SUN, '“I’d only ask that you decide quickly. It’s nearly Monday.”', ['Close the book', 'Take the book']); s.st.flags.book = !!a; s.save(); if (!a) { await s.say('You', 'You take her scissors out, and put them in his good hands, and show him where to cut.'); await s.say(SUN, '“Oh,” says Emmett. “At the joint. I always went above.”'); } else { await s.say(SUN, '“Yes,” he says. “I thought so. It fits very well, doesn’t it? You’ll find people prefer it if you knock.”'); } s.close();
    }),
  ] },

  { title: 'Monday', about: 'The shop opens at nine.', hour: 8.8, after: () => {}, steps: [
    go('den', async (s) => {
      s.quiet = true; const g = s.g; await s.black(() => { g.env.hour = 8.8; s.put(true); }); const p = visitor(s, 'f4', { h: 0.94, gear: ['glasses', 'scarf'], tint: '#7a5a9a', dye: new THREE.Color('#6a4a7a'), dx: 1.6, dz: -1.2 }); s.goal('Tell Odile', { get x() { return p.pos.x; }, get z() { return p.pos.z; }, y: p.pos.y + 1.8 }); await s.use(p.pos, 'Talk to Odile', 2.4); s.goal(null); s.face = p;
      if (!s.st.flags.book) await s.lines(O, '“You taught him? You taught Emmett?”  She has to hold on to the bench.', '“No more fifths. Bus says people were giving him the extra anyway. He’s bought his mother a hat.”', '“I’m going back to the sea. Ring me when something won’t open. And turn the sign round, it’s nine o’clock.”'); else await s.lines(O, 'She looks at the book under your arm for a long time.', '“That’s his handwriting. And that’s mine, from before. And there’s a blank page.”', '“I’m going back to the sea. I’ll not ring for a while, I think. You’ll be busy. Sundays, mostly.”'); s.close();
      if (s.st.flags.book) { s.pay(1500, 'the first fifth'); s.st.rep += 10; } else { s.pay(400, 'left in the lily bucket, no name'); for (const id in s.st.people) if (s.st.people[id].known) s.st.people[id].rel = Math.min(100, s.st.people[id].rel + 20); } s.g.setMode('talk'); s.card = { title: s.st.flags.book ? 'Every Sunday' : 'Open at Nine', end: true, line: s.st.flags.book ? 'The corners are yours. So is the knock.' : 'The corners are yours. Nobody pays a fifth.' }; s.g.emit('tale'); await s.wait(6.5); s.card = null; s.close();
    }),
  ] },
];

```

## Appendix B. The numbers

The original `goods.js`, unchanged: products, buyers, sellers, people sleeping out, prices, growth, ranks and the save format. `at` values are roughly where people wait; section 5 has the exact places.

```js
/** Everything Dealer Mode trades in. All of it is invented for this game. */
export const PRODUCTS = {
  nightjar: { name: 'Nightjar', fair: 22, color: '#4fd0a0', about: 'A black-green leaf that only opens in the dark. People buy it for the quiet.' },
  porch: { name: 'Porchlights', fair: 17, color: '#ffae3a', about: 'Small orange caps that come up under buzzing streetlights. Best picked after dark.' },
  nightroll: { name: 'Night rolls', fair: 13, color: '#8fe3b0', about: 'Nightjar rolled in its own leaf, three to a bag. The same evening, for nearly twice the money.' },
  hush: { name: 'Hush', fair: 36, color: '#ff7fa8', about: 'Hard candy pressed with nightjar syrup. One, and the room turns down.' },
};
/** People who buy. `at` is roughly where they wait; they stand by the nearest shopfront. */
export const PEOPLE = [
  { id: 'wren', name: 'Wren', kind: 'f1', at: [-110, -62], likes: 'nightjar', free: true, about: 'Paints signs. Hears them too.', hi: '“The letters hum when I’m tired. Yours stops them.”' },
  { id: 'pell', name: 'Mr. Pell', kind: 'm6', at: [-64, 36], likes: 'nightjar', free: true, about: 'Piano tuner, retired. Mostly.', hi: '“Your grandmother gave me an extra leaf at Christmas. I mention it in passing.”' },
  { id: 'tamsin', name: 'Tamsin', kind: 'f3', at: [-160, 64], likes: 'porch', free: true, about: 'Drives the night tram.', hi: '“Quick, I’ve left forty people on the tram.”' },
  { id: 'ozzie', name: 'Ozzie Lune', kind: 'm3', at: [36, -64], likes: 'nightjar', about: 'Sells telescopes nobody can afford.', hi: '“The sky’s too loud lately. Don’t you find?”' },
  { id: 'bea', name: 'Bea', kind: 'f4', at: [64, 136], likes: 'hush', about: 'Judges cake competitions.', hi: '“I’ll know if you changed the sugar.”' },
  { id: 'grist', name: 'Grist', kind: 'm5', at: [-236, -164], likes: 'porch', about: 'Paints houses the wrong color on purpose.', hi: '“Got the orange ones? My ladder’s been talking.”' },
  { id: 'lark', name: 'The Larks', kind: 'f2', at: [136, -36], likes: 'hush', about: 'One of a pair. The other one never comes.', hi: '“We’ll take it. She says hello.”' },
  { id: 'hollis', name: 'Hollis', kind: 'm1', at: [164, 64], likes: 'nightjar', about: 'Night watchman at an empty building.', hi: '“Nothing happened again. All night, nothing happened.”' },
  { id: 'dove', name: 'Professor Dove', kind: 'm4', at: [36, 236], likes: 'porch', about: 'Gives one lecture, over and over.', hi: '“Purely for the slides, you understand.”' },
  { id: 'mina', name: 'Mina', kind: 'f5', at: [-36, -236], likes: 'hush', about: 'Swims before the sun is up.', hi: '“Two for me. One for the water.”' },
  { id: 'arlo', name: 'Arlo', kind: 'm2', at: [236, -64], likes: 'nightjar', about: 'Learning to be a ventriloquist. Not well.', hi: '“He wants it,” says Arlo, pointing at his own hand.' },
  { id: 'quist', name: 'Mrs. Quist', kind: 'f4', at: [-264, 64], likes: 'hush', about: 'Owns eleven clocks and trusts none.', hi: '“You’re late. Or I’m early. Give it here either way.”' },
];
/** People who sell for you, one to a corner. cut is what they keep; pace is seconds for each sale. */
export const CREW = [
  { id: 'bus', name: 'Bus', kind: 'm2', gang: 0, cut: 0.2, pace: 26, about: 'Used to drive the 14. Knows every stop and everybody on it.' },
  { id: 'cricket', name: 'Cricket', kind: 'f3', gang: 1, cut: 0.25, pace: 20, about: 'Sells umbrellas when it’s dry. People buy them.' },
  { id: 'coat', name: 'Two-Coat', kind: 'g3', gang: 2, cut: 0.3, pace: 17, about: 'Always cold. Has never once been searched properly.' },
  { id: 'pilar', name: 'Miss Pilar', kind: 'f2', gang: 3, cut: 0.25, pace: 15, about: 'Taught half this city to dance. The other half owes her money.' },
];
/** People with nowhere to be. They have very little on them, and will take anything. `at` is roughly where they sleep. */
export const DRIFTERS = [
  { id: 'ferris', name: 'Ferris', kind: 'm6', at: [-122, -46], sit: true, about: 'Used to tune the clocks in the station.', hi: '“I’ve got a bit. Don’t look at it like that. It’s a bit.”' },
  { id: 'nell', name: 'Old Nell', kind: 'f4', at: [-52, -112], about: 'Talks to the pigeons. Wins.', hi: '“Whatever’s going, love. I’m not proud and I’m not fussy.”' },
  { id: 'captain', name: 'The Captain', kind: 'm4', at: [118, -44], sit: true, about: 'Says the ship leaves tonight. It has been tonight for a while.', hi: '“Permission to come aboard with what I have in my pocket.”' },
  { id: 'jonah', name: 'Jonah', kind: 'm5', at: [52, 88], about: 'Slept in every park in the city. Has a ranking.', hi: '“It’s cold and I counted it twice.”' },
  { id: 'birdie', name: 'Birdie', kind: 'f1', at: [-88, 112], sit: true, about: 'Knits. Mostly scarves. Mostly one scarf.', hi: '“I can do you a sock and some of this.”' },
  { id: 'moth', name: 'Moth Eddie', kind: 'm3', at: [212, 52], about: 'Never far from a lamp.', hi: '“You smell like Odile’s. She used to slip me the crooked ones.”' },
  { id: 'gus', name: 'Gus', kind: 'm6', at: [-212, 40], sit: true, about: 'Two winters under the same bridge. There is no bridge.', hi: '“That’s everything. I turned them out. See?”' },
  { id: 'sal', name: 'Sal', kind: 'm1', at: [44, -188], about: 'Was somebody’s accountant.', hi: '“I’ve run the numbers. The number is small.”' },
  { id: 'peg', name: 'Peg', kind: 'f4', at: [148, 152], sit: true, about: 'Has a cart. Nobody touches the cart.', hi: '“Not the cart. Ask me anything but the cart.”' },
  { id: 'dov', name: 'Dov', kind: 'm5', at: [-160, -210], about: 'Whistles one tune. It’s nearly right.', hi: '“Any of it. The bent ones. The ones from the floor.”' },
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
export const worth = (id, q, rel = 0, liked = false) => PRODUCTS[id].fair * (0.62 + 0.72 * clamp(q)) * (1 + clamp(rel, 0, 100) / 260) * (liked ? 1.12 : 1);
/** How a price goes down. mood, 0 to 1, is how much patience they have today. */
export const verdict = (price, fair, mood = 0.5) => { const r = price / fair; return r <= 0.8 ? { ok: true, say: 'A gift', rel: 5 } : r <= 1.04 ? { ok: true, say: 'Fair', rel: 3 } : r <= 1.06 + mood * 0.22 ? { ok: true, say: 'Steep', rel: -1 } : { ok: false, say: r > 1.6 ? 'An insult' : 'Too much', rel: r > 1.6 ? -8 : -3 }; };
/** What the price tag says before you ask. The middle band is a guess. */
export const smell = (price, fair) => { const r = price / fair; return r <= 0.8 ? 'A gift' : r <= 1.04 ? 'Fair' : r <= 1.28 ? 'Steep. They might walk' : r <= 1.6 ? 'Too much' : 'An insult'; };
/** Puts new goods in with the old: the lot takes on the average quality. */
export const mixIn = (lot, n, q) => { const a = lot?.n || 0; return n <= 0 ? lot || { n: 0, q: 0 } : { n: a + n, q: +(((lot?.q || 0) * a + q * n) / (a + n)).toFixed(3) }; };
/** One pot, dt seconds later. Dry pots nearly stop; care remembers how well it was looked after. */
export const grow = (pot, dt, { lamp = 0, drip = 0 } = {}, T = 150) => { if (!pot?.crop) return pot; if (drip) pot.w = Math.max(pot.w, 0.7); const wet = clamp(pot.w / 0.3), d = Math.min(1 - pot.g, (dt / T) * (0.12 + 0.88 * wet) * (lamp ? 1.5 : 1) * (pot.fed ? 1.3 : 1) * (1 - 0.45 * (pot.bug || 0)) * (pot.fast || 1)); if (d > 0) { pot.care = (pot.care * pot.g + wet * (1 - 0.7 * (pot.bug || 0)) * d) / (pot.g + d || 1); pot.g += d; } pot.w = Math.max(0, pot.w - dt / 95); return pot; };
/** Leaf cut from a finished pot. */
export const crop = (pot, up = {}) => ({ n: (pot.crop === 'old' ? 7 : 4) + Math.round(pot.care * 2) + (up.blades ? 2 : 0) + (pot.pinch ? 2 : 0), q: clamp((pot.crop === 'old' ? 0.75 + pot.care * 0.25 : 0.3 + pot.care * 0.5) + (pot.fed ? 0.08 : 0)) });
export const PINCH = [0.35, 0.85];
export const RANKS = [[0, 'Nobody'], [12, 'Somebody’s grandchild'], [30, 'The flower person'], [55, 'A name'], [90, 'The name'], [140, 'Weather']];
export const rank = (rep) => RANKS.filter(([n]) => rep >= n).at(-1)[1];
/** Checks a save from disk. */
export const cleanDeal = (s) => {
  const num = (v, d = 0, a = 0, b = 1e7) => (Number.isFinite(v) ? Math.min(b, Math.max(a, v)) : d), lot = (l) => ({ n: Math.floor(num(l?.n, 0, 0, 9999)), q: num(l?.q, 0, 0, 1) }), o = { v: 1, ch: num(s?.ch) | 0, s: num(s?.s) | 0, done: s?.done && typeof s.done === 'object' ? s.done : {}, money: num(s?.money, 40) | 0, flags: s?.flags && typeof s.flags === 'object' ? s.flags : {}, inv: s?.inv };
  o.pots = (Array.isArray(s?.pots) ? s.pots : [{}, {}]).slice(0, 6).map((p) => (['nightjar', 'old'].includes(p?.crop) ? { crop: p.crop, g: num(p.g, 0, 0, 1), w: num(p.w, 0, 0, 1), care: num(p.care, 0, 0, 1), fed: p.fed ? 1 : 0, pinch: p.pinch ? 1 : 0, bug: num(p.bug, 0, 0, 1), ...(p.fast ? { fast: num(p.fast, 1, 1, 20) } : {}) } : { crop: null, g: 0, w: 0, care: 0 })); while (o.pots.length < 2) o.pots.push({ crop: null, g: 0, w: 0, care: 0 });
  o.raw = lot(s?.raw); o.feed = num(s?.feed) | 0; for (const l of Array.isArray(s?.line) ? s.line.slice(0, 8) : []) { const q = lot(l); if (q.n) o.raw = mixIn(o.raw, q.n, q.q); } /* saves from 2.1, when leaf hung up to dry */ o.drift = Object.fromEntries(DRIFTERS.map((p, i) => { const q = s?.drift?.[p.id]; return [p.id, { cash: num(q?.cash, 5 + ((i * 7) % 13), 0, 60) | 0, t: num(q?.t, 0, 0, 1e4), rel: num(q?.rel, 0, 0, 100), given: num(q?.given, 0, 0, 1e4) | 0 }]; })); o.goods = Object.fromEntries(Object.keys(PRODUCTS).map((k) => [k, lot(s?.goods?.[k])])); o.seeds = num(s?.seeds) | 0; o.sugar = num(s?.sugar) | 0; o.up = Object.fromEntries(['lamp', 'drip', 'blades', 'press'].map((k) => [k, s?.up?.[k] ? 1 : 0])); o.rep = num(s?.rep); o.heat = num(s?.heat, 0, 0, 3); o.hour = num(s?.hour, 19, 0, 24); o.count = Object.fromEntries(['sold', 'earned', 'cut', 'porch', 'hush', 'made', 'taken', 'picked', 'rolled', 'street', 'smoked'].map((k) => [k, num(s?.count?.[k])]));
  o.people = Object.fromEntries(PEOPLE.map((p) => { const q = s?.people?.[p.id]; return [p.id, { known: !!(q?.known ?? false), rel: num(q?.rel, 0, 0, 100), want: PRODUCTS[q?.want?.id] ? { id: q.want.id, n: Math.max(1, num(q.want.n, 1, 1, 9) | 0), mood: num(q.want.mood, 0.5, 0, 1), no: num(q.want.no) | 0, t: num(q.want.t), hold: !!q.want.hold } : null, wait: num(q?.wait, 0, 0, 1e4) }]; }));
  o.crew = Object.fromEntries(CREW.map((c) => { const q = s?.crew?.[c.id]; return [c.id, { on: !!q?.on, stock: Object.fromEntries(Object.keys(PRODUCTS).map((k) => [k, lot(q?.stock?.[k])])), till: num(q?.till) | 0, t: num(q?.t) }]; })); return o;
};

```

## Appendix C. Test values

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