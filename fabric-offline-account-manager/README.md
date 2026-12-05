# Trigger Alt Manager (Minecraft 1.21.4)

A client-side Fabric mod that manages **local offline profile names**.

## Features
- Adds an **Alt Manager** button to the Minecraft title screen.
- Add profile names (3–16 characters: letters, numbers and underscore).
- Select a saved name as the current local client profile.
- Delete saved profiles.
- Persists the profile list in `.minecraft/config/trigger-alt-manager.txt`.
- Does not collect, store, or request Microsoft/Mojang passwords or access tokens.

## Important
Selecting a profile creates a local offline session with an offline UUID and an empty access token. This is useful for local testing, single-player, and servers that explicitly allow offline-mode clients. It does **not** authenticate an account and cannot access online-mode servers or Realms.

Changing the local session does not hot-reload every game subsystem. Restart Minecraft after switching if skins, profile keys, or other session-dependent features appear stale.

## Build
Requires JDK 21 and Gradle 8.11 or a compatible Gradle installation.

```sh
cd fabric-offline-account-manager
gradle build
```

The mod jar is created in `build/libs/`.

This is a standalone 1.21.4 project inside the repository. The existing root project targets Minecraft 1.16.5 and is intentionally left untouched.
