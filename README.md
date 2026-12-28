# Better Durability Notifier

A client-side Fabric mod for Minecraft 26.4 that warns you before your items break.

## Features

- Own on-screen card with item icon, percentage, durability bar and remaining uses
- Large warning that slides in at configurable levels (50, 20, 15, 10, 5 and 1 percent)
- Sounds that get higher the lower the durability is
- Flight time left for the elytra
- Remaining uses in the item tooltip
- Card position: above the hotbar, top left or top right

## Requirements

- Minecraft 26.4 and Java 25
- Fabric Loader, Fabric API and Fabric Language Kotlin
- Mod Menu (optional, for the settings screen)

## Building

```
./gradlew build
```

The jar ends up in `build/libs`.

## License

All rights reserved, see [LICENSE.txt](LICENSE.txt).
