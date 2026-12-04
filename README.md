# TrashBlock

Minecraft Forge 1.7.10 mod. Adds the **VoidBin**, a gray metal trash bin that destroys items placed in its GUI slot and discards Forge-compatible fluids inserted through compatible pipes.

## Requirements
- Minecraft 1.7.10
- Minecraft Forge `10.13.4.1614`
- Java 8 to build

## Build
```bash
gradle --no-daemon clean build
```
The mod JAR is generated in `build/libs/`.

## GitHub Actions
The workflow in `.github/workflows/build.yml` builds the mod on pushes, pull requests, and manual workflow runs. Download the resulting JAR from the workflow run's **Artifacts** section.

## VoidBin behavior
- Right-click opens the GUI; Escape closes it.
- One enlarged trash slot destroys items immediately.
- Shift-clicking an item in the player's inventory also destroys that stack.
- The block accepts up to 1000 mB per world tick through Forge 1.7.10 `IFluidHandler`, from all six sides.
- No fluid is stored or output.
- The block drops as an item and carries its four-way facing metadata when picked up and placed again.
- The block uses a zero-volume sound type and has no animation.

## Nuclear Tech Mod compatibility note
Forge `IFluidHandler` compatibility works with pipes that speak the Forge fluid API. Some HBM/NTM 1.7.10 pipe networks use a separate internal fluid system; those pipes do not automatically become Forge-compatible merely because a neighboring block implements `IFluidHandler`. A dedicated NTM bridge/addon or a version-specific integration against the exact NTM Extended API is required for that network. This source intentionally does not reference unknown NTM classes or claim unverified native-pipe support.
