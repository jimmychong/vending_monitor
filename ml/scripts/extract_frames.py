#!/usr/bin/env python3
"""Extract frames from pickleball match videos for dataset creation."""

from __future__ import annotations

import argparse
import hashlib
from pathlib import Path

import cv2


def frame_hash(frame) -> str:
    small = cv2.resize(frame, (32, 32))
    return hashlib.md5(small.tobytes()).hexdigest()


def extract_frames(input_path: Path, output_dir: Path, fps: float) -> int:
    output_dir.mkdir(parents=True, exist_ok=True)
    cap = cv2.VideoCapture(str(input_path))
    if not cap.isOpened():
        raise RuntimeError(f"Cannot open video: {input_path}")

    video_fps = cap.get(cv2.CAP_PROP_FPS) or 30.0
    interval = max(1, int(round(video_fps / fps)))
    seen_hashes: set[str] = set()
    saved = 0
    frame_idx = 0

    while True:
        ret, frame = cap.read()
        if not ret:
            break
        if frame_idx % interval == 0:
            h = frame_hash(frame)
            if h not in seen_hashes:
                seen_hashes.add(h)
                out_path = output_dir / f"{input_path.stem}_{saved:06d}.jpg"
                cv2.imwrite(str(out_path), frame, [cv2.IMWRITE_JPEG_QUALITY, 95])
                saved += 1
        frame_idx += 1

    cap.release()
    return saved


def main() -> None:
    parser = argparse.ArgumentParser(description="Extract frames from pickleball video")
    parser.add_argument("--input", required=True, type=Path, help="Input video file")
    parser.add_argument("--output", required=True, type=Path, help="Output directory for frames")
    parser.add_argument("--fps", type=float, default=5.0, help="Target extraction FPS (default: 5)")
    args = parser.parse_args()

    count = extract_frames(args.input, args.output, args.fps)
    print(f"Extracted {count} unique frames to {args.output}")


if __name__ == "__main__":
    main()
