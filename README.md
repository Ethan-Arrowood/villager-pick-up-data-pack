# Villager Pick Up

A vanilla data pack that lets you pick up villagers and carry them as spawn eggs. No mods needed.

Requires Minecraft Java Edition 26.4.1 (data pack format 129).

## Use

- **Pick up:** sneak + right-click a villager with an empty main hand. It becomes a spawn egg in your hand.
- **Place:** right-click a block with the egg.

The egg keeps the villager's profession, level, trades, XP, biome look, name, health, age, equipment, and your discounts. Its tooltip shows the name and trade level.

## Install

1. Download `villager-pick-up.zip` from the [latest release](https://github.com/Ethan-Arrowood/villager-pick-up-data-pack/releases/latest).
2. Put the zip in the world's `datapacks` folder: `saves/<world>/datapacks/` in single-player, or `world/datapacks/` on a server.
3. Run `/reload`, or reopen the world.

Only the server or world owner needs the pack.

## Good to know

- The trade window can flash open when you pick up a villager. Data packs can react to a click but can't cancel it.
- A placed villager forgets its bed, workstation, and meeting point, and finds new ones. The old ones are freed for other villagers.
- The egg does nothing for half a second after pickup, and while you look at a spawner or another villager. Otherwise it would change the spawner, or turn into a new baby villager.
- You can't pick up a villager that is asleep or trading with someone else.
- Wandering traders and zombie villagers aren't supported.

## Test

`test/run.sh` runs the pack in Minecraft's own game test server with a simulated player. It uses the 26.4.1 files installed by the official launcher, with paths for macOS on Apple silicon. Set `MC_DIR` and `JAVA_BIN` for other setups.

## Release

1. Run `test/run.sh`. The tests need a local copy of Minecraft, so GitHub Actions doesn't run them.
2. Publish a GitHub release with a new tag, titled like `v1.0.0 — Minecraft 26.4.1`:

   ```bash
   gh release create v1.0.0 --title "v1.0.0 — Minecraft 26.4.1" --generate-notes
   ```

The [release workflow](.github/workflows/release.yml) builds `villager-pick-up.zip` and attaches it to the release. To build it locally, run `./build.sh`.

## License

[MIT](LICENSE)
