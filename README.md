# PIXY Custom Capes (Fabric, Minecraft 1.21.11)

Client-side cosmetic mod with exactly two capes: **Shadow Cape** and **Phantom Cape** (purple + black).
Only your own account's avatar gets the cape; no server install, no one else needs the mod.

## Build
1. Install JDK 21.
2. Check https://fabricmc.net/develop (Minecraft 1.21.11) and update `loader_version`, `loom_version`, `fabric_version` in `gradle.properties` if needed.
3. In this folder run `gradle wrapper` once (or copy the wrapper from the Fabric example mod), then `./gradlew build`.
4. Jar: `build/libs/pixy-custom-capes-1.0.0.jar`.

## Install
Put the jar and Fabric API in `.minecraft/mods`. Flashback is optional.

## Use
- `/pixycapes` opens the selector (on/off, Shadow, Phantom, live preview).
- `/pixycapes on|off`, `/pixycapes set shadow|phantom`.
- Config: `.minecraft/config/pixycapes.json`. Changes apply instantly.

## Flashback
The cape is applied in the vanilla avatar renderer, matched by your account UUID. Flashback draws the recorded
player through that same renderer, so playback and export get the cape with no Flashback dependency. Physics
runs on game time, so pausing a replay freezes the cape and seeking resets it.

## Physics
A damped-spring model drives the vanilla cape's flap/lean/sideways-lean from walk, sprint, jump, fall, sneak and
turn motion, with sub-stepping and a clip guard. The vanilla cape is a single cuboid, so it swings and streams
like cloth but does not bend along its length.

## Textures
`assets/pixycapes/textures/cape/{shadow,phantom}.png` (64x32, nearest-neighbour as vanilla).
