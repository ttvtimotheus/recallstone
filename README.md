# RecallStone Plugin

A Paper plugin for Minecraft 1.21.8 that provides craftable teleportation items with binding, warmup, cooldown, and safety features.

## Features

- **Craftable Teleport Items**: Create Recall Stones using Ender Pearls, Echo Shards, and Lodestone
- **Location Binding**: Right-click to bind a Recall Stone to your current location
- **Safe Teleportation**: Warmup countdown with particle effects and sounds
- **Cooldown System**: Prevents spam usage with configurable cooldown periods
- **Damage Cancellation**: Optionally cancel teleportation if player takes damage during warmup
- **Item Consumption**: Optionally consume the item on use
- **Permission System**: Fine-grained permissions for different player groups
- **Adventure API**: Rich text formatting with MiniMessage support

## Requirements

- **Server**: Paper 1.21.8 or compatible
- **Java**: Java 21 or higher
- **API**: Paper API 1.21.8-R0.1-SNAPSHOT

## Installation

1. Download the plugin JAR file
2. Place it in your server's `plugins/` directory
3. Restart your server
4. Configure the plugin by editing `plugins/RecallStone/config.yml`

## Building from Source

### Prerequisites
- Java 21 Development Kit (JDK)
- Apache Maven 3.6 or higher

### Build Steps
```bash
# Clone or download the source code
cd recallstone

# Build the plugin
mvn clean package

# The built JAR will be in target/recallstone-1.0.0.jar
```

### Running Tests
```bash
mvn test
```

## Configuration

Edit `plugins/RecallStone/config.yml` to customize the plugin behavior:

```yaml
cooldown-seconds: 120        # Cooldown time after teleportation
warmup-seconds: 3            # Warmup time before teleportation
cancel-on-damage: true       # Cancel teleport if player takes damage
consume-on-use: false        # Whether to consume the item on use

messages:
  bound: "<green>Recall Stone bound to %world% x %x% y %y% z %z%"
  no-bind: "<red>This Recall Stone is not bound"
  warmup: "<gray>Charging %seconds%s"
  teleported: "<green>Recalled"
  cooling: "<red>Cooldown %seconds%s remaining"
  canceled: "<red>Canceled"

titles:
  warmup: "Recall charging"
  teleported: "Recall"
```

## Crafting Recipe

Create a Recall Stone using this shaped recipe:

```
P E P
E S E
P E P

P = Ender Pearl
E = Echo Shard  
S = Lodestone
```

This yields 1 unbound Recall Stone.

## Usage

1. **Craft** a Recall Stone using the recipe above
2. **Bind** the stone by right-clicking while holding it at your desired location
3. **Teleport** by right-clicking the bound stone (after warmup completes)
4. **Check binding** using `/recall` while holding the stone

## Commands

- `/recall` - Shows binding information for held Recall Stone or displays help

## Permissions

- `recallstone.use` (default: true) - Allows using Recall Stone items
- `recallstone.give` (default: op) - Allows giving Recall Stone items to players

## Technical Details

### Thread Safety
- Uses Paper's `teleportAsync()` for safe cross-thread teleportation
- Properly handles async operations with main thread callbacks
- No static state leakage except for plugin instance getter

### Data Storage
- Uses PersistentDataContainer for item data storage
- Cooldowns stored in memory only (reset on restart)
- World coordinates stored as doubles for precision

### Performance
- Particle effects optimized with configurable point counts
- Event handlers registered only once during plugin enable
- Efficient UUID-based cooldown tracking

## Troubleshooting

### Plugin Won't Load
- Ensure you're running Paper 1.21.8 or compatible
- Check that Java 21+ is being used
- Verify the plugin JAR is not corrupted

### Items Don't Work
- Check that players have `recallstone.use` permission
- Ensure the item was crafted properly (should have "Recall Stone" name)
- Verify the binding location world still exists

### Teleportation Issues
- Confirm target location is safe and loaded
- Check for conflicting plugins that might block teleportation
- Verify console for any error messages

## Support

For issues, bugs, or feature requests, please check the server console for error messages and provide detailed reproduction steps.

## License

This plugin is provided as-is for educational and server use purposes.
