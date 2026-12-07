# Smite

A Paper 1.21.11 plugin that adds:

- `/smite`: calls down a lightning bolt that then explodes with 100x TNT power.
- `/goon`: sets off an all-white firework burst from a player that sprays only in the direction they're facing. It's cosmetic and does no damage.

## Download

Download [`Smite-1.1.0.jar`](Smite-1.1.0.jar) and put it in your server's `plugins/` folder, then restart the server.

## Usage (ops only)

- `/smite`: smite the block you're looking at (up to 300 blocks away)
- `/smite <player>`: smite a player (also works from the console)
- `/goon <player>`: white firework burst in front of that player. Leave out the name to target yourself.

Permissions: `smite.use` for `/smite` and `smite.goon` for `/goon`. Both go to ops by default.

## Config (`plugins/Smite/config.yml`)

| Key | Default | Meaning |
|---|---|---|
| `power` | `400.0` | Explosion power. TNT is 4.0. |
| `max-distance` | `300` | How far `/smite` can target |
| `fire` | `true` | Set fires |
| `break-blocks` | `true` | Destroy blocks |

Power 400 is enormous and can freeze the server for several seconds.

## Build

```
gradle build
```
