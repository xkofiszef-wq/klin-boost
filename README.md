# Klin Boost

Client-side FPS patches for Minecraft (Fabric and Quilt): faster crowds of players, dropped items, particles, signs and name tags, plus an optional automatic lag fixer and a frame time panel. Settings are in Mod Menu. Klin Boost works without Mod Menu and loads its Sodium patches only when Sodium is installed.

Builds: Minecraft 1.21.11, 26.1.2, 26.2, 26.3 and 26.4 (26.4 builds also load on 26.4.1). One release per Minecraft version, tagged `v<mod version>+<Minecraft version>`.

Not in the 26.x builds: the item mesh and opaque item patches (vanilla and Sodium rewrote that code path), and the armour glint distance limit from 26.3 on.

## Build

Needs JDK 21 (1.21.11) or JDK 25 (26.x). One source tree, built with Stonecutter:

```
./gradlew 26.2:build
```

The jar ends up in `versions/<version>/build/libs`. Game test (starts the game, joins a world, takes screenshots): `./gradlew 26.2:runClientGameTest`.

## License

MIT, see `LICENSE`.
