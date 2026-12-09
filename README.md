# <img src="common/src/main/resources/assets/hidearmor/icon.png" width="38" align="center" /> Hide Your Armor

<p align="center">
  <img src="docs/banner.png" alt="Hide Your Armor Banner" width="700" />
</p>

<p align="center">
  <a href="https://github.com/G10W5/Hide-Your-Armor/releases">
    <img src="https://img.shields.io/github/v/release/G10W5/Hide-Your-Armor?style=for-the-badge&color=8A2BE2" alt="Releases" />
  </a>
  <img src="https://img.shields.io/badge/Minecraft-26.1.2%20%7C%2026.2%20%7C%2026.3%20%7C%2026.4-darkgreen?style=for-the-badge" alt="Minecraft Version" />
  <img src="https://img.shields.io/badge/Loader-Fabric%20%2B%20NeoForge-blue?style=for-the-badge" alt="Loader" />
</p>

Client-side mod for hiding or fading your armor. Works locally by default, and optionally syncs to other players if the server has it too.

---

## Features

**Opacity, not just on/off**
Every piece has a slider from 0% to 100%. Drag it and see the change instantly on the preview doll. No need to re-equip anything.

* **Armor** – Helmet, Chestplate, Leggings, Boots each have their own slider
* **Offhand** – Shield opacity (with a hotbar blocking indicator in main hand or offhand when below 25%)
* **Misc** – Elytra, Skulls & blocks worn on head, Capes, and Armor trims
* **Enchantment glint** – Toggle the glint separately for each armor piece and the shield

**Three tabs**
Armor / Offhand / Misc. Misc uses the map icon – that's where the elytra, skulls & blocks, cape, and armor trim sliders live.

**Live preview**
The config screen doesn't pause the game. You can spin the preview model and it updates in real time. Settings save to `config/hidearmor.json` when you close the screen.

**Presets**
Save up to 9 presets (2 built-in defaults + up to 7 custom presets) and apply them anytime. Right-click a custom preset to delete it.

**Global preset**
The globe button next to the multiplayer sync (compass) icon applies your current preset to every player you see. It's off by default; mobs and armor stands are never affected.

**Wildfire Female Gender Mod compat**
If you use WGFM, breast armor layers follow your chestplate opacity and chestplate glint toggles, and setting chestplate opacity to 0% keeps breasts uncompressed.

---

## Controls

* **H** – open Hide Your Armor (rebindable in Controls)
* While the screen is open: drag sliders, toggle glint, switch tabs. Hit `Esc` to close and save.

---

## Multiplayer

The mod is client-side only. You can join vanilla servers fine – your settings just stay local.

If you want others to see you the way you configured it, keep **Multiplayer Sync** enabled (compass icon in the bottom row of the config screen). When enabled, your config is synced to the server on join and when saving settings, and the server caches and relays it to other players who also have the mod. Disabling sync automatically restores your visible state for other players.

| You | Server | Others see your opacity? |
| :--- | :--- | :---: |
| Singleplayer / LAN | – | Yes |
| Modded server | Mod installed | Yes |
| Vanilla / no mod | Not installed | No – stays local |

Players without the mod just see normal armor. No crashes or desyncs.

---

## Installation

Each jar is universal and works on both Fabric and NeoForge (built with Architectury + Forgix).

| Minecraft | File |
| :--- | :--- |
| 26.4 | `HideYourArmor-1.8.2+mc26.4-universal.jar` |
| 26.3 | `HideYourArmor-1.7.2+mc26.3-universal.jar` |
| 26.1.2, 26.2 | `HideYourArmor-1.7.2+mc26.1.2-universal.jar` |

1. **Fabric:** Fabric Loader 0.20.0+ for 26.4 (0.19.5+ for 26.3, 0.19.3+ for 26.1.2–26.2) and Fabric API (Java 25+)
2. **NeoForge:** NeoForge 26.4.0.0-beta+ for 26.4 (26.3+ for 26.3, 26.1.2+ for 26.1.2–26.2)

Download the matching file from [Releases](https://github.com/G10W5/Hide-Your-Armor/releases) and drop it in `mods/`.

Fabric API is required on Fabric. No extra dependencies on NeoForge.

---

## Config & Commands

No commands. Config lives at `config/hidearmor.json` and is edited in-game. You can back it up or delete it to reset.

---

## License

MIT – see [LICENSE](LICENSE).
