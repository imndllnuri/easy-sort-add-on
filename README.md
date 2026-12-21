# Easy Sort: Sparkle (example add-on)

A small add-on for [Easy Sort](https://github.com/imndllnuri/easy-sort). It shows every part of the extension API (talents, desk, keys, and blocks with a menu and screen):

| What | In the code |
|---|---|
| A new tab on the Scribing Desk | `registrar.tab("sparkle")` |
| Two talents (one is the child of the other) | `registrar.talent(...)` |
| An upgrade with two steps | `registrar.upgrade(...)` |
| A button and a key, locked behind a talent | `registrar.action(...)` |
| Asking if a player has a talent | `EasySortApi.hasTalent(player, talent)` |
| A key that also works while playing | `.inGame()` on the action |
| A block, block entity and menu (the Sparkle Pedestal) | `registrar.content()` |
| The screen of the menu (client only) | `SparkleClient` (`easysort-client` entrypoint on Fabric, `EasySortClientApi` on NeoForge) |

All of it is in one file: `shared/java/com/example/sparkle/SparkleAddon.java`. Both loaders use it.

## Layout

```
shared/        the add-on code and assets (same for Fabric and NeoForge)
fabric/        Fabric project (entrypoint "easysort" in fabric.mod.json) + a client test
neoforge/      NeoForge project (calls EasySortApi.registerAddon in the mod constructor)
```

## Build

1. Nothing to download: Easy Sort comes from the [easy-sort-api](https://github.com/imndllnuri/easy-sort-api) Maven repository (already set in `fabric/build.gradle` and `neoforge/build.gradle`).
2. `./gradlew build`

## Test in a real game window

```
scripts/fabric-client-test.sh      # Fabric: a real (virtual) window, real key presses and clicks
scripts/neoforge-client-test.sh    # NeoForge: the same, with an in-game driver
scripts/server-boot-test.sh fabric # a dedicated server must start (no client classes leaking)
scripts/server-boot-test.sh neoforge
./gradlew :neoforge:runClient      # play it by hand
```

To test against an Easy Sort build that is not published yet, set `EASY_SORT_LOCAL=/path/to/easy-sort/build/api-maven`.

On Linux without a screen, `xvfb-run` gives a virtual one.

The Fabric test checks that:

- the key does nothing before the talent is learned,
- after learning it, the key and a mouse click on the button both run the handler on the server,
- the key also works with no screen open,
- a right click on the Sparkle Pedestal opens its screen, and a click on its button changes the block entity on the server.

## Learn the talent in the game

Craft or find the Scribing Desk, open it, go to the "Sparkle" tab, and solve the puzzle. For quick tests use the command:

```
/easysort talent grant @s easy_sort_sparkle:sparkle
```

Then bind a key under Controls > Key Binds > Easy Sort, or click the button in the inventory.
