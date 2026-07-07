#!/usr/bin/env python3
"""
Vending Machine Inventory Monitor - Backend Analyzer
Usage: python analyzer.py <image_path>
- Uses pytesseract/OpenCV for OCR
- Counts text regions as proxy for products
- Logs results
- Exports counts for Telegram sending
"""
import sys
import json
import datetime
from pathlib import Path
from collections import defaultdict

ROOT = Path('/Users/jimmychong/.hermes/vending_monitor')
DATA = ROOT / 'backend'
DATA.mkdir(exist_ok=True)
LOG_FILE = DATA / 'inventory_log.json'
THRESHOLD = 3  # alert threshold per section

# User-configurable shelf sections (image height fractions)
SECTIONS = {
    'top_shelf':    (0.00, 0.33),
    'middle_shelf': (0.33, 0.66),
    'bottom_shelf': (0.66, 1.00),
}

def detect_text_regions(image_path: str):
    """
    Detect text in image using pytesseract.
    Returns list of (text, x, y, w, h).
    """
    try:
        from PIL import Image
        import pytesseract
    except Exception as e:
        return [], f'pytesseract import failed: {e}'

    try:
        img = Image.open(image_path)
        data = pytesseract.image_to_data(img, output_type=pytesseract.Output.DICT)
        n = len(data['text'])
        regions = []
        for i in range(n):
            text = (data['text'][i] or '').strip()
            if not text:
                continue
            regions.append((
                text,
                int(data['left'][i]),
                int(data['top'][i]),
                int(data['width'][i]),
                int(data['height'][i]),
            ))
        return regions, None
    except Exception as e:
        return [], str(e)

def count_by_section(regions, img_h):
    counts = {k: 0 for k in SECTIONS}
    for (text, x, y, w, h) in regions:
        if img_h <= 0:
            continue
        y_norm = y / img_h
        for section, (y0, y1) in SECTIONS.items():
            if y0 <= y_norm < y1:
                counts[section] += 1
                break
    return counts

def log_result(image_path: str, counts: dict, error: str = None):
    record = {
        'timestamp': datetime.datetime.now().isoformat(),
        'image': str(image_path),
        'error': error,
        'counts': counts,
        'total_detected': sum(counts.values()),
    }
    log = []
    if LOG_FILE.exists():
        try:
            log = json.loads(LOG_FILE.read_text(encoding='utf-8'))
        except Exception:
            log = []
    log.append(record)
    LOG_FILE.write_text(json.dumps(log, indent=2, ensure_ascii=False), encoding='utf-8')
    return record

def main():
    if len(sys.argv) < 2:
        print('Usage: python analyzer.py <image_path>')
        sys.exit(1)

    image_path = sys.argv[1]
    if not Path(image_path).exists():
        print(json.dumps({'error': 'image not found', 'path': image_path}, ensure_ascii=False))
        sys.exit(1)

    # Get image height for section splitting
    try:
        from PIL import Image
        img = Image.open(image_path)
        img_h = img.height
    except Exception:
        img_h = 1000

    regions, error = detect_text_regions(image_path)
    counts = count_by_section(regions, img_h)
    record = log_result(image_path, counts, error)

    alerts = []
    for section, count in counts.items():
        if count < THRESHOLD:
            alerts.append(f'{section} low: {count}')

    out = {
        'record': record,
        'alerts': alerts,
        'regions': [{'text': t, 'x': x, 'y': y} for (t, x, y, w, h) in regions[:20]],
    }
    print(json.dumps(out, indent=2, ensure_ascii=False))


if __name__ == '__main__':
    main()
