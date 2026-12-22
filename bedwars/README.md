# BedWars

A Spigot/Paper BedWars minigame plugin with an entirely in-game GUI setup
wizard — no YAML editing required to build a map.

## Build

```
mvn package
```

The jar is at `target/bedwars.jar`. Drop it into a Spigot/Paper 1.20.x
server's `plugins/` folder.

## Setting up an arena (as an op)

1. `/bw create <name>` (or `/bw` for a GUI if you have `bedwars.admin`).
2. `/bw setup <name>` opens the setup GUI:
   - **Set Lobby Spawn** — where players wait before the game starts.
   - **Manage Teams** — pick a team color, then set its spawn point and
     bed location by standing there and clicking.
   - **Manage Generators** — stand on a resource point and add an iron,
     gold, diamond or emerald generator; iron/gold can be tied to a team
     so their forge upgrade speeds it up.
   - **Manage Shop Points** — stand where you want a shop or upgrade
     villager to appear; they spawn automatically when a game starts.
   - Min players / max players per team are adjustable with +/- buttons.
   - The arena can only leave "Setup" once it has a lobby spawn and at
     least 2 fully-configured teams (spawn + bed each).
3. `/bw sethub` sets where players are returned to after a match.

## Playing

- `/bw join <name>` — join the lobby queue for an arena.
- `/bw leave` — leave your current game.
- `/bw list` — see open arenas and their player counts.

Once enough players join, a countdown starts automatically. During a
match:
- Break enemy beds to stop that team from respawning.
- Right-click the item shop villager for blocks/weapons/armor/potions,
  bought with iron/gold/diamond/emerald collected from generators.
- Right-click the upgrade villager to buy team-wide upgrades: forge
  speed, sharpened swords, reinforced armor, a heal pool near your bed,
  and traps that trigger on nearby enemies.
- You can only break blocks your team placed during the match (plus
  enemy beds) — the rest of the map is protected.

## Notes / known limitations

- One arena runs one game at a time (no parallel instances of the same
  arena).
- Team assignment is simple round-robin; there's no party/friend
  grouping.
- Maps aren't regenerated between games — build arenas so players can't
  permanently alter them in ways that matter (e.g. block regen plugins,
  or just accept some residual mess until a server restart/world reset).
