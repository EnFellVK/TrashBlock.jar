# TrashBlock

Minecraft Forge 1.7.10 mod. Adds the **VoidBin**, a metal trash bin that deletes items placed in its GUI slot and voids Forge-compatible fluids inserted through pipes.

## Requirements

- Minecraft 1.7.10
- Minecraft Forge `10.13.4.1614`
- Java 8 for building

## Build

```bash
gradle --no-daemon clean build
```

The mod JAR is generated in `build/libs/`.

## GitHub Actions

The workflow in `.github/workflows/build.yml` builds the mod on pushes, pull requests, and manual workflow runs. Download the resulting `TrashBlock-1.0.0.jar` from the workflow run's **Artifacts** section.

## Fluids

`VoidBin` implements Forge 1.7.10's `IFluidHandler`. It accepts up to 1000 mB per world tick and immediately discards the accepted fluid. This is the standard fluid interface used by many 1.7.10 pipe mods, including compatible Nuclear Tech Mod Extended setups. No direct NTM classes are referenced, so NTM is not a hard dependency.

## Notes

- Items inserted into the single GUI slot are destroyed immediately.
- The block accepts fluids from all six sides.
- The bin does not store or output fluids.
- Facing metadata is stored in the dropped block item and restored when placed again.
