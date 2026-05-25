# NAL – No Audio Latency
### Fabric Mod for Minecraft 1.21.11

Reduces Minecraft's internal audio buffer to lower audio latency.

## Commands

| Command | Description |
|---|---|
| `/nal` | Show current status and latency |
| `/nal toggle` | Enable / disable the mod |
| `/nal buffer <n>` | Set buffer size (256 / 512 / 1024 / 2048 / 4096) |
| `/nal msg` | Toggle the startup chat message on/off |

After changing the buffer size, press **F3+T** to reload resources and apply immediately.

## Buffer sizes

| Bytes | Buffer latency | Total (est.) | |
|---|---|---|---|
| 256 | ~1.5ms | ~38ms | ⚠ May cause crackling |
| 512 | ~3ms | ~39ms | Low |
| **1024** | **~6ms** | **~42ms** | **Recommended** |
| 2048 | ~12ms | ~48ms | Safe |
| 4096 | ~23ms | ~59ms | Minecraft default (no effect) |

Total latency includes the fixed Windows Audio Stack overhead (~36ms),
which cannot be reduced by a mod.

## Installation

1. Install [Fabric Loader 0.18.1+](https://fabricmc.net/use/installer/)
2. Drop [Fabric API](https://modrinth.com/mod/fabric-api) into your `mods` folder
3. Drop `nal-1.0.0.jar` into your `mods` folder

## Build from source

Requires Java 21.

```bash
./gradlew build   # Windows: gradlew.bat build
# Output: build/libs/nal-1.0.0.jar
```

## Config file

Auto-generated at `.minecraft/config/nal.json`:

```json
{
  "enabled": true,
  "bufferSize": 1024,
  "showStartupMessage": true
}
```
