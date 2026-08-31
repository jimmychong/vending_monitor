#!/usr/bin/env python3
"""Export trained YOLO model to TFLite for Android inference."""

from __future__ import annotations

import argparse
import shutil
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--model", type=Path, required=True, help="Path to best.pt")
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("../pickleball_app/app/src/main/assets/models/pickleball_detector.tflite"),
    )
    parser.add_argument("--imgsz", type=int, default=960)
    args = parser.parse_args()

    from ultralytics import YOLO

    model = YOLO(str(args.model))
    export_path = model.export(format="tflite", imgsz=args.imgsz, int8=False, nms=True)

    export_file = Path(str(export_path))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(export_file, args.output)

    print(f"Exported TFLite model to: {args.output}")
    print(f"Input size: {args.imgsz}x{args.imgsz}")
    print("Copy this file into Android assets and rebuild the APK.")


if __name__ == "__main__":
    main()
