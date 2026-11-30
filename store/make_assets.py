#!/usr/bin/env python3
"""Generate crisp Google Play Store assets (512x512 icon, 1024x500 feature graphic, and framed 1080x1920 screenshots)."""

import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent
APP_ROOT = ROOT.parent
RAW = ROOT / "raw"
OUT = ROOT / "play"
OUT.mkdir(parents=True, exist_ok=True)

FONT_DISPLAY = str(APP_ROOT / "app/src/main/res/font/barlow_extrabold.ttf")
FONT_UI = str(APP_ROOT / "app/src/main/res/font/barlow_ui_semibold.ttf")


def f_disp(size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(FONT_DISPLAY, size=size)


def f_ui(size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(FONT_UI, size=size)


def make_icon() -> None:
    size = 512
    img = Image.new("RGBA", (size, size), (11, 15, 23, 255))
    draw = ImageDraw.Draw(img)

    # Subtle diagonal court sheen
    draw.polygon([(0, 0), (size, 0), (size, 270), (0, 175)], fill=(22, 32, 51, 255))

    # Glow behind basketball
    glow = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse((90, 90, 422, 422), fill=(255, 107, 26, 95))
    glow = glow.filter(ImageFilter.GaussianBlur(36))
    img.alpha_composite(glow)
    draw = ImageDraw.Draw(img)

    # Basketball sphere
    cx, cy, r = 256, 256, 156
    draw.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(255, 107, 26, 255))
    draw.ellipse((cx - r + 12, cy - r + 12, cx + r - 12, cy + r - 12), outline=(255, 184, 0, 220), width=7)

    # Vertical seam + curved seams
    draw.line((cx, cy - r, cx, cy + r), fill=(11, 15, 23, 255), width=12)
    draw.arc((cx - 210, cy - 150, cx - 25, cy + 150), start=295, end=65, fill=(11, 15, 23, 255), width=11)
    draw.arc((cx + 25, cy - 150, cx + 210, cy + 150), start=115, end=245, fill=(11, 15, 23, 255), width=11)

    # Dark ribbon across equator
    draw.rectangle((cx - r - 6, cy - 36, cx + r + 6, cy + 36), fill=(11, 15, 23, 255))

    # Crisp gold pulse wave
    pts = [
        (108, cy), (178, cy), (206, cy - 52), (240, cy + 56),
        (278, cy - 72), (312, cy + 28), (336, cy), (404, cy),
    ]
    draw.line(pts, fill=(255, 184, 0, 255), width=16, joint="curve")

    out_path = OUT / "icon_512.png"
    img.convert("RGB").save(out_path, "PNG")
    print("Wrote", out_path)


def make_feature_graphic() -> None:
    w, h = 1024, 500
    img = Image.new("RGBA", (w, h), (11, 15, 23, 255))
    draw = ImageDraw.Draw(img)

    # Orange accent top bar & subtle diagonal panel
    draw.polygon([(0, 0), (w, 0), (w, 220), (0, 340)], fill=(18, 27, 43, 255))
    draw.rectangle((0, 0, w, 10), fill=(255, 107, 26, 255))

    # Glow right
    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse((600, 40, 1040, 480), fill=(255, 107, 26, 75))
    glow = glow.filter(ImageFilter.GaussianBlur(55))
    img.alpha_composite(glow)
    draw = ImageDraw.Draw(img)

    # Left branding text
    draw.text((64, 82), "COURTSIDE BASKETBALL TRACKER", font=f_ui(22), fill=(255, 184, 0, 255))
    draw.text((64, 118), "HOOPPULSE", font=f_disp(92), fill=(255, 255, 255, 255))
    draw.text((64, 226), "Live Box Scores · Interactive Shot Charts", font=f_ui(28), fill=(203, 213, 225, 255))
    draw.text((64, 266), "1-Tap Broadcast PNG Cards & PDF Reports", font=f_ui(24), fill=(148, 163, 184, 255))

    # Pills
    pills = ["100% OFFLINE", "ZERO ADS", "PRO EXPORTS"]
    px = 64
    for p in pills:
        bbox = draw.textbbox((0, 0), p, font=f_ui(18))
        pw = (bbox[2] - bbox[0]) + 28
        draw.rounded_rectangle((px, 340, px + pw, 382), radius=10, fill=(27, 38, 59, 255), outline=(255, 107, 26, 180), width=2)
        draw.text((px + 14, 350), p, font=f_ui(18), fill=(255, 255, 255, 255))
        px += pw + 12

    # Mini half-court graphic on the right
    rx0, ry0, rx1, ry1 = 640, 62, 964, 438
    draw.rounded_rectangle((rx0, ry0, rx1, ry1), radius=20, fill=(43, 34, 27, 255), outline=(255, 107, 26, 200), width=3)
    cw, ch = rx1 - rx0, ry1 - ry0
    line_col = (226, 201, 168, 210)
    # Key
    draw.rectangle((rx0 + cw * 0.34, ry0, rx0 + cw * 0.66, ry0 + ch * 0.44), fill=(159, 62, 24, 110), outline=line_col, width=3)
    # 3pt arc
    draw.arc((rx0 + 26, ry0 - 80, rx1 - 26, ry0 + ch * 0.64), start=15, end=165, fill=line_col, width=3)
    # Rim
    draw.ellipse((rx0 + cw * 0.5 - 11, ry0 + ch * 0.14 - 11, rx0 + cw * 0.5 + 11, ry0 + ch * 0.14 + 11), outline=(255, 107, 26, 255), width=4)
    # Shot markers
    shots = [
        (0.48, 0.22, True), (0.55, 0.19, True), (0.14, 0.20, True),
        (0.86, 0.22, True), (0.28, 0.52, True), (0.72, 0.55, True),
        (0.50, 0.66, True), (0.34, 0.38, False), (0.68, 0.35, False),
    ]
    for sx, sy, made in shots:
        x, y = rx0 + cw * sx, ry0 + ch * sy
        if made:
            draw.ellipse((x - 9, y - 9, x + 9, y + 9), fill=(16, 185, 129, 255), outline=(255, 255, 255, 255), width=2)
        else:
            draw.line((x - 8, y - 8, x + 8, y + 8), fill=(239, 68, 68, 255), width=4)
            draw.line((x + 8, y - 8, x - 8, y + 8), fill=(239, 68, 68, 255), width=4)

    out_path = OUT / "feature_1024x500.png"
    img.convert("RGB").save(out_path, "PNG")
    print("Wrote", out_path)


def frame_screenshots() -> None:
    specs = [
        ("01_live_pad.png", "TRACK LIVE STATS", "One-thumb courtside pad & game clock"),
        ("02_shot_court.png", "TAP-TO-SHOOT COURT", "Auto 2PT & 3PT shot chart tracking"),
        ("03_box_score.png", "PRO BOX SCORES", "Full splits, MVP spotlight & PDF/PNG export"),
        ("04_shot_chart.png", "SHOT CHART & ZONES", "Filter by player & analyze shooting zones"),
        ("05_leaders.png", "SEASON LEADERS", "Team record, PPG, RPG & shooting splits"),
    ]
    for idx, (fname, title, sub) in enumerate(specs, start=1):
        src = RAW / fname
        if not src.exists():
            continue
        w, h = 1080, 1920
        canvas = Image.new("RGBA", (w, h), (11, 15, 23, 255))
        draw = ImageDraw.Draw(canvas)
        draw.rectangle((0, 0, w, 12), fill=(255, 107, 26, 255))

        glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        ImageDraw.Draw(glow).ellipse((650, -80, 1200, 480), fill=(255, 107, 26, 65))
        glow = glow.filter(ImageFilter.GaussianBlur(70))
        canvas.alpha_composite(glow)
        draw = ImageDraw.Draw(canvas)

        draw.text((72, 68), title, font=f_disp(76), fill=(255, 255, 255, 255))
        draw.text((72, 162), sub, font=f_ui(34), fill=(255, 184, 0, 255))

        shot = Image.open(src).convert("RGBA")
        # Fit inside rounded phone frame
        target_w = 780
        target_h = int(shot.height * (target_w / shot.width))
        if target_h > 1560:
            target_h = 1560
            target_w = int(shot.width * (target_h / shot.height))
        shot = shot.resize((target_w, target_h), Image.Resampling.LANCZOS)

        px = (w - target_w) // 2
        py = 258
        # Phone bezel
        draw.rounded_rectangle((px - 14, py - 14, px + target_w + 14, py + target_h + 14), radius=46, fill=(20, 28, 44, 255), outline=(255, 107, 26, 170), width=4)

        mask = Image.new("L", (target_w, target_h), 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, target_w, target_h), radius=34, fill=255)
        canvas.paste(shot, (px, py), mask)

        out_path = OUT / f"screenshot_{idx}.png"
        canvas.convert("RGB").save(out_path, "PNG")
        print("Wrote", out_path)


if __name__ == "__main__":
    make_icon()
    make_feature_graphic()
    frame_screenshots()
