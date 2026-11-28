# Tree Yeeter 1.3.0

Minecraft Java 1.21.1 / NeoForge 21.1.172+ / Java 21.

## Tree bundle rendering
Captured tree items now preserve the exact relative position and block-state ID of every captured log and leaf block. A client-side BlockEntityWithoutLevelRenderer draws those real Minecraft block states as a 3D miniature tree:
- Actual block geometry and vanilla textures, not a flat sprite.
- Visible in the hand, inventory GUI, and as the thrown item entity.
- Different captured tree species retain their own block states and shape.

## Gameplay
- Use the Tree Grabber on a log block to capture connected logs and nearby leaves.
- The captured tree becomes a separate inventory item named **the fuck u doin with a tree...**
- Right-click the tree item to throw it.
- On impact/rest it converts into planks, saplings and (for oak) apples.
- Hold TAB for the radial ability wheel.

## Build
Requires JDK 21 and internet access for Gradle dependency resolution.

```bash
gradle build
```

Give yourself the grabber:
```mcfunction
/give @s treeyeeter:tree_grabber
```

A tree bundle is created by capturing a tree; a manually given bundle has no captured-tree data.
