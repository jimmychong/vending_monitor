#!/usr/bin/env python3
"""Generate a QR code pointing to the latest GitHub Release download page."""

from __future__ import annotations

import argparse
import os
import sys


def latest_release_url(repo: str) -> str:
    return f"https://github.com/{repo}/releases/latest"


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Generate a QR code for the latest GitHub Release download page.",
    )
    parser.add_argument(
        "-o",
        "--output",
        default="release-qr.png",
        help="Output image path (default: release-qr.png)",
    )
    parser.add_argument(
        "-r",
        "--repo",
        default=os.environ.get("GITHUB_REPO", "jimmychong/vending_monitor"),
        help="GitHub repository in owner/name form (default: GITHUB_REPO env or jimmychong/vending_monitor)",
    )
    args = parser.parse_args()

    try:
        import qrcode
    except ImportError:
        print(
            "Missing dependency: install with `pip install qrcode[pil]`",
            file=sys.stderr,
        )
        return 1

    url = latest_release_url(args.repo)
    qr = qrcode.QRCode(
        version=1,
        error_correction=qrcode.constants.ERROR_CORRECT_M,
        box_size=10,
        border=4,
    )
    qr.add_data(url)
    qr.make(fit=True)

    img = qr.make_image(fill_color="black", back_color="white")
    img.save(args.output)

    print(f"URL: {url}")
    print(f"QR code saved to: {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
