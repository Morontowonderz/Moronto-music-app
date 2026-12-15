#!/usr/bin/env python3
"""Generate Play Store graphics from the app's existing launcher icon vector.

Reads app/src/main/res/drawable/ic_launcher_{background,foreground}.xml, rasterises them with
rsvg-convert and writes docs/store/graphics/icon-512.png (512x512) and feature-graphic-1024x500.png.
No new artwork is invented: the glyph is the shipped launcher icon; the feature graphic adds only
the app palette, the app name, and plain equalizer bars. Needs rsvg-convert (librsvg).
"""
import math
import pathlib
import re
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res/drawable"
OUT = ROOT / "docs/store/graphics"
OUT.mkdir(parents=True, exist_ok=True)


def vd_path(name):
    xml = (RES / name).read_text(encoding="utf-8")
    m = re.search(r'android:fillColor="#([0-9A-Fa-f]{6})"\s+android:pathData="([^"]+)"', xml)
    return m.group(1), m.group(2)


bg_color, bg_path = vd_path("ic_launcher_background.xml")
fg_color, fg_path = vd_path("ic_launcher_foreground.xml")


def raster(svg: str, w: int, h: int, out: pathlib.Path):
    tmp = out.with_suffix(".svg")
    tmp.write_text(svg, encoding="utf-8")
    subprocess.run(["rsvg-convert", "-w", str(w), "-h", str(h), str(tmp), "-o", str(out)], check=True)
    tmp.unlink()


# Hi-res icon: full-bleed square, the 72dp visible area of the 108dp adaptive icon (Play applies its own mask).
icon = (
    '<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72" width="512" height="512">'
    f'<rect x="0" y="0" width="108" height="108" fill="#{bg_color}"/>'
    f'<path d="{fg_path}" fill="#{fg_color}"/></svg>'
)
raster(icon, 512, 512, OUT / "icon-512.png")

# Feature graphic 1024x500: palette from OnboardingScreen.kt; bars are plain rectangles.
bars = ""
n = 22
for i in range(n):
    x = 700 + i * 14
    h = 40 + 130 * abs(math.sin(i * 0.8) * math.cos(i * 0.31 + 0.5))
    bars += f'<rect x="{x}" y="{430 - h:.1f}" width="8" height="{h:.1f}" rx="2" fill="url(#bar)"/>'
feature = f'''<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="500" viewBox="0 0 1024 500">
<defs>
<linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#0A1636"/><stop offset="1" stop-color="#0B2238"/></linearGradient>
<linearGradient id="bar" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#20B6EB" stop-opacity="0.15"/><stop offset="1" stop-color="#12D9A1" stop-opacity="0.9"/></linearGradient>
</defs>
<rect width="1024" height="500" fill="url(#bg)"/>
{bars}
<clipPath id="r"><rect x="0" y="0" width="72" height="72" rx="16"/></clipPath>
<g clip-path="url(#r)" transform="translate(70 110) scale(2.6)"><svg viewBox="18 18 72 72" width="72" height="72">
<rect x="0" y="0" width="108" height="108" fill="#{bg_color}"/><path d="{fg_path}" fill="#{fg_color}"/></svg></g>
<text x="290" y="215" font-family="DejaVu Sans, Noto Sans, sans-serif" font-weight="bold" font-size="54" fill="#12D9A1">Moronto Music</text>
<text x="292" y="270" font-family="DejaVu Sans, Noto Sans, sans-serif" font-size="28" fill="#E6EDF5">Your own music, offline.</text>
<text x="292" y="316" font-family="DejaVu Sans, Noto Sans, sans-serif" font-size="22" fill="#9FB0C3">Crossfade, equalizer, sleep timer.</text>
</svg>'''
raster(feature, 1024, 500, OUT / "feature-graphic-1024x500.png")
print("wrote", *(p.name for p in sorted(OUT.iterdir())))
