# ML Training Pipeline — Pickleball Ball Detection

Phase 2 training environment. **The Android app does NOT include training code.**

## License Decision

See [LICENSE_DECISION.md](LICENSE_DECISION.md).

**Summary:**
- **Training** (`ml/training/`): Ultralytics YOLO (AGPL-3.0) — runs offline on your machine/cloud only
- **Android inference**: TensorFlow Lite runtime (Apache 2.0) — safe for commercial apps
- **Model weights**: Your trained `.tflite` file — you own the weights

Ultralytics is **never** linked into the Android APK.

## Directory Structure

```
ml/
├── dataset/
│   ├── data.yaml           # Dataset config template
│   ├── images/             # Extracted frames (gitignored)
│   └── labels/             # YOLO bbox labels (gitignored)
├── scripts/
│   ├── extract_frames.py   # Video → frames
│   ├── evaluate.py         # Metrics + recall report
│   └── split_by_session.py # Session-based train/val/test split
├── training/
│   └── train.py            # Train YOLO model
├── export/
│   └── export_tflite.py    # Export to TFLite for Android
├── models/                 # Trained weights (gitignored)
├── requirements.txt
└── README.md
```

## Quick Start

```bash
cd ml
python -m venv venv
source venv/bin/activate
pip install -r requirements.txt

# 1. Extract frames from match videos
python scripts/extract_frames.py --input ../videos/match1.mp4 --output dataset/images/match1 --fps 5

# 2. Annotate with Roboflow / CVAT / Label Studio (YOLO format)
#    Export labels to dataset/labels/match1/

# 3. Split by video session (NOT random frames)
python scripts/split_by_session.py --dataset dataset

# 4. Train
python training/train.py --data dataset/data.yaml --model yolov8n.pt --epochs 100 --imgsz 960

# 5. Evaluate
python scripts/evaluate.py --model models/best.pt --data dataset/data.yaml

# 6. Export for Android
python export/export_tflite.py --model models/best.pt --output ../pickleball_app/app/src/main/assets/models/pickleball_detector.tflite
```

## Dataset Quality Loop

1. Record real pickleball videos (baseline, indoor/outdoor, varied lighting)
2. Extract frames (`extract_frames.py`)
3. Annotate pickleball bounding boxes
4. Train model
5. Evaluate (focus on **recall**, not just mAP)
6. Run on new videos → find missed detections
7. Add hard examples to dataset
8. Retrain and compare metrics

## Recording Guidelines

Capture from:
- Behind baseline (primary app angle)
- Indoor and outdoor courts
- Different lighting, court colors, ball colors
- Different phones, heights, distances, ball speeds

Include difficult cases:
- Motion blur, partial occlusion, near net/player/paddle
- Bright/dark backgrounds, court lines, lights, reflections

## Annotation

YOLO format — one `.txt` per image:

```
class_id center_x center_y width height
```

Single class: `0 = pickleball`

Tools (external, not in Android app):
- [Roboflow](https://roboflow.com) — recommended, exports YOLO + TFLite
- [CVAT](https://www.cvat.ai)
- [Label Studio](https://labelstud.io)

## Dataset Split

**Split by VIDEO SESSION**, not random frames:

| Session | Split |
|---------|-------|
| match1.mp4, match2.mp4 | train (70%) |
| match3.mp4 | val (20%) |
| match4.mp4 | test (10%) |

Use `scripts/split_by_session.py`.

## Input Resolution Benchmark

Start at 640, benchmark 960 and 1280:

```bash
python training/train.py --data dataset/data.yaml --model yolov8n.pt --epochs 50 --imgsz 640
python training/train.py --data dataset/data.yaml --model yolov8n.pt --epochs 50 --imgsz 960
```

Choose smallest resolution with acceptable **ball recall** on device.

## Android Model Placement

Copy exported model to:

```
pickleball_app/app/src/main/assets/models/pickleball_detector.tflite
```

Rebuild APK. App auto-switches from `MockBallDetector` → `YoloBallDetector` when model is present.

## Device Benchmark

Document on real devices:

| Device | Input Size | Inference FPS | Latency | Recall |
|--------|-----------|---------------|---------|--------|
| ... | 960 | ... | ... | ... |

Goal: **recall + temporal tracking + low latency**, not just mAP.
