# Verve Lite (Minecraft 26.2, Fabric)

Litematica addon with three features from Verve:

* **Can't Miss** (`cantMiss`, on by default): inside the schematic area, right clicks only go through
  if they would place the correct block (right item in hand, a missing spot, right facing).
  You still need to aim at a real block, no mid-air placing. Normal vanilla placement, so it works
  where Easy Place is disabled.
* **Auto select** (`autoSelect`, on by default): if you click with the wrong item, the correct block is
  moved into your hand, from the hotbar or the main inventory. That click is cancelled, so click again to place.
* **Auto buy** (`autoPurchase`, off by default): when you try to place a block you have none of,
  runs `/shop <item> <amount>`. `prePurchase` also tops up when under 9. The command is
  configurable (`shopCommand`).
* **Ping block** (hotkey `pingBlock`): highlights the block you look at for 15 seconds. Local only.

Needs Litematica 0.28.9+ and malilib 0.29.7 for Minecraft 26.2.

## Config
`config/verve_lite.json` (created after the first launch). Hotkeys are empty by default, set them
there, for example `"pingBlock": "P"`. There is no in-game config screen yet.

## Build
Push this folder to a GitHub repo. The "build" workflow runs automatically (Actions tab);
download the jar from the run's artifacts. Locally: JDK 25 and `./gradlew build`.
Fix any version numbers in `gradle.properties` using https://fabricmc.net/develop (Minecraft 26.2).
