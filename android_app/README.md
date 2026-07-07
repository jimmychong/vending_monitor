# Vending Inventory Monitor

Android prototype for vending machine shelf inventory monitoring using **CameraX** + **ML Kit Text Recognition** (on-device OCR).

## Features

- **Camera capture** — CameraX preview + still photo saved to app-internal storage
- **OCR** — Google ML Kit detects product names, prices, and labels offline
- **Counting heuristic** — Groups text by vertical shelf rows; counts price tags as quantity proxy
- **Results UI** — Photo preview, per-row counts, and detected text with bounding boxes

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Physical Android device with camera (API 24+, recommended API 30+)
- No API keys or backend required

## Build & Run

1. Open Android Studio → **File → Open** → select this project folder
2. Wait for Gradle sync (Android Studio will download the Gradle wrapper if needed)
3. Connect a device or start an emulator with camera support
4. **Run** the `app` configuration

### Command line

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If `gradlew` is missing, generate it from Android Studio or run:

```bash
gradle wrapper --gradle-version 8.7
```

## How it works

```
Camera Screen → capture JPEG → Results Screen
                                    ↓
                              ML Kit OCR (offline)
                                    ↓
                         Group text by Y-position (3 rows)
                                    ↓
                    Count $X.XX price tags per row
```

### Counting logic (MVP)

This is a **proof of concept**, not production inventory accuracy:

1. ML Kit returns text lines with bounding boxes
2. Image height is split into 3 horizontal bands (shelf rows)
3. Each band counts items where text matches a price pattern (`$1.50`, `2.99`)
4. If no prices in a row, non-trivial text labels are counted instead

Tune `sectionCount` in `ScanInventoryUseCase` or improve grouping in `InventoryCounter.kt`.

## Project structure

```
app/src/main/java/com/vending/inventory/
├── data/           PhotoRepository, OcrRepository
├── domain/         InventoryCounter, ScanInventoryUseCase
├── ui/
│   ├── camera/     Screen 1 — CameraX viewfinder
│   └── results/    Screen 2 — OCR results list
└── MainActivity.kt
```

## Tech stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean-ish layers |
| DI | Hilt |
| Camera | CameraX 1.3.4 |
| OCR | ML Kit Text Recognition 16.0.1 |
| Min/Target SDK | 24 / 34 |

## Limitations (expected for prototype)

- OCR accuracy depends on lighting, angle, and label font
- Price-regex counting ≠ true stock levels (duplicate labels, empty slots)
- No persistence of scan history (easy to add via Room)
- Emulator camera quality is poor — use a real device

## License

Prototype / internal use.
