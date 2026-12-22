#!/usr/bin/env python3
"""Check Theme 2 bundled image integrity and source references before APK compilation."""
import hashlib
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
manifest = json.loads((root / "docs/theme2_asset_manifest.json").read_text(encoding="utf-8"))
folder = root / "app/src/main/res/drawable-nodpi"
entries = manifest["assets"]
assets = {e["file"]: e for e in entries}
assert len(assets) == len(entries) == manifest["assetCount"], "Duplicate or missing manifest entry"
assert set(assets) == {f.name for f in folder.glob("theme2_*.webp")}, "Unexpected/missing Theme 2 file"
for name, entry in assets.items():
    data = (folder / name).read_bytes()
    assert data[:4] == b"RIFF" and data[8:12] == b"WEBP", f"Invalid image: {name}"
    assert int.from_bytes(data[4:8], "little") + 8 == len(data), f"Truncated image: {name}"
    assert len(data) == entry["bytes"], f"Unexpected size: {name}"
    git_blob_hash = hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()
    assert git_blob_hash == entry["blob"], f"Unexpected asset contents: {name}"
source = "\n".join(p.read_text(encoding="utf-8") for p in (root / "app/src/main/java").rglob("*.kt"))
references = {name + ".webp" for name in re.findall(r"R\.drawable\.(theme2_\w+)", source)}
assert references == set(assets), f"Missing: {references - set(assets)}; unreferenced: {set(assets) - references}"
assert {"theme2_nav_bar.webp", "theme2_header_bar.webp", "theme2_button.webp", "theme2_panel.webp"}.issubset(assets)
print(f"Theme 2: all {len(assets)} image resources match the manifest and have source references.")
