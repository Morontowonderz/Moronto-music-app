#!/usr/bin/env python3
"""Generate the onboarding background as original vector art (no photo, no stock asset).

Writes app/src/main/res/drawable/onboarding_bg.xml (an Android VectorDrawable) and, with --svg PATH,
an equivalent SVG used only to preview the artwork. Palette matches OnboardingScreen.kt:
midnight #071321, emerald #12D9A1, cyan #20B6EB, plus a warm amber for the glow dots.
Standard library only. Output is deterministic.
"""
import argparse
import math
import pathlib

W, H = 360, 640
EMERALD, CYAN, AMBER = "12D9A1", "20B6EB", "F5A623"
ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT_XML = ROOT / "app/src/main/res/drawable/onboarding_bg.xml"


def f(v):
    s = f"{v:.1f}"
    return s[:-2] if s.endswith(".0") else s


def smooth(points):
    """Catmull-Rom spline through points, as SVG/Android path cubic segments."""
    d = f"M{f(points[0][0])},{f(points[0][1])}"
    for i in range(len(points) - 1):
        p0 = points[max(i - 1, 0)]
        p1, p2 = points[i], points[i + 1]
        p3 = points[min(i + 2, len(points) - 1)]
        c1 = (p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6)
        c2 = (p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6)
        d += f"C{f(c1[0])},{f(c1[1])} {f(c2[0])},{f(c2[1])} {f(p2[0])},{f(p2[1])}"
    return d


def wave(base, amp, phase, tilt=0.0, step=40):
    pts = []
    for x in range(-40, W + 41, step):
        t = x / W
        y = base + tilt * (t - 0.5) * H + amp * math.sin(2 * math.pi * (1.1 * t) + phase) + amp * 0.35 * math.sin(2 * math.pi * 2.3 * t + phase * 1.7)
        pts.append((x, y))
    return pts


def band(top, bottom):
    d = smooth(top)
    rev = list(reversed(bottom))
    d += f"L{f(rev[0][0])},{f(rev[0][1])}"
    d += smooth(rev)[smooth(rev).index("C"):]
    return d + "Z"


def blob(points):
    return smooth(points) + "Z"


shapes = []  # (kind, pathData, paint)
# Gradients: ("linear", x1, y1, x2, y2, [(offset, hex, alpha)])
GRAD_BG = ("linear", 0, 0, 0, H, [(0, "0A1636", 1), (0.5, "091A3C", 1), (1, "0B2238", 1)])
shapes.append(("fill", f"M0,0H{W}V{H}H0Z", GRAD_BG))

# Soft dark-blue swells in the upper area
shapes.append(("fill", blob([(160, -20), (260, 20), (330, 90), (380, 170), (380, -20)]), ("solid", "26386B", 0.45)))
shapes.append(("fill", blob([(210, -20), (290, 40), (340, 110), (390, 210), (390, -20)]), ("solid", "34487E", 0.22)))
shapes.append(("fill", blob([(-30, 330), (60, 310), (170, 340), (270, 330), (400, 290), (400, 470), (-30, 470)]), ("solid", "1A3560", 0.30)))

# Glowing emerald ribbon: translucent band plus fine contour lines
GRAD_H_BAND = ("linear", 0, 0, W, 0, [(0, EMERALD, 0.0), (0.35, EMERALD, 0.40), (0.7, CYAN, 0.26), (1, CYAN, 0.0)])
GRAD_H_LINE = ("linear", 0, 0, W, 0, [(0, EMERALD, 0.0), (0.3, EMERALD, 0.95), (0.65, EMERALD, 0.6), (1, CYAN, 0.15)])
top = wave(385, 46, 0.3, tilt=0.09)
bot = wave(425, 38, 0.8, tilt=0.09)
shapes.append(("fill", band(top, bot), GRAD_H_BAND))
for i in range(13):
    k = i / 12
    line = [(x, ty + (by - ty) * k) for (x, ty), (_, by) in zip(top, bot)]
    shapes.append(("stroke", smooth(line), GRAD_H_LINE, 0.7 if i % 2 else 1.0, 0.95 - 0.06 * abs(i - 6)))

# Distant skyline silhouette, then equalizer bars rising from the bottom
base_y = 592
sky = ""
x = 0
i = 0
while x < W:
    w = 10 + (i * 7) % 14
    h = 24 + (i * 37) % 60
    sky += f"M{f(x)},{f(base_y)}V{f(base_y - h)}h{f(w)}V{f(base_y)}Z"
    x += w + 2 + (i % 3)
    i += 1
