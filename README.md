# Jett's Movement Menu

Standalone Android mod menu overlay app. Black/white icy GUI with animated snow.

**Package:** `com.playgilla.gilla`

## Features

- **Hand Velocity Booster** — adjustable multiplier (default 3.0x, up to 10x)
- **Pull Mod** — directional pull force with speed multiplier
- **FOV Control** — field of view override with quick presets (90/120/150/MAX)
- **Icy Theme** — animated snowfall particles + icicle drip effects
- **Floating Button** — tap the "J" button to toggle menu on/off
- **Persistent Settings** — all values saved between sessions
- **Overlay** — floats over any app via SYSTEM_ALERT_WINDOW

## Install

1. Download the APK from GitHub Actions artifacts (or build locally)
2. Enable "Install from unknown sources" on your device
3. Install the APK
4. Launch "Jett's Menu" — grant overlay permission when prompted
5. Tap the floating "J" button to open/close the menu

## Build Locally

```bash
chmod +x gradlew
./gradlew assembleDebug
# APK at app/build/outputs/apk/debug/app-debug.apk
```

## Build via GitHub Actions

Push to `main` — the workflow builds both debug and release APKs and uploads them as artifacts.

## Controls

| Element | Action |
|---------|--------|
| "J" floating button | Toggle menu visibility |
| Tab buttons | Switch between Movement / FOV |
| Toggle switches | Enable/disable features |
| Sliders | Drag to adjust values |
| Preset buttons | Quick FOV presets |
