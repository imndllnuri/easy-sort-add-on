# Easy Sort: Sparkle (example add-on)

A small add-on for [Easy Sort](https://github.com/imndllnuri/easy-sort). It shows every part of the v1 extension API:

| What | In the code |
|---|---|
| A new tab on the Scribing Desk | `registrar.tab("sparkle")` |
| Two talents (one is the child of the other) | `registrar.talent(...)` |
| An upgrade with two steps | `registrar.upgrade(...)` |
| A button and a key, locked behind a talent | `registrar.action(...)` |
| Asking if a player has a talent | `EasySortApi.hasTalent(player, talent)` |

All of it is in one file: `shared/java/com/example/sparkle/SparkleAddon.java`. Both loaders use it.

## Layout

```
shared/        the add-on code and assets (same for Fabric and NeoForge)
fabric/        Fabric project (entrypoint "easysort" in fabric.mod.json) + a client test
neoforge/      NeoForge project (calls EasySortApi.registerAddon in the mod constructor)
libs/          put the Easy Sort jars here (not in git)
```

## Build

1. Get Easy Sort jars **that contain the extension API**. The API is not in the published 1.8.0-beta.2 yet, so build Easy Sort from the `feat/extension-api` branch (`./gradlew build`) and copy
   `fabric/build/libs/easy-sort-<version>.jar` to `libs/easy-sort-fabric-1.8.0-beta.2.jar`, and the same from `neoforge/` to `libs/easy-sort-neoforge-1.8.0-beta.2.jar`
   (the file names must match `easy_sort_version` in `gradle.properties`).
2. `./gradlew build`

## Test in a real game window

```
xvfb-run -a ./gradlew :fabric:runClientGameTest     # Fabric: opens a real (virtual) window, presses the key, clicks the button
./gradlew :neoforge:runClient                       # NeoForge: starts the game with the add-on
```

On Linux without a screen, `xvfb-run` gives a virtual one.

The Fabric test checks that:

- the key does nothing before the talent is learned,
- after learning it, the key and a mouse click on the button both run the handler on the server.

## Learn the talent in the game

Craft or find the Scribing Desk, open it, go to the "Sparkle" tab, and solve the puzzle. For quick tests use the command:

```
/easysort talent grant @s easy_sort_sparkle:sparkle
```

Then bind a key under Controls > Key Binds > Easy Sort, or click the button in the inventory.
