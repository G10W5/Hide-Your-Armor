# Hide Your Armor

A client-side utility for granular armor, shield, elytra, skull/block, cape, and armor trim visibility control with opacity sliders. Finally take that screenshot without your bulky armor ruining the shot, or create the perfect roleplay outfit without hiding your skin underneath.

## Why Hide Your Armor?

Ever wanted to show off your custom skin but had to sacrifice protection? Want the perfect screenshot without taking off your gear? Hide Your Armor gives you full control over what you and other players see — without ever unequipping your armor. Adjust each piece independently, from fully visible to completely invisible, with smooth 0%–100% opacity sliders.

## Features

### Per-Piece Opacity Control
- **Helmet** — Adjust opacity from 0% to 100%
- **Chestplate** — Adjust opacity from 0% to 100%
- **Leggings** — Adjust opacity from 0% to 100%
- **Boots** — Adjust opacity from 0% to 100%
- **Shield** — Adjust opacity from 0% to 100%
- **Elytra** — Adjust opacity from 0% to 100% independently from the chestplate slider
- **Skulls & Blocks** — Adjust opacity from 0% to 100% for skulls, player heads, and blocks worn on the head
- **Cape** — Adjust cape opacity from 0% to 100%
- **Armor Trims** — Adjust armor trim opacity from 0% to 100% independently

### Enchantment Glint Toggles
Toggle enchantment glint independently on **Helmet**, **Chestplate**, **Leggings**, **Boots**, and **Shield**. Want your diamond chestplate's shimmer without helmet or shield glint? Each piece has its own glint toggle next to its opacity slider.

### Preset System
- Save your favorite configurations as named presets
- Up to **9 quick-load presets** accessible directly from the preset strip (2 built-in defaults + up to 7 custom presets)
- Two built-in defaults: **Full Visibility** and **Invisible** (cannot be deleted)
- Create new presets with the **+** button and give them custom names
- Right-click any custom preset to delete it
- Presets are saved to `config/hidearmor.json` and persist across sessions
- **Global preset** — the globe toggle next to the multiplayer sync (compass) icon applies your current preset to every player you see; off by default, and mobs/armor stands are never affected

### Hotbar Blocking Animation
When your shield opacity is below 25%, a smooth animated overlay appears on whichever hotbar slot (main hand or offhand) is actively blocking with a shield. The overlay scales proportionally — the more hidden your shield is, the more prominent the blocking animation becomes.

### Player Preview
A live 3D preview of your character is displayed in the config GUI, updating in real time without pausing the game.

## Multiplayer Sync

When enabled (on by default), your visibility settings are automatically synced on join and whenever you save changes, and cached by modded servers to relay to other players (including late joiners) who also have the mod installed:
- Other modded players see your armor, shield, trims, skulls, elytra, and cape according to your settings
- You see their settings too — everyone's preferences are respected (unless you enable **Global Preset**)
- Disabling sync sends a reset so other players immediately see your default equipment again
- Safe to use on vanilla servers — sync packets are never sent unless the server supports the channel

## Configuration GUI

Press **H** (configurable in Minecraft's controls menu) to open the settings screen.

The GUI features three tabs:
- **Armor Tab** — Opacity sliders and glint toggles for helmet, chestplate, leggings, and boots
- **Offhand Tab** — Opacity slider and glint toggle for your shield
- **Misc Tab** — Opacity sliders for elytra, skulls & blocks, cape, and armor trims

Along the bottom row you'll find **Done**, **Multiplayer Sync** (compass), and **Global Preset** (globe). The preset strip above the main panel lets you save, load, and delete presets.

## Compatibility

### Wildfire's Female Gender Mod
Full compatibility with Wildfire's Female Gender Mod (`5.0.0-Beta.5+`):
- When chestplate opacity is set to 0%, breast size automatically adjusts to full (no more armor compression shrinking)
- Breast armor opacity, trims, and enchantment glint follow your chestplate settings

### Multi-Loader Support
Each download is a single universal JAR that works on both **Fabric** and **NeoForge**, powered by Architectury and Forgix. Pick the file that matches your Minecraft version:

- **26.4** — `HideYourArmor-1.8.2+mc26.4-universal.jar`
- **26.3** — `HideYourArmor-1.7.2+mc26.3-universal.jar`
- **26.1.2, 26.2** — `HideYourArmor-1.7.2+mc26.1.2-universal.jar`

### General Compatibility
- Armor trim mods
- Shader / rendering mods
- Server-side only mods (no server installation required for local use)

## Requirements

- Minecraft 26.4 (`1.8.2`) or 26.1.2 / 26.2 / 26.3 (`1.7.2` — download the matching JAR above)
- Fabric Loader 0.20.0+ (for 26.4; 0.19.5+ for 26.3; 0.19.3+ for 26.1.2–26.2) + Fabric API, or NeoForge 26.4.0.0-beta+ (for 26.4; 26.3+ for 26.3; 26.1.2+ for 26.1.2–26.2)
- Java 25+

## Notes

- This is a **client-side only** mod — no server installation required
- Your visibility settings are purely visual — armor still provides full protection regardless of opacity
- Settings are stored locally in `config/hidearmor.json`
- Compatible with multiplayer — other modded clients will see your settings when both they and the server have the mod installed