shapes.append(("fill", sky, ("linear", 0, 500, 0, base_y, [(0, "0C1E42", 0.0), (1, "0C1E42", 0.95)])))
bars = ""
n = 46
for i in range(n):
    x = 4 + i * (W - 8) / (n - 1) - 1.5
    h = 14 + 64 * abs(math.sin(i * 0.9) * math.cos(i * 0.37 + 0.6)) + 40 * (1 - abs(i - n / 2) / (n / 2)) ** 1.5 * abs(math.sin(i * 1.7 + 0.4))
    bars += f"M{f(x)},{f(base_y)}V{f(base_y - h)}h3V{f(base_y)}Z"
GRAD_BARS = ("linear", 0, 470, 0, base_y, [(0, CYAN, 0.0), (0.5, EMERALD, 0.35), (1, EMERALD, 0.8)])
shapes.append(("fill", bars, GRAD_BARS))

# Warm glow dots along the horizon
dots = ""
for i in range(26):
    cx = 10 + i * 13.6 + 4 * math.sin(i * 2.1)
    cy = 604 + 10 * math.sin(i * 1.3) + (i % 3) * 3
    r = 1.2 + 1.6 * ((i * 7) % 5) / 4
    dots += f"M{f(cx - r)},{f(cy)}a{f(r)},{f(r)} 0 1,0 {f(2 * r)},0a{f(r)},{f(r)} 0 1,0 {f(-2 * r)},0Z"
shapes.append(("fill", dots, ("solid", AMBER, 0.75)))
shapes.append(("fill", f"M0,{base_y}H{W}V{H}H0Z", ("linear", 0, base_y, 0, H, [(0, "0A2C40", 0.0), (1, "04101E", 0.85)])))


def argb(hexv, a):
    return "#%02X%s" % (round(a * 255), hexv)


def vd_paint(attr, paint):
    if paint[0] == "solid":
        return f' android:{attr}="{argb(paint[1], paint[2])}"', ""
    _, x1, y1, x2, y2, stops = paint
    items = "".join(f'\n          <item android:offset="{o}" android:color="{argb(c, a)}" />' for o, c, a in stops)
    inner = (
        f'\n      <aapt:attr name="android:{attr}">\n        <gradient android:type="linear" android:startX="{x1}" '
        f'android:startY="{y1}" android:endX="{x2}" android:endY="{y2}">{items}\n        </gradient>\n      </aapt:attr>'
    )
    return "", inner


def build_xml():
    out = [
        '<?xml version="1.0" encoding="utf-8"?>',
        "<!-- Original generated artwork (scripts/gen-onboarding-bg.py). Replaces a photo of unknown origin. -->",
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        '    xmlns:aapt="http://schemas.android.com/aapt"',
        f'    android:width="{W}dp" android:height="{H}dp" android:viewportWidth="{W}" android:viewportHeight="{H}">',
    ]
    for s in shapes:
        if s[0] == "fill":
            attr, inner = vd_paint("fillColor", s[2])
            out.append(f'  <path android:pathData="{s[1]}"{attr}>{inner}\n  </path>' if inner else f'  <path android:pathData="{s[1]}"{attr} />')
        else:
            attr, inner = vd_paint("strokeColor", s[2])
            out.append(f'  <path android:pathData="{s[1]}" android:strokeWidth="{s[3]}" android:strokeAlpha="{s[4]:.2f}"{attr}>{inner}\n  </path>')
    out.append("</vector>")
    return "\n".join(out) + "\n"


def svg_paint(paint, defs, idx):
    if paint[0] == "solid":
        return f'"#{paint[1]}" fill-opacity="{paint[2]}"', f"#{paint[1]}", paint[2]
    _, x1, y1, x2, y2, stops = paint
    gid = f"g{idx}"
    st = "".join(f'<stop offset="{o}" stop-color="#{c}" stop-opacity="{a}"/>' for o, c, a in stops)
    defs.append(f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">{st}</linearGradient>')
    return f'"url(#{gid})"', f"url(#{gid})", 1


def build_svg():
    defs, body = [], []
    for i, s in enumerate(shapes):
        if s[0] == "fill":
            if s[2][0] == "solid":
                body.append(f'<path d="{s[1]}" fill="#{s[2][1]}" fill-opacity="{s[2][2]}"/>')
            else:
                _, ref, _a = svg_paint(s[2], defs, i)
                body.append(f'<path d="{s[1]}" fill="{ref}"/>')
        else:
            _, ref, _a = svg_paint(s[2], defs, i)
            body.append(f'<path d="{s[1]}" fill="none" stroke="{ref}" stroke-width="{s[3]}" stroke-opacity="{s[4]:.2f}"/>')
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><defs>{"".join(defs)}</defs>{"".join(body)}</svg>\n'


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--svg", help="also write a preview SVG to this path")
    a = ap.parse_args()
    OUT_XML.write_text(build_xml(), encoding="utf-8")
    print("wrote", OUT_XML.relative_to(ROOT), OUT_XML.stat().st_size, "bytes")
    if a.svg:
        pathlib.Path(a.svg).write_text(build_svg(), encoding="utf-8")
        print("wrote", a.svg)
