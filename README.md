# Cars of the Craft

A Fabric 1.20.1 single-seat sedan mod designed around existing Minecraft movement controls and a lightweight custom entity.

## Current features

- Custom 3D sedan model with cabin, windows, roof, bumpers, mirrors and animated wheels.
- Vehicle acceleration, braking, reverse, steering, speed-dependent turning, momentum, rolling resistance and handbrake slides.
- Reduced traction and engine performance as those systems take collision damage.
- Front, rear and side collision damage, with visible panel movement and persistent damage values.
- Automatic door animation when entering and leaving the car.
- Toggleable headlight lamps with visible beam particles.
- Vehicle state is synchronized from the server and damage/headlight state is saved in entity NBT.
- Survival crafting recipe for the sedan item.
- No additional keybinds are registered.

## Controls

- W / forward: accelerate.
- S / back: brake while moving forward, reverse after slowing down.
- A / left and D / right: steer.
- Jump: handbrake.
- Sprint: toggle headlights (press once).
- Sneak: leave the vehicle.
- Interact / right-click / tap: enter the vehicle.
- Place the sedan item against a block to spawn the car.

The headlights currently show lit lamp meshes and visible beam particles. They do not create vanilla world block-light or illuminate terrain like a dynamic-lighting system. Collision damage is lightweight part-based deformation, not a soft-body simulation.

## Requirements

- Minecraft 1.20.1
- Fabric Loader 0.15.0 or newer
- Fabric API for Minecraft 1.20.1
- Java 17 (used by the build)

## Build and download

GitHub Actions compiles the mod on every push. Open the repository's Actions tab, select the latest successful **Build Cars of the Craft** run, and download the **CarsOfTheCraft** artifact. Extract the ZIP and put the mod JAR in the Minecraft `mods` folder alongside Fabric API.

## Crafting

```
III
LCL
IWI
```

- I = Iron Ingot
- L = Leather
- C = Copper Ingot
- W = White Wool

The car can also be obtained with:

```
/give @s cars_of_the_craft:car_item
```
