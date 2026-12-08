# Changelog

## 0.4.0

- Renamed from Spawn Shift to Chunk Shift (mod id `chunkshift`). Worlds and servers that already have a
  `spawnshift.properties` keep working. Remove the old jar: the two cannot be installed together.
- Built for Minecraft 26.4.

## 0.3.0

- New "Shift the Nether also?" checkbox on the Spawn Shift screen (`nether=true` in spawnshift.properties).
  The Nether moves by one eighth of the Overworld shift, so portals lead where they did in the original
  seed, to within 8 Nether blocks. On by default for new worlds; worlds made with an older version keep
  their Nether where it is.

## 0.2.0

- Structures now generate where the original seed puts them: placement, layout, chest contents and block
  wear are all taken from the original chunk, and /locate agrees. Strongholds are the exception and stay
  ringed around the new spawn.

## 0.1.0

- First build: spawn shift for Fabric 26.3, set on the Create New World screen.
