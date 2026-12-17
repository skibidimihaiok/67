# SusChunk Detector

Paper/Purpur admin plugin for Minecraft 1.21.11. Requires Java 21.

## Build
GitHub Actions builds the plugin automatically on push. You can also run `mvn package`.
The JAR is produced at `target/SusChunkDetector-1.0.0.jar`.

## Install
Download the JAR from the Actions artifact, put it in `plugins/`, then restart.

## Commands
- `/suschunk` — open the dark themed admin dashboard.
- `/suschunk scan [radius]` — scan around your current chunk.
- `/suschunk reload` — reload config.

Permission: `suschunk.admin` (OP by default).

## Detection
Server-side heuristic scoring of underground storage, spawners, automation blocks, utility blocks and redstone components. A high score is a review signal, not proof of a player base. Natural structures and public farms can create false positives. Scan only worlds/areas you are authorized to inspect. This does not bypass AntiESP or AntiFreecam.

Settings are in `plugins/SusChunkDetector/config.yml`.
