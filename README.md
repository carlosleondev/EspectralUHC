# EspectralUHC

A plugin designed to host UHC games for the [Espectral](https://espectral.online/) server.

[![Discord](https://img.shields.io/discord/899740810956910683?color=7289da&logo=Discord&label=Discord&style=flat-square)](https://discord.gg/espectral-648307511648321536)

## Permissions

Below is a table outlining permissions along with their corresponding group assignments.

| Permission               | Detail                                                                                         | Group  |
|--------------------------|------------------------------------------------------------------------------------------------|--------|
| espectral.host.bypass    | Allows bypassing necessary conditions (recommended).                                          | Host   |
| espectral.host.revive    | Grants the ability to revive other players or perform scattering.                              | Host   |
| espectral.host.lobby     | Enables generating, destroying, or modifying the lobby.                                        | Host   |
| espectral.host           | Includes commands, menus, etc. Its use is recommended.                                          | Host   |
| espectral.host.world     | Still in development (Modifies the server.properties seed)                                      | Host   |
| espectral.player.color   | Enables chatting with colored text.                                                             | Player |
| espectral.player.spectator| Allows spectating upon death (can be configured for all players).                               | Player |
| espectral.player.fly     | Grants flying ability in the lobby.                                                             | Player |
| espectral.player.rider   | Allows riding other players in the lobby.                                                       | Player |
| espectral.player.sound   | Activates death sounds upon dying.                                                              | Player |
| espectral.player.abstractMenu    | Permits accessing the configuration abstractMenu (sounds, mounts, etc.).                                | Player |
| espectral.team.color     | Enables setting a custom color for the team.                                                    | Team   |
| espectral.*              | All necessary permissions will be validated without requiring OP status.                        |        |

## Comandos
The command usage can be found in `lang_en.conf`.

`(not required)` `[required]` `<command parameters>`.

### Commands for Hosters

| Command                 | Description                                                  |
|-------------------------|--------------------------------------------------------------|
| /uhc host               | You become the host and are placed in the ``<uhc:host>`` placeholder |
| /uhc abstractMenu               | Access the configuration abstractMenu                                 |
| /uhc lobby              | Regenerate and teleport all players to the lobby              |
| /uhc info               | View detailed UHC information (modifiable in lang_es.conf)   |
| /uhc start              | Start UHC (minimum number of teams specified in uhc.conf)    |
| /uhc stop               | Stop UHC                                                     |

### Revive Commands

| Command                 | Description                                                  |
|-------------------------|--------------------------------------------------------------|
| /revive <player/team> [player] | Revive a player (with or without a team, with data stored in cache, etc.) |

### Team Commands

| Command                 | Description                                                  |
|-------------------------|--------------------------------------------------------------|
| /team create [name] (color) | Create a team                                              |
| /team invite [player]   | Invite a player to your team                                 |
| /team recolor           | Change team color                                            |
| /team rename            | Rename a team                                                |
| /team disband           | Disband a team                                               |
| /team kick [player]     | Kick a player from the team                                   |
| /team add [team]        | Accept a player into a team                                  |
| /team deny              | Ignore an invitation to join a team                           |
| /team leave             | Leave the team (if you're a captain, use /team disband)       |
| /team inv               | Team inventory (disabled by default)                          |
| /team rigged [name] [color] | Create a rigged team                                      |
| /team force-add [team] [player] | Forcefully add a player to a team                       |
| /team force-delete      | Delete a team forcefully                                      |
| /team force-kick        | Forcefully kick a player from a team                          |

### Chat Commands

| Command                 | Description                                                  |
|-------------------------|--------------------------------------------------------------|
| /chat (team/global)     | Toggle between team and global chat                           |

### Player Commands

| Command                 | Description                                                  |
|-------------------------|--------------------------------------------------------------|
| /fly                    | Enable flying                                                |
| /glow                   | Enable glowing                                               |
| /rode                   | Enable riding                                                |
| /user                   | Access user abstractMenu                                             |

## Placeholders

The plugin utilizes [Minimessage](https://docs.advntr.dev/minimessage/format.html) for its components, employing the following placeholders internally:

- `<argument:n>` -> where 'n' is a number. For example: `player.message: "Hello <argument:0>, welcome to UHC."` (Here, `argument:0` represents the player's name, contextualized within the message to be delivered).

- `<argument:value>` -> The classes UHC, UhcPlayer, and UhcTeam have their own internal placeholders. Below is a list for each:

**Player:**
- `<player:uuid>`
- `<player:username>`
- `<player:team_id>`
- `<player:is_life>`
- `<player:kills>`

**Team:**
- `<team:name>`
- `<team:icon>`
- `<team:captain>`
- `<team:members>`
- `<team:kills>`
- `<team:size>`

**UHC:**
- `<uhc:id>`
- `<uhc:host>`
- `<uhc:current_chapter>`
- `<uhc:duration_chapter>`
- `<uhc:pvp_chapter>`
- `<uhc:final_chapter>`
- `<uhc:alive_teams>`
- `<uhc:task_id>`
- `<uhc:stage>`

For scoreboard creation, specific placeholders are utilized:

- `<host>`
- `<life_players>`
- `<player_health>`
- `<player_name>`
- `<team_max_size>`
- `<friendly_fire>`
- `<team_creation>`
- `<final_chapter>`
- `<pvp_chapter>`
- `<health_chapter>`
- `<chapter>`
- `<chapter_time>`
- `<chapter_left>`
- `<world_border>`
- `<player_kills>`
- `<team_name>`
- `<team_icon>`
- `<team_color>`
- `<team_kills>`
- `<team_captain>`
- `<team_size>`
- `<team_life>`

For enhanced functionality, it is recommended to use the [MiniPlaceHolder](https://modrinth.com/plugin/miniplaceholders) plugin.