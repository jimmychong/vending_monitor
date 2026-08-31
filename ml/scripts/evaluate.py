#!/usr/bin/env python3
"""Evaluate pickleball detector — emphasis on ball recall."""

from __future__ import annotations

import argparse
import json
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--model", type=Path, required=True, help="Path to best.pt")
    parser.add_argument("--data", type=Path, required=True, help="Path to data.yaml")
    parser.add_argument("--imgsz", type=int, default=960)
    parser.add_argument("--output", type=Path, default=Path("models/eval_report.json"))
    args = parser.parse_args()

    from ultralytics import YOLO

    model = YOLO(str(args.model))
    metrics = model.val(data=str(args.data), imgsz=args.imgsz, split="test")

    report = {
        "precision": float(metrics.box.mp),
        "recall": float(metrics.box.mr),
        "mAP50": float(metrics.box.map50),
        "mAP50-95": float(metrics.box.map),
        "notes": (
            "For sports tracking, RECALL is more important than mAP alone. "
            "Review false negatives on fast/blurred balls."
        ),
    }

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2))
    print(json.dumps(report, indent=2))
    print(f"\nReport saved to {args.output}")


if __name__ == "__main__":
    main()
