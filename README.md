# Smite

A Paper 1.21.11 plugin that adds `/smite`. It calls down a lightning bolt that then explodes with 100x TNT power.

## Download

Download [`Smite-1.0.0.jar`](Smite-1.0.0.jar) and put it in your server's `plugins/` folder, then restart the server.

## Usage (ops only, permission `smite.use`)

- `/smite`: smite the block you're looking at (up to 300 blocks away)
- `/smite <player>`: smite a player (also works from the console)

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
