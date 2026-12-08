# Chunk Shift

Pick a far-off spot in a seed and create a world with that spot at spawn. Fabric, Minecraft 26.4.

On **Create New World -> More -> Chunk Shift...** enter the X, Y (optional) and Z of the spot as you
saw it in the original seed. The world is moved by whole chunks, so the spot lands within 8 blocks
of 0,0 and world spawn is put on it. Leave the boxes blank for a normal world.

The values are saved as `chunkshift.properties` in the world folder. Keep the mod installed for as
long as that world generates new chunks, and do not edit the file after chunks exist.

Dedicated server: put `chunkshift.properties` (`x=`, `y=`, `z=`, `nether=true|false`, default true) in `config/` before the world is
first created.

## Download

Jars are on the [releases page](https://github.com/Kishku7/chunkshift/releases). Licence: GPL-3.0-only.

## What moves

The Overworld always moves. Terrain, caves, biomes, water and lava pockets, surface layers and structures match the
original. Trees and ores mostly match. Strongholds are the exception: they stay ringed around the new
spawn, because the original ones would be millions of blocks away. Mob behaviour tied to a chunk, such as
slime chunks, is not moved.

The Nether moves too unless you untick "Shift the Nether also?": it moves by one eighth of the Overworld shift, so
portals lead where they did in the original seed, to within 8 Nether blocks. The End never moves.

## Build

`pwsh -File scripts/build-fabric.ps1` (the jar lands in `dist/`). Edit only `_codegen/`.
