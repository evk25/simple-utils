# simple-utils

Minimal, version-independent utility plugin for Paper 26.3+.

## Features

- `/setwarp <name>` — Set/update a warp at your current location (`[A-Za-z0-9]` only, preserves case, records creator username & UUID).
- `/warp <name>` — Teleport to a warp (case-insensitive lookup, tab-completed).
- `/listwarps [username]` — Alphabetical list (`--- Warp List ---` / **&6&l[\<name\>]** &8- \<Dimension\> - (\<Username\>)) with clickable `[<name>]` links to teleport. Pass `username` to sort by creator, or a player's name to filter by creator.
- `/delwarp <name>` — Delete a warp (tab-completed).
- `/fly [player]` — Toggle survival-mode flight for yourself or another online player.
- `/i <item> [qty]` (alias `/item`) — Spawn an item into your inventory (defaults to 1, tab-completes item names and common quantities; excess drops at your feet).
- Pure Paper/Bukkit + Adventure APIs with primitive YAML storage (`plugins/SimpleUtils/warps.yml`)—no NMS or external runtime dependencies.

## Permissions

| Node | Default | Description |
| --- | --- | --- |
| `simpleutils.warp` | `true` | Teleport to warps |
| `simpleutils.listwarps` | `true` | List warps |
| `simpleutils.setwarp` | `op` | Create/update warps |
| `simpleutils.delwarp` | `op` | Delete warps |
| `simpleutils.fly` | `op` | Toggle your own flight |
| `simpleutils.fly.others` | `op` | Toggle flight for other players |
| `simpleutils.item` | `op` | Spawn items with `/i` |
| `simpleutils.*` | `op` | All SimpleUtils permissions |

## Dev & Build

Requires **JDK 25** and **Gradle**:

```bash
gradle build
```

Output: `build/libs/simple-utils-1.0.0.jar`

## Deploy

1. Copy `build/libs/simple-utils-1.0.0.jar` into your Paper 26.3+ server's `plugins/` directory.
2. Start or restart the server.
3. Warps are persisted to `plugins/SimpleUtils/warps.yml`.
