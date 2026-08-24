import urllib.request
import os
import re

base_dir = "offline_assets"
os.makedirs(base_dir, exist_ok=True)

urls = {
    "pdf.min.js": "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js",
    "pdf.worker.min.js": "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js",
    "jspdf.umd.min.js": "https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js",
    "jszip.min.js": "https://cdnjs.cloudflare.com/ajax/libs/jszip/3.10.1/jszip.min.js",
    "pdf-lib.min.js": "https://unpkg.com/pdf-lib@1.17.1/dist/pdf-lib.min.js",
    "tesseract.min.js": "https://cdn.jsdelivr.net/npm/tesseract.js@5/dist/tesseract.min.js",
    "worker.min.js": "https://cdn.jsdelivr.net/npm/tesseract.js@5/dist/worker.min.js",
    "tesseract-core.wasm.js": "https://cdn.jsdelivr.net/npm/tesseract.js-core@5.0.0/tesseract-core.wasm.js"
}

print("Downloading scripts...")
for name, url in urls.items():
    print(f"Downloading {name}...")
    try:
        urllib.request.urlretrieve(url, os.path.join(base_dir, name))
    except Exception as e:
        print(f"Failed to download {name}: {e}")

print("Done. To make OCR fully offline, we also need eng.traineddata.")
