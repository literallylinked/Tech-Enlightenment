# Tech Enlightenment

Tech Enlightenment is a Minecraft 1.21.1 NeoForge mod built with Java 21.

## First machine

The Prototype Computer Terminal starts with a BIOS. Power it on, craft a
Cobblestone OS Boot Tape, and click **Install boot tape** to install Cobblestone
OS and unlock the browser.

The browser accepts HTTPS YouTube links. When WaterFrames is installed, it sends
the link to the nearest WaterFrames display within 12 blocks and opens that
display's controls. WaterFrames keeps control of its URL whitelist and
permissions. The terminal provides NeoForge `Capabilities.EnergyStorage.BLOCK`
for FE networks, including compatible Create: Power Grid setups. The BIOS
reports whether Create, Create: Power Grid, and the bundled Create Aeronautics
mod are present.

The terminal shows Minecraft time, FE storage, Serene Seasons data when
available, and Cold Sweat or Tough As Nails temperature data. Without a
temperature mod it displays **Temperature mod not found**.

The first model is an intentionally improvised lab prototype with taped
patches, a rough power switch, and a boot-tape item. The earlier laptop assets
are not used. The terminal uses a regular NeoForge block entity and has no
Aeronautics hard dependency; movement behavior should be confirmed against the
specific Aeronautics build used in a modpack.

## Build

From this directory run:

```sh
./gradlew build
```

The built mod JAR is written to `build/libs/`. WaterFrames, WaterMedia, and
CreativeCore are compile-only and are not bundled into the mod.

## Mod identity

- Mod ID: `tech_enlightenment`
- Display name: `Tech Enlightenment`
- Block-entity state is saved as block-entity data; custom ItemStack data is not
  stored in NBT.
- The project targets NeoForge 1.21.1 and puts recipes in the singular
  `data/tech_enlightenment/recipe/` directory.
