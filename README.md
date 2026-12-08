# Floating Damage Indicators

Floating damage and healing numbers above every target, including your own incoming damage, color-coded by damage type and fully configurable.

Supports custom styles for vanilla/modded damage types.

> **Note:** FDI must be installed on both the server and client for multiplayer servers.

<img src="https://res.cloudinary.com/dbtdewiqk/image/upload/v1782936767/hit_is51d7.jpg" alt="Floating Damage Indicators: hits" width="900">
<img src="https://res.cloudinary.com/dbtdewiqk/image/upload/v1782936767/effect_xpc4w8.jpg" alt="Floating Damage Indicators: effects" width="900">
<img src="https://res.cloudinary.com/dbtdewiqk/image/upload/v1795769882/magic-heal_b9kp2q.jpg" alt="Floating Damage Indicators: magic famage & player/mob healing" width="900">
<img src="https://res.cloudinary.com/dbtdewiqk/image/upload/v1783148317/projectile_instant_s4i0xq.jpg" alt="Floating Damage Indicators: projectiles & instant kill" width="900">

---

## ⚡ Features

- Floating damage numbers above any entity you hit.
- See your own incoming damage too.
- Color-coded by damage type.
- Fully Configurable.
- Works in both singleplayer and dedicated multiplayer.

| Type         | Icon           | Color      | Example                      |
|--------------|----------------|------------|------------------------------|
| NORMAL       | —              | Red        | Normal hit                   |
| CRITICAL     | ✦              | Gold       | Jump crit                    |
| PROJECTILE   | ➵              | Cyan       | Arrow, trident               |
| FIRE         | ♨              | Orange     | Fire Aspect                  |
| POISON       | ⚗              | Green      | Poison                       |
| WITHER       | ☠              | Dark gray  | Wither effect                |
| RECEIVING    | —              | Light gray | Damage you take              |
| INSTANT_KILL | ⚡ INSTANT KILL | Gold       | Kill an enemy in one hit     |
| HEAL         | +              | Lime green | Healing received             |
| MAGIC        | ✧              | Purple     | Instant damage, evoker fangs  |

---

## ⚙️ Configuration

The easiest way to configure Floating Damage Indicators is in-game: open **Mod Menu** (Fabric) or the **Config** button in the mods list (NeoForge).

> **Note:** The screen has three tabs: **General** for the main toggles, **Formats** for the color, prefix and per-type options (including the healing options under **Healing**), and **Custom** to open the custom damage type styles file. Client-side changes are applied without restarting the game.

After launching the game once, a configuration file will be generated:

```
config/floatingdamageindicators.json
```

Available options:

> **Important:** `showDamage` is the **master switch for damage**. If it is set to `false`, no damage numbers are shown (including your own incoming damage). `showReceivedDamage` only takes effect while `showDamage` is `true`. Healing is controlled independently by `showHealing`.

> **Note:** The `formats` section is **client-side only**, except `INSTANT_KILL`'s `enabled`, which the server also reads. The server only reads `showDamage`, `showReceivedDamage`, `showHealing`, `minHealAmount`, `healTargets`, and `INSTANT_KILL`'s `enabled`. On a dedicated server, the server-side values still require a server restart.
>
> **Tip:** Some Unicode characters or emojis may not display correctly depending on your Minecraft font. If a character shows as a blank square, try a different one. Stick to basic Unicode symbols for best results.
>
> **Tip:** Colors use `#RRGGBB`. Invalid values like `"ZZZ123"` or `"FF"` will silently fall back to the default for that damage type.


```
{
  "showDamage": true,
  "showReceivedDamage": true,
  "showHealing": true,
  "minHealAmount": 0.5,
  "healTargets": "ALL",
  "formats": {
    "NORMAL":       { "enabled": true, "prefix": "", "color": "#FF3333", "showDamage": true },
    "CRITICAL":     { "enabled": true, "prefix": "\u2726", "color": "#FFD700", "showDamage": true },
    "PROJECTILE":   { "enabled": true, "prefix": "\u27B5", "color": "#00FFFF", "showDamage": true },
    "FIRE":         { "enabled": true, "prefix": "\u2668", "color": "#FF6600", "showDamage": true },
    "POISON":       { "enabled": true, "prefix": "\u2697", "color": "#4A9E2F", "showDamage": true },
    "WITHER":       { "enabled": true, "prefix": "\u2620", "color": "#3C3C3C", "showDamage": true },
    "RECEIVING":    { "enabled": true, "prefix": "(You) ", "color": "#AAAAAA", "showDamage": true },
    "HEAL":         { "enabled": true, "prefix": "+", "color": "#55FF55", "showDamage": true },
    "MAGIC":        { "enabled": true, "prefix": "\u2727", "color": "#B06CFF", "showDamage": true },
    "INSTANT_KILL": { "enabled": true, "prefix": "\u26A1 INSTANT KILL", "color": "#FFD700", "showDamage": false }
  }
}
```

Each format entry:
- **enabled**: show/hide this damage type entirely
- **prefix**: custom text shown before (or instead of) the number
- **color**: 6-digit hex color (RGB)
- **showDamage**: if false, only the prefix is shown (no damage number)

Healing options:
- **showHealing**: show healing numbers (independent of `showDamage`).
- **minHealAmount**: heals below this amount are ignored. Default is `0.5`.
- **healTargets**: `ALL` (default), `PLAYERS` (only healed players) or `SELF` (only the healed player).

### Custom damage type styles

You can give any damage type ID its own color, prefix and whether the damage number is shown. This lives in a **separate client-side file**, so a mistake there can never break the main config:

```
config/floatingdamageindicators-custom-damagetype.json
```

It is generated as an empty `{}` on first launch and **never** rewritten. Example:

```json
{
  "minecraft:player_attack": { "color": "#FF00FF", "prefix": "HIT ", "showDamage": true },
  "irons_spellbooks:fire_magic": { "color": "#FF7A18", "showDamage": false },
  "irons_spellbooks:ice_magic": { "color": "#7FD7FF", "prefix": "\u2744 " }
}
```

- `color` (`#RRGGBB`), `prefix` and `showDamage` are optional. Missing `color`/`prefix` fall back to the normal type style; if `showDamage` is omitted, the type's normal "Show number" setting applies (set it to `false` to show only the prefix).
- Only the ID syntax is validated. IDs that don't exist yet (or never appear) are simply unused.
- `CRITICAL`, `INSTANT_KILL`, `HEAL` and `POISON` keep their own style. `RECEIVING` takes the custom color but keeps `(You)`.
- Works with any mod and adds no dependencies. Open it from the **Custom** tab or edit it by hand.
- Changes apply automatically about a second after saving; no restart. If the file is temporarily invalid, the last valid styles stay active and the file is not overwritten.

---

## 📦 Requirements

### Fabric

- Fabric API
- Mod Menu (optional)
- (+26.X) Java 25 or newer

### NeoForge

- (+26.X) Java 25 or newer

---

## 💬 Suggestions & Issues

If you have an idea, a suggestion, or found a bug, feel free to leave a comment on the CurseForge page or open an issue on the GitHub repository.

---

## ❓ FAQ

**Can I use this mod in a public modpack?** <br>
Yes! You're free to include it in any public or private modpack, no permission needed.

---

## 📜 License

This project is licensed under the MIT License.
