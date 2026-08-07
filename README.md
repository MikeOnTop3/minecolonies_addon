# MineColonies Stocked Builders (`minecolonies_addon`)

A MineColonies addon for **Minecraft 1.21.1 / NeoForge**. Builder NPCs already
have the materials they request — the addon watches each colony and quietly
supplies the exact build materials a hut asks for, so you never hand-deliver
resources again.

> Loader note: this is a **NeoForge** mod. MineColonies only ships on NeoForge for
> 1.21.1, so Fabric/legacy-Forge builds have nothing to hook into.

## How it works

`BuilderStockHandler` runs server-side every 5 seconds, scans each loaded
colony's buildings for open **deliverable** (material) requests, and fulfills
them with the requested `ItemStack` via MineColonies'
`overruleNextOpenRequestOfBuildingWithStack(...)`. Tools/food/tag requests are
left to MineColonies' own resolvers.

## Getting the jar

You need **JDK 21** to compile (NeoForge 1.21.1 requirement).

### Option A — GitHub Actions (no local JDK needed)
1. Push this folder to a GitHub repo.
2. The workflow in `.github/workflows/build.yml` runs on push (or via the
   Actions tab → *Build minecolonies_addon.jar* → *Run workflow*).
3. Download the **`minecolonies_addon`** artifact — it contains
   `minecolonies_addon-1.0.0.jar`.

### Option B — Build locally
```bash
cd minecolonies_addon
gradle build          # or: ./gradlew build  (after `gradle wrapper`)
# output: build/libs/minecolonies_addon-1.0.0.jar
```
Drop the jar in your `mods/` folder alongside MineColonies.

## Configuring versions

Edit `gradle.properties`:
- `neoforge_version` — NeoForge for 1.21.1 (default `21.1.127`).
- `minecolonies_version` — set to the MineColonies build you run in-game
  (default `1.1.1285-1.21.1`, from the LDTTeam maven).

## Note on the MineColonies API

MineColonies is a closed jar resolved from the LDTTeam maven at build time, so
the exact request-API signatures are confirmed by the **first CI/local
compile**. If a method name differs in your MineColonies version, the compiler
points at the exact line in `BuilderStockHandler.java`; the four touch-points are
documented in that file's header comment.
