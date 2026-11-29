"""App icon generator: dark background, minute-progress ring (red arc + orange head), counter digit in the centre.

Writes res/mipmap-* (adaptive + legacy launcher icons) and icon/preview.png (preview)."""
import math, os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

S = 1024                      # draw large, then downscale
BG = (8, 8, 8, 255); RED = (232, 57, 77, 255); ORANGE = (255, 138, 61, 255); DIM = (42, 42, 42, 255)
FONT = "/usr/share/fonts/truetype/noto/NotoSans-Black.ttf"

def foreground(size=S):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    c = size / 2; r = size * 0.27; w = size * 0.045           # inside the adaptive-icon safe zone (66%)
    box = [c - r, c - r, c + r, c + r]
    d = ImageDraw.Draw(im)
    d.ellipse(box, outline=DIM, width=int(w))
    start, end = -90, -90 + 280                               # ~47 s of the minute
    glow = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(glow).arc(box, start, end, fill=(232, 57, 77, 90), width=int(w * 1.6))
    im.alpha_composite(glow.filter(ImageFilter.GaussianBlur(size * 0.012)))
    d = ImageDraw.Draw(im)
    d.arc(box, start, end, fill=RED, width=int(w))
    a = math.radians(end); hx, hy = c + (r - w / 2) * math.cos(a), c + (r - w / 2) * math.sin(a)
    hr = w * 0.85
    d.ellipse([hx - hr, hy - hr, hx + hr, hy + hr], fill=ORANGE)
    f = ImageFont.truetype(FONT, int(size * 0.30))
    txt = "1"
    bb = d.textbbox((0, 0), txt, font=f)
    d.text((c - (bb[0] + bb[2]) / 2, c - (bb[1] + bb[3]) / 2), txt, font=f, fill=(255, 255, 255, 255))
    return im

def legacy(size=S):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    m = Image.new("L", (size, size), 0); ImageDraw.Draw(m).rounded_rectangle([0, 0, size - 1, size - 1], radius=int(size * 0.22), fill=255)
    bg = Image.new("RGBA", (size, size), BG); im.paste(bg, (0, 0), m)
    fg = foreground(size).resize((int(size * 1.3),) * 2, Image.LANCZOS)   # legacy icon: no adaptive mask crop, so scale up
    o = (size - fg.size[0]) // 2
    tmp = Image.new("RGBA", (size, size), (0, 0, 0, 0)); tmp.alpha_composite(fg.crop((-o, -o, -o + size, -o + size)))
    im.alpha_composite(Image.composite(tmp, Image.new("RGBA", (size, size), (0, 0, 0, 0)), m))
    return im

root = os.path.join(os.path.dirname(__file__), "..", "res")
fg = foreground()
for name, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
    dd = os.path.join(root, f"mipmap-{name}"); os.makedirs(dd, exist_ok=True)
    fg.resize((int(px * 2.25),) * 2, Image.LANCZOS).save(os.path.join(dd, "ic_fg.png"))   # 108 dp layer
    legacy().resize((px, px), Image.LANCZOS).save(os.path.join(dd, "ic_launcher.png"))
os.makedirs(os.path.join(root, "mipmap-anydpi-v26"), exist_ok=True)
open(os.path.join(root, "mipmap-anydpi-v26", "ic_launcher.xml"), "w").write(
 '<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
 '    <background android:drawable="@color/ic_bg"/>\n    <foreground android:drawable="@mipmap/ic_fg"/>\n</adaptive-icon>\n')
os.makedirs(os.path.join(root, "values"), exist_ok=True)
open(os.path.join(root, "values", "colors.xml"), "w").write('<resources><color name="ic_bg">#080808</color></resources>\n')
legacy().resize((512, 512), Image.LANCZOS).save(os.path.join(os.path.dirname(__file__), "preview.png"))
print("ok")
