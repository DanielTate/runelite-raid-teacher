#!/usr/bin/env python3
"""Draws icon.png (48x48, the plugin hub icon) and the 16x16 sidebar icon: a play button over
the three prayer colours (melee, ranged, magic). Needs Pillow."""
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ORANGE = (255, 152, 31)


def draw(size, dots):
    s = 8  # draw big, shrink for smooth edges
    big = size * s
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    u = big / 48
    d.ellipse([3 * u, 3 * u, 45 * u, 45 * u], fill=(44, 40, 36), outline=ORANGE, width=int(3.5 * u))
    top = 9 if dots else 14
    d.polygon([(19 * u, top * u), (19 * u, (top + 20) * u), (36 * u, (top + 10) * u)], fill=ORANGE)
    if dots:
        for i, col in enumerate([(230, 70, 60), (90, 200, 80), (80, 150, 255)]):
            cx = (17 + i * 7) * u
            d.ellipse([cx - 2.6 * u, 32.5 * u, cx + 2.6 * u, 37.7 * u], fill=col)
    return img.resize((size, size), Image.LANCZOS)


draw(48, True).save(os.path.join(HERE, "..", "icon.png"))
draw(16, False).save(os.path.join(HERE, "..", "src", "main", "resources", "nz", "tate", "raidteacher", "panel_icon.png"))
