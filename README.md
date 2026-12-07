This plugin requires **[ProtocolLib](https://github.com/dmulloy2/ProtocolLib)** to work! (a build that supports your server version)

Since 1.3.1 it needs a Paper (or Paper fork) server on 1.21.11 or newer, with Java 21 or newer. Your own hidden armor keeps its real item type (shown as a button through `item_model`, not drawn on your body), so anti-cheats that compare inventories, such as GrimAC, no longer resend the inventory in a loop. Clients older than 1.21.2 (through ViaBackwards) and Bedrock players (through Geyser) may still see their own armor; other players never see hidden armor.

# Hidden Armor
### Download:
[Modrinth](https://modrinth.com/plugin/hidden-armor) or [Spigot](https://www.spigotmc.org/resources/hidden-armor.100374).

### Features:
- Toggle armor visibility by using the /togglearmor command
- Armor can always be invisible when drinking an invisibility potion (Disabled by default, enable it in the config.yml)
- Some armor pieces can be ignored and not hidden by the plugin (Only leather armor is ignored by default, configurable)


### Commands and Permissions:
- /hiddenarmor <hide/show/toggle> - Changes the player's own armor visibility (hiddenarmor.toggle - Allowed to all players by default, you can change this in the config file)
- /hiddenarmor <hide/show/toggle> <player> - Changes other player's armor visibility (hiddenarmor.toggle.other)
- /hiddenarmor reload - Reloads the configuration (hiddenarmor.reload)
- /hiddenarmor help - Shows all available commands for the player
- /ha and /armor - Aliases for /hiddenarmor

### Metrics:
This plugin collects and sends anonymous data to bStats. This helps me to know how many servers and players are using it. You can disable this on the bStats config inside your plugins folder.

### Dependencies:
- [ProtocolLib](https://github.com/dmulloy2/ProtocolLib)

### Additional Info:
This is my first finished plugin, I initially made it for my private server with friends, and then decided to share it. 
