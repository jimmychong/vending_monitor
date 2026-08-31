# Device Benchmark Template — Pickleball Detector

Measure on real Android devices after deploying `pickleball_detector.tflite`.

| Device | SoC | Input Size | Inference FPS | Latency (ms) | Memory (MB) | Ball Recall* |
|--------|-----|-----------|---------------|--------------|-------------|--------------|
| Pixel 7 | Tensor G2 | 960 | TBD | TBD | TBD | TBD |
| Galaxy S23 | SD 8 Gen 2 | 960 | TBD | TBD | TBD | TBD |

*Recall measured on held-out test video sessions, not just mAP.

## How to measure

1. Enable **Debug** on Camera screen
2. Record inference FPS and latency from debug overlay
3. Run analysis on test videos, count missed ball frames vs ground truth

## Goals

- Inference: ≥ 10 FPS on mid-range device
- Latency: < 100 ms per frame
- Recall: minimize consecutive missed frames (> 3 breaks trajectory)
