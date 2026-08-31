#!/usr/bin/env python3
"""Train pickleball YOLO detector. Runs in ml/ only — NOT in Android."""

from __future__ import annotations

import argparse
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser(description="Train pickleball ball detector")
    parser.add_argument("--data", type=Path, required=True, help="Path to data.yaml")
    parser.add_argument("--model", type=str, default="yolov8n.pt", help="Base model")
    parser.add_argument("--epochs", type=int, default=100)
    parser.add_argument("--imgsz", type=int, default=960, help="Training image size")
    parser.add_argument("--batch", type=int, default=16)
    parser.add_argument("--device", type=str, default="0", help="CUDA device or 'cpu'")
    parser.add_argument("--project", type=str, default="models", help="Output project dir")
    parser.add_argument("--name", type=str, default="pickleball", help="Run name")
    args = parser.parse_args()

    from ultralytics import YOLO

    model = YOLO(args.model)
    results = model.train(
        data=str(args.data),
        epochs=args.epochs,
        imgsz=args.imgsz,
        batch=args.batch,
        device=args.device,
        project=args.project,
        name=args.name,
        patience=20,
        save=True,
        plots=True,
        # Small-object friendly augmentation
        hsv_h=0.015,
        hsv_s=0.7,
        hsv_v=0.4,
        degrees=5.0,
        translate=0.1,
        scale=0.5,
        shear=0.0,
        perspective=0.0005,
        flipud=0.0,
        fliplr=0.5,
        mosaic=1.0,
        mixup=0.0,
    )

    best = Path(args.project) / args.name / "weights" / "best.pt"
    print(f"\nTraining complete. Best model: {best}")
    print(f"Metrics: {results}")


if __name__ == "__main__":
    main()
