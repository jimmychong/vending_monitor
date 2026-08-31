# ML Licensing Decision — Pickleball Analyzer

## Requirement

The app may become commercial. Dependencies must not create unexpected distribution problems.

## Decision

| Component | Choice | License | In Android APK? |
|-----------|--------|---------|-----------------|
| Training framework | Ultralytics YOLOv8 | **AGPL-3.0** | **NO** — `ml/` only, offline |
| Mobile inference runtime | TensorFlow Lite | **Apache 2.0** | **YES** |
| Model weights | Custom trained `.tflite` | You own weights | **YES** (asset file) |
| ONNX Runtime (alternative) | Microsoft ONNX Runtime | **MIT** | Optional alternative |

## Why Not Ship Ultralytics in Android?

Ultralytics YOLO library is **AGPL-3.0**. Shipping it inside a commercial closed-source app requires either:
- Open-sourcing the entire app (AGPL copyleft), or
- Purchasing an Ultralytics Enterprise license

We avoid this by:
1. Training with Ultralytics **only** in the separate `ml/` Python environment
2. Exporting to **TensorFlow Lite** (`.tflite`)
3. Running inference with Google's **TFLite interpreter** (Apache 2.0) in Android

## Training vs Inference Separation

```
[Your GPU / Colab]          [User's Phone]
     ml/training/                Android App
     Ultralytics (AGPL)          TFLite (Apache 2.0)
           │                           │
           ▼                           ▼
      best.pt  ──export──►  pickleball_detector.tflite
```

The AGPL training code never touches the APK.

## Alternative Paths

If AGPL is unacceptable even for offline training:
- Train with **YOLOv5** (GPL-3.0 — same concern) or custom PyTorch detector
- Use **Roboflow Train** (commercial SaaS, exports TFLite)
- Use a permissively licensed backbone (MobileNet-SSD, EfficientDet-Lite via TF Model Garden)

## Commercial Checklist

- [x] Android deps: Apache 2.0 (TFLite, CameraX, Compose, Hilt)
- [x] No Ultralytics in `app/build.gradle.kts`
- [x] Model export documented in `ml/export/export_tflite.py`
- [ ] Legal review before commercial launch (recommended)

## References

- Ultralytics license: https://github.com/ultralytics/ultralytics/blob/main/LICENSE
- TensorFlow license: Apache 2.0
- ONNX Runtime license: MIT
