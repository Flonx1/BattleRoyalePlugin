# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased] - 2026-03-03

### Fixed
- Lobby spawn platform height is now dynamic based on highest terrain in the lobby area, preventing mountain intersections.
- Lobby spawn teleport now uses the computed lobby spawn location instead of a hardcoded Y-level.
- Safe-spawn validation now rejects all glass and glass pane blocks to prevent spawning on lobby glass.
- `world.safe-spawn.enabled` is now respected in spawn selection logic.
- `/br reload` now reloads language configuration through `ConfigManager.reload()`.

### Added
- New config options under `world`:
  - `lobby-min-y`
  - `lobby-clearance`
  - `lobby-height`
- New safe-spawn option:
  - `world.safe-spawn.avoid-glass`

### Notes
- Local compile could not be executed in this environment because Maven (`mvn`) is not available.
