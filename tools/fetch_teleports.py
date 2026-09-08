#!/usr/bin/env python3
"""Build teleports.json: every fairy ring from the wiki plus tools/teleports_curated.json.

Standard library only. Run from anywhere:  python tools/fetch_teleports.py [output-path]
"""
import json
import re
import sys
from pathlib import Path

import fetch_tracks as ft

HERE = Path(__file__).resolve().parent
CURATED = HERE / "teleports_curated.json"
DEFAULT_OUT = HERE.parent / "src/main/resources/com/soundtracker/teleports.json"
FAIRY_PAGE = "Fairy rings"
FAIRY_HOW = "Fairy ring (dramen or lunar staff unless the Lumbridge & Draynor elite diary is done; Fairytale II started)"
KINDS = {"fairy-ring", "spell", "jewellery", "minigame", "other"}
REQUIRED = {"name": str, "how": str, "kind": str, "x": int, "y": int, "plane": int, "members": bool}

_CODE = re.compile(r"\{\{\s*Fairycode\s*\|\s*([A-Z]{3})\s*\}\}", re.I)


def _join_wrapped_cells(table):
    """A cell whose template runs past the line end continues on lines that start with no bar."""
    out = []
    for line in table.split("\n"):
        if out and line.strip() and not line.lstrip().startswith(("|", "!")):
            out[-1] += " " + line.strip()
        else:
            out.append(line)
    return "\n".join(out)


def _all_table_rows(text):
    rows = []
    pos = 0
    while True:
        start = text.find("{|", pos)
        if start < 0:
            return rows
        end = text.find("|}", start)
        rows.extend(ft._table_rows(_join_wrapped_cells(text[start:end if end >= 0 else len(text)])))
        pos = end + 2 if end >= 0 else len(text)


def parse_fairy_rings(text):
    """One teleport dict per fairy ring row that carries a {{Map}} pin."""
    rings = []
    for row in _all_table_rows(text):
        if len(row) < 2:
            continue
        code = _CODE.search(row[0])
        point = ft.parse_map(row[1])
        if not code or point is None:
            continue
        rings.append({
            "name": "Fairy ring " + code.group(1).upper(),
            "how": FAIRY_HOW,
            "kind": "fairy-ring",
            "x": point["x"],
            "y": point["y"],
            "plane": point["plane"],
            "members": True,
        })
    return rings


def validate(rows):
    for r in rows:
        for key, typ in REQUIRED.items():
            if key not in r:
                raise ValueError(f"{r.get('name', '?')}: missing {key}")
            if typ is int and (isinstance(r[key], bool) or not isinstance(r[key], int)):
                raise ValueError(f"{r['name']}: {key} must be an int")
            if typ is not int and not isinstance(r[key], typ):
                raise ValueError(f"{r['name']}: {key} must be {typ.__name__}")
        if r["kind"] not in KINDS:
            raise ValueError(f"{r['name']}: unknown kind {r['kind']}")


def merge(curated, rings):
    rows = list(curated) + list(rings)
    rows.sort(key=lambda r: r["name"].lower())
    return rows


def main(argv):
    out = Path(argv[1]) if len(argv) > 1 else DEFAULT_OUT
    curated = json.loads(CURATED.read_text(encoding="utf-8"))
    pages = dict(ft.fetch_titles([FAIRY_PAGE]))
    rings = parse_fairy_rings(next(iter(pages.values()), ""))
    rows = merge(curated, rings)
    validate(rows)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(rows, indent=1, ensure_ascii=False) + "\n", encoding="utf-8", newline="\n")
    print(f"curated {len(curated)}, fairy rings {len(rings)}, total {len(rows)}")
    print(f"wrote {out}")


if __name__ == "__main__":
    main(sys.argv)
