# Pickleball Analyzer — Android MVP

SwingVision-inspired pickleball recording & analysis app (proof of concept).

## Features (MVP)

- **Record** games from baseline via CameraX (1080p, up to 60 FPS)
- **Manual court calibration** — 4 draggable corner points + homography
- **Video analysis pipeline** — frame extraction → ball tracking → shot detection → speed estimation
- **Results overlay** — ball trajectory, shot type, estimated speed, mini court map
- **Session history** — Room database (no SharedPreferences)

## Tech Stack

| Layer | Tech |
|-------|------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Camera | CameraX (preview + video) |
| Playback | Media3 ExoPlayer |
| Persistence | Room |
| CV/ML | Mock detectors (YOLO integration point ready) |

## Project Structure

```
pickleball_app/
├── app/src/main/java/com/pickleball/analyzer/
│   ├── analysis/       VideoAnalyzer, ShotDetector, FrameExtractor
│   ├── camera/         CourtCoordinateTransformer, VideoRecordingManager
│   ├── data/           Room DB, repositories
│   ├── domain/model/   CourtCalibration, ShotEvent, AnalysisResult, ...
│   ├── presentation/   Compose screens + ViewModels
│   ├── tracking/       BallTracker, BallSpeedEstimator
│   ├── ui/             Theme, MiniCourtMap, VideoAnalysisOverlay
│   └── vision/         BallDetector, PlayerDetector, ShotClassifier
└── app/src/test/       Unit tests
```

## Build & Run

1. Open `pickleball_app/` in Android Studio
2. Sync Gradle
3. Connect physical device (camera required)
4. Run `app`

```bash
cd pickleball_app
./gradlew assembleDebug
./gradlew test
```

## User Flow

1. **Home** → Record Game
2. **Camera** → Calibration (4 court corners) → Start Recording → Stop
3. **Analysis** → automatic pipeline progress
4. **Results** → stats + video with overlay

## What's Mocked

| Component | Implementation | Notes |
|-----------|---------------|-------|
| `BallDetector` | `MockBallDetector` | Synthetic sine-wave ball path |
| `PlayerDetector` | `MockPlayerDetector` | Fixed baseline-center player |
| `ShotClassifier` | `HeuristicShotClassifier` | Court-position heuristic |
| `YoloBallDetector` | Stub | Ready for TFLite YOLO model |

## What's Real

- CameraX preview + MP4 recording
- Manual court calibration + perspective transform
- Kalman-style ball tracking smoothing
- Trajectory-based shot detection
- Court-coordinate speed estimation (labeled ESTIMATED)
- Compose overlay + mini court map
- Room session persistence
- Unit tests for core math/tracking

## Next Steps (Real ML)

1. Train YOLO model on pickleball dataset
2. Implement `YoloBallDetector.loadModel()` with TFLite
3. Replace `MockPlayerDetector` with YOLO person / MediaPipe Pose
4. Replace `HeuristicShotClassifier` with ML classifier
5. Optional: OpenCV for advanced homography refinement

## Configuration

```kotlin
// analysis/AnalysisConfig.kt
frameIntervalMs = 100L          // frame sampling rate
directionChangeThreshold = 0.08f
minShotIntervalMs = 800L
```

## License

Prototype / internal use.
