#!/usr/bin/env python3
"""Split dataset by video session to avoid data leakage."""

from __future__ import annotations

import argparse
import random
import shutil
from pathlib import Path


def split_sessions(
    images_root: Path,
    labels_root: Path,
    output_root: Path,
    train_ratio: float = 0.7,
    val_ratio: float = 0.2,
    seed: int = 42,
) -> None:
    sessions = sorted({p.name.split("_")[0] for p in images_root.glob("**/*.jpg")})
    if not sessions:
        sessions = sorted({p.parent.name for p in images_root.glob("**/*.jpg")})
    if not sessions:
        raise RuntimeError(f"No images found under {images_root}")

    rng = random.Random(seed)
    rng.shuffle(sessions)
    n = len(sessions)
    n_train = max(1, int(n * train_ratio))
    n_val = max(1, int(n * val_ratio)) if n > 2 else 0
    train_sessions = set(sessions[:n_train])
    val_sessions = set(sessions[n_train : n_train + n_val])
    test_sessions = set(sessions[n_train + n_val :])

    for split_name, session_set in [
        ("train", train_sessions),
        ("val", val_sessions),
        ("test", test_sessions),
    ]:
        for session in session_set:
            for img in images_root.glob(f"**/{session}*.jpg"):
                rel = img.relative_to(images_root)
                label = labels_root / rel.with_suffix(".txt")
                dst_img = output_root / "images" / split_name / img.name
                dst_lbl = output_root / "labels" / split_name / img.with_suffix(".txt").name
                dst_img.parent.mkdir(parents=True, exist_ok=True)
                dst_lbl.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(img, dst_img)
                if label.exists():
                    shutil.copy2(label, dst_lbl)

    print(f"Sessions: {n} | train={len(train_sessions)} val={len(val_sessions)} test={len(test_sessions)}")
    print(f"Output: {output_root}")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dataset", type=Path, default=Path("dataset"))
    parser.add_argument("--train-ratio", type=float, default=0.7)
    parser.add_argument("--val-ratio", type=float, default=0.2)
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    split_sessions(
        images_root=args.dataset / "images" / "raw",
        labels_root=args.dataset / "labels" / "raw",
        output_root=args.dataset,
        train_ratio=args.train_ratio,
        val_ratio=args.val_ratio,
        seed=args.seed,
    )


if __name__ == "__main__":
    main()
