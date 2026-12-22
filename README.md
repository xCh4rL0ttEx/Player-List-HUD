<img src="images/banner.png" alt="Player List HUD: a cleaner Tab list for Minecraft Java servers">

# Player List HUD

A Minecraft Java plugin for Paper servers. It tidies up the Tab list and adds a player menu with pages and search.

Players don't need to install anything.

## What it does

**Tab list**

- Server name and player count at the top
- Your ping and the server's TPS at the bottom
- Ranks in front of names, with the highest ranks first
- Sorted by name or by ping

<img src="images/tab-list.png" alt="The Tab list with ranks, ping and the player count">

**Player menu (`/players`)**

- A head for every player, with their ping
- 45 players on each page, so it still works when the Tab list is full
- Search by gamertag
- Updates while it's open

<img src="images/player-menu.png" alt="The player menu with a head for each player">

These pictures are drawn previews with made-up players, so it may look slightly different in the game.

Vanished players stay hidden from anyone who isn't allowed to see them.

## Installing

You need a [Paper](https://papermc.io) 26.3 server with Java 25.

1. Download the `.jar` from [Releases](https://github.com/xCh4rL0ttEx/Player-List-HUD/releases)
2. Put it in your server's `plugins` folder
3. Restart the server
4. Edit `plugins/PlayerListHUD/config.yml`, then run `/playerlisthud reload`

## Commands

| Command | What it does | Who can use it |
|---|---|---|
| `/players` | Opens the menu | Everyone |
| `/players <gamertag>` | Opens it with a search | Everyone |
| `/playerlisthud reload` | Reloads the config | Operators |

## Colours

Colours work in `server-name`, `header`, `footer` and `ranks`. Use names like `<gray>` or hex codes like `<#c084fc>`:

```yaml
server-name: "<#2e6f40>My <gray>Server"
```

## Ranks

Ranks are in `config.yml`, highest first. Give one to a player with the permission `playerlisthud.rank.<name>`, for example `playerlisthud.rank.vip`. Operators get the top rank.

## Building it

You need Java 25.

```
./gradlew build
```

The `.jar` will be in `build/libs`. GitHub also builds it after every change, and you can download it from the Actions tab.

## Good to know

- Another plugin that changes the Tab list, like TAB, will clash with this one
- Player heads and ping bars in the Tab list come from Minecraft itself

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

See [LICENSE](LICENSE) for what you can do with the code.
