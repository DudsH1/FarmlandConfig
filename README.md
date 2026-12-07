# FarmlandConfig

**FarmlandConfig** is a lightweight server-side mod for Minecraft 1.21.1 that adds configurable farmland hydration, drying, decay, and trampling mechanics.

## Features

- **Water Hydration:** Choose whether nearby water can hydrate farmland.
- **Rain Hydration:** Rain continues to hydrate farmland, regardless of the nearby water setting.
- **Configurable Drying:** Control how long fully hydrated farmland takes to dry completely.
- **Farmland Decay:** Set how long completely dry farmland takes to turn into dirt.
- **Trampling Control:** Enable or disable farmland trampling.
- **Feather Falling Protection:** Prevent players wearing Feather Falling boots from trampling farmland.

## Configuration

The configuration file is automatically generated on the first launch:

`config/farmlandconfig.json`

You can edit the file using any text editor. Changes can be applied in-game using `/reload`.

### Configuration Options

| Option | Default | Description |

| `allowWaterToMoisturize` | `false` | Allows nearby water to hydrate farmland. |
| `wetDurationDays` | `1.0` | Time in game days for fully hydrated farmland to dry completely. |
| `dryToDirtDays` | `0.5` | Time in game days for completely dry farmland to turn into dirt. |
| `allowTrampling` | `true` | Enables or disables farmland trampling. |
| `featherFallingPreventsTrampling` | `true` | Prevents players wearing Feather Falling from trampling farmland. |

### Time Settings

Time values are measured in Minecraft game days:

- **1 game day = 24,000 game ticks = 20 real-time minutes.**
- `wetDurationDays` and `dryToDirtDays` accept values between `0.1` and `1000.0`.

## Server-Side

- Only the server needs to install the mod in multiplayer.
- Clients do not need to install FarmlandConfig.

## Compatibility

- Minecraft: **1.21.1**
- NeoForge: **21.1.265** (tested)
- Java: **21**

## License

This project is licensed under the **MIT License**.