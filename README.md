# Nopp

**[简体中文](README.zh-CN.md) | English**

**Nopp** is an original, multi-version Minecraft anticheat for Paper/Spigot servers. It is written from scratch (no Grim / NoCheatPlus / Vulcan code) and designed to detect modern cheats behind a protocol translator such as **ViaVersion**: the plugin itself runs on a 1.8.8 server and keeps detecting clients from 1.8 all the way up to 26.x.

- **Movement simulation** - a pure vanilla-physics predictor (jump 0.42, gravity 0.08, air drag 0.98, friction 0.91/0.6) instead of a naive per-packet speed limit.
- **Anti-spoof ground truth** - a client that keeps rising while claiming to stand (`onGround=true`) is treated as airborne, so a vanilla-fly cannot reset the gravity simulation.
- **Latency-robust detection** - net-displacement windows replace per-packet delta comparisons, so packet reordering behind a 2-second RTT (ViaVersion) no longer produces false positives.
- **Server-crash protection** - impossible coordinates (NaN / Infinity / out-of-bounds) and packet floods are punished immediately (kick, optional IP ban).
- **Setback** - confirmed violations pull the player back to the last valid position instead of only alerting.

## Supported versions

- **Server**: Paper/Spigot **1.8.8** (compile target; loads on 1.8 and up because only 1.8-era API symbols are referenced and newer APIs are reached by reflection).
- **Clients**: **1.8 - 26.x** through ViaVersion (or a similar translator). The core movement constants are stable across every supported client, so the same detection applies to all of them.

## Checks (24)

Movement: `speed-a`, `speed-b`, `fly`, `nofall`, `velocity`, `step`, `scaffold`, `vclip`, `jesus`, `strafe`, `groundspoof`, `airspeed`, `verticalmotion`, `bhop`.
Combat: `reach`, `killaura`, `aim`, `autoclicker`.
Player: `badpackets`, `timer`, `fastbreak`, `fastplace`.
Exploit: `crash`, `flood`.

## Requires a main anticheat

> **Nopp is an add-on / supplementary layer, not a standalone anticheat.** It is designed to be used **together with a main anticheat** (for example Grim, NoCheatPlus, or your own primary anticheat). Nopp layers movement simulation, anti-ground-spoof ground truth, latency-robust net-displacement detection, setbacks and immediate crash protection **on top of** the main anticheat's broader coverage. Do not run it as a replacement for a full anticheat.

## Requirements

- Java **21** to build (the jar targets Java 8).
- **PacketEvents** plugin (external runtime dependency, version 2.15.x) on the server.

## Build

```bash
gradle jar
# output: build/libs/Nopp.jar
```

- Gradle **9.9.3**, JDK **21**, `--release 8`.
- `compileOnly`: `spigot-api 1.8.8-R0.1-SNAPSHOT`, `packetevents-api 2.15.1`, `gson 2.10.1`.
- PacketEvents is **not shaded**; the server must provide it (`depend: [packetevents]`).

## Install

1. Put `packetevents` and `Nopp.jar` into the server `plugins/` folder.
2. Start the server. `config.yml` is created in `plugins/Nopp/`.
3. Verify with `/nopp checks <player>`.

## Commands

```
/nopp alerts              toggle alert output (permission nopp.alerts)
/nopp info                plugin and server information
/nopp checks [player]     list checks and cumulative violation counts
/nopp reset [player]      reset violation levels
/nopp reload              reload config.yml and re-register the checks
/nopp setback <player>    pull the player back to the last valid position
/nopp punish <player>     manually punish a player
/nopp debug <player>      live exemption / movement diagnostics
```

## Configuration highlights (`config.yml`)

- `checks.*.enabled` - enable/disable each of the 24 checks.
- `setback` / `min-vl-to-setback` - pull-back behaviour on confirmed violations.
- `immediate-punish` - when `true`, the crash/flood classes also run the `immediate-punish-commands` (kick + IP ban) instead of a plain kick.
- `flood-max-packets` / `flood-seconds` - packet-flood detection thresholds.
- `exempt.velocity-ticks` - how long a server-applied knockback keeps the velocity exemption.
- `movement-tolerance` / `ping-tolerance` - base and latency allowance (ping part is capped).

## Design notes

- `net.nopp.ac.util.Physics` centralises the vanilla constants and gives the version checkpoints (swimming 1.13+, elytra 1.9+, climbing 1.14+) so no check hard-codes a version-specific value.
- `net.nopp.ac.util.Mat` / `Potions` resolve post-1.8 materials and potion effects **by name**, so the jar compiles against the 1.8 API yet understands newer ones at runtime.
- The movement core (`MovementProcessor`) computes a robust `realGround` flag (onGround + floor below + not a sustained rise) and a pure physics vertical prediction, then feeds the checks.
- Speed/AirSpeed/Fly use **net displacement over a window**; under high latency a reordered packet cancels out while a sustained cheat direction accumulates.

## License

This project is released into the **public domain** under [The Unlicense](https://unlicense.org) (unlike Grim / NoCheatPlus which use GPL-3.0). You may copy, modify, publish, use, sell or distribute it for any purpose, commercial or not, without restriction.
