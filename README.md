# CursePvpBot Plugin

A comprehensive Minecraft plugin that creates an NPC bot for PvP practice with a custom enchantment GUI interface.

## Features

### 🎮 Bot Functionality
- **NPC Bot**: Summons a custom zombie NPC named "CursePvpBot"
- **Custom Skin**: Uses "marlowww" skin (configurable)
- **Unlimited Totems**: Bot carries totems in both hands with infinite effect
- **Smart AI**: Bot targets nearby players and uses various combat abilities
- **Shield System**: Bot can equip shields when under attack
- **Slow Falling**: Bot occasionally applies slow falling effect

### 🛡️ Enchantment GUI
- **Custom Interface**: "Mystic Steal GUI Store" with armor and enchantment books
- **Armor Pieces**: Netherite helmet, chestplate, leggings, and boots
- **Enchantment Books**: Protection IV, Blast Protection IV, Unbreaking III, Mending, Respiration III
- **Distance-based**: GUI closes automatically when player moves 25+ blocks away from bot

### ⚔️ Combat Features
- **High Health**: 40 HP (configurable)
- **Full Netherite Armor**: With Protection IV and Unbreaking III
- **Combat Abilities**: Regeneration, Speed, and Strength effects
- **Totem Effects**: Infinite totem protection with particle effects

## Commands

### Primary Commands
- `/bot` - Opens the enchantment GUI
- `/summonbot` - Summons CursePvpBot at your location
- `/summonbot amethyst` - Summons bot using an amethyst shard (consumes the item)

### Permissions
- `cursepvpbot.use` - Allows using the /bot command (default: true)
- `cursepvpbot.summon` - Allows summoning bots (default: op)

## Installation

### Requirements
- **Minecraft Version**: 1.21.1 (Paper/Spigot/Bukkit)
- **Java Version**: 8+ (recommended 17+)
- **Build Tool**: Maven

### Building the Plugin

1. **Clone/Download** the source code
2. **Navigate** to the plugin directory:
   ```bash
   cd CursePvpBot
   ```
3. **Build with Maven**:
   ```bash
   mvn clean package
   ```
4. **Locate the JAR**: The built plugin will be in `target/cursepvpbot-1.0.0.jar`

### Server Installation

1. **Copy** the JAR file to your server's `plugins/` folder
2. **Restart** your server
3. **Configure** the plugin by editing `plugins/CursePvpBot/config.yml`

## Configuration

The plugin creates a `config.yml` file with the following settings:

### Bot Settings
```yaml
bot:
  health: 40.0                    # Bot health
  movement_speed: 0.3             # Bot movement speed
  gui_close_distance: 25          # Distance before GUI closes
  despawn_distance: 50            # Distance before bot despawns
  name: "&c&lCursePvpBot"         # Bot display name
  skin_name: "marlowww"           # Bot skin name
```

### GUI Settings
```yaml
gui:
  title: "&6&lMystic Steal GUI Store"  # GUI title
  enchant_sounds: true                  # Enable enchantment sounds
  enchantments:                         # Enchantment levels
    protection: 4
    blast_protection: 4
    unbreaking: 3
```

### Combat Settings
```yaml
combat:
  unlimited_totems: true          # Enable infinite totems
  enable_shields: true            # Enable shield functionality
  shield_duration: 60             # Shield duration (ticks)
  slow_falling: true              # Enable slow falling ability
```

## Usage Guide

### Summoning a Bot
1. Use `/summonbot` to spawn the bot at your location
2. Or use `/summonbot amethyst` with an amethyst shard in your inventory

### Using the GUI
1. Use `/bot` command to open the enchantment interface
2. Click on armor pieces to receive fully enchanted gear
3. The GUI will close automatically if you move too far from the bot

### PvP Practice
1. Attack the bot to practice combat
2. The bot will fight back using various abilities
3. Bot has infinite totems and will not die permanently
4. Bot despawns if you go more than 50 blocks away

## Technical Details

### File Structure
```
CursePvpBot/
├── src/main/java/com/cursepvp/
│   ├── CursePvpBot.java      # Main plugin class
│   ├── BotManager.java       # Bot creation and AI
│   └── GUIManager.java       # GUI handling
├── src/main/resources/
│   ├── plugin.yml            # Plugin configuration
│   └── config.yml            # User settings
├── pom.xml                   # Maven build file
└── README.md                 # This file
```

### Dependencies
- **PaperMC API**: 1.21.1-R0.1-SNAPSHOT
- **Java**: 8+ (recommended 17+)
- **Maven**: 3.6+

### Bot Behavior
- **Targeting**: Finds nearest player within 20 blocks
- **Abilities**: 10% chance every 0.5 seconds to use special ability
- **Shield**: Equipped when taking damage for 3 seconds
- **Totem Effect**: Prevents death and gives regeneration + absorption

## Troubleshooting

### Common Issues

**Plugin won't load:**
- Check console for errors
- Ensure Java 17+ is installed
- Verify server version compatibility (1.19+)

**Bot won't summon:**
- Check permissions (`cursepvpbot.summon`)
- Ensure sufficient space at spawn location
- Check server console for errors

**GUI not working:**
- Verify `/bot` command permissions
- Ensure you're within range of a bot (25 blocks)
- Check if inventory is full

### Support
For issues and support:
1. Check the server console for error messages
2. Verify plugin and server versions
3. Review configuration settings
4. Test with default configuration

## Changelog

### Version 1.0.0
- Initial release
- Bot summoning with custom AI
- Enchantment GUI system
- Configuration system
- Distance-based GUI management
- Infinite totem functionality
- Shield and ability system

## License

This plugin is provided as-is for educational and server use. Feel free to modify and adapt for your needs.

## Credits

- **Developer**: Your Name
- **Bot Skin**: marlowww
- **Inspired by**: Mystic Steal GUI design

---

*Made for Minecraft PvP practice and server enhancement*
