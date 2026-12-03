# Spawn Shift

Pick a far-off spot in a seed and create a world with that spot at spawn. Fabric, Minecraft 26.3.

On **Create New World -> More -> Spawn Shift...** enter the X, Y (optional) and Z of the spot as you
saw it in the original seed. The world is moved by whole chunks, so the spot lands within 8 blocks
of 0,0 and world spawn is put on it. Leave the boxes blank for a normal world.

The values are saved as `spawnshift.properties` in the world folder. Keep the mod installed for as
long as that world generates new chunks, and do not edit the file after chunks exist.

Dedicated server: put `spawnshift.properties` (`x=`, `y=`, `z=`) in `config/` before the world is
first created.

## What moves

Overworld only. Terrain, caves, biomes, water and lava pockets and surface layers match the original.
Trees and ores mostly match. **Structures do not move**: they generate at other places than in the
original seed.

## Build

`pwsh -File scripts/build-fabric.ps1` (the jar lands in `dist/`). Edit only `_codegen/`.
