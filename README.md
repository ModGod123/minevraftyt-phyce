# PHYCE

The game PHYCE, rebuilt as a Minecraft mod. For Minecraft 26.4.1 with Fabric.

**Photosensitivity warning:** moving patterns, strong colors and flickering light. Press **N** for normal vision at any moment.

![Trippy walk, Story, Dealer and Sandbox](docs/pictures/title.jpg)

**Playable:** the whole Sandbox with its dev menu, Trippy walks through all 19 woods, Story chapter 1 of 29 and Dealer act 1 of 20. Every item is in nine tabs of the creative inventory, in any world. `PROGRESS.md` says plainly what is not finished.

## Install
Put the mod's jar and [Fabric API](https://modrinth.com/mod/fabric-api) for 26.4.1 in the instance's `mods` folder.

## Play
Press **PHYCE** on the title screen and choose. Each mode makes its own world, called PHYCE Story, PHYCE Dealer, PHYCE Sandbox or PHYCE Walk, and leaves your other worlds alone.

| Key | What it does |
|---|---|
| F | Get in and out, talk, enter, buy; on a walk, let your legs walk by themselves |
| Left / right mouse | Shoot / aim, or use what you hold |
| R | Reload |
| Ctrl | In a vehicle: nitro; on a motorbike with W a wheelie, with S a stoppie |
| Space | Handbrake; go on in a conversation |
| Tab | Inventory and dev menu. It asks for a code the first time: 7002 |
| M, B | Map, garage |
| ` | Hallucination editor |
| . and , | Next and previous preset |
| N | **Normal vision on and off** |

Minecraft's controls screen can change all of them.

## Build
Java 25, then `./gradlew build`. The jar appears in `build/libs/`.
