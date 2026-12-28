# Cars of the Craft — Vortex GT

A mobile-conscious Fabric 1.20.1 vehicle mod featuring an original, unbranded supercar design.

## Vortex GT
- Original low-slung supercar silhouette with a pointed nose, low canopy, wide stance, side skirts and rear wing.
- No real manufacturer badge, trademark, or copied model identity.

## Driving and handling
- W / forward: accelerate.
- S / back: brake while moving forward, reverse after slowing down.
- A / left and D / right: steer.
- Jump: handbrake.
- Sprint: toggle headlights (press once).
- Sneak: leave the vehicle.
- Interact / right-click / tap: enter the vehicle.
- Place the car item against a block to spawn it.
- No extra keybinds are registered.

## Suspension and lighting
- Four independently sampled wheel positions use ground raycasts and smoothed spring travel, so each wheel can move over uneven terrain.
- Wheel spin, steering and suspension travel are animated separately.
- Headlights use client-only invisible light blocks in air spaces ahead of the car to create actual Minecraft block-light on nearby terrain. Existing terrain blocks are not replaced; temporary light blocks are restored when the car is left or headlights are switched off.
- Dynamic light is client-side and intentionally short-range to keep the effect lightweight on mobile devices.

## Damage
- Front, rear and side collision damage, visible panel movement and persistent damage values.
- Engine and tyre condition affect performance and traction.
- Lightweight part-based deformation, not a full soft-body simulation.

## Requirements
- Minecraft 1.20.1
- Fabric Loader 0.15.0 or newer
- Fabric API for Minecraft 1.20.1
- Java 17

## Build and download
GitHub Actions compiles the mod on every push. Open the repository's Actions tab, select the latest successful **Build Cars of the Craft** run, and download the **CarsOfTheCraft** artifact. Extract the ZIP and put the mod JAR in the Minecraft `mods` folder alongside Fabric API.

## Crafting
```
III
LCL
IWI
```
I = Iron Ingot, L = Leather, C = Copper Ingot, W = White Wool.

Or use `/give @s cars_of_the_craft:car_item`.
