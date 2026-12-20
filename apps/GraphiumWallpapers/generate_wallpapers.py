#!/usr/bin/env python3
"""Draws the generated GraphiumOS wallpapers into res/drawable-nodpi. Needs Pillow."""
import math
import pathlib
import random

from PIL import Image, ImageChops, ImageDraw, ImageFilter

OUT = pathlib.Path(__file__).resolve().parent / "res/drawable-nodpi"
W, H = 1920, 2856
THUMB = (320, 476)
# SystemUI cuts these subjects out of the lock screen clock. Depth wallpapers only.
MASKS = pathlib.Path(__file__).resolve().parents[4] / "frameworks/base/packages/SystemUI/res/drawable-nodpi"
MASK_SIZE = (960, 1428)


def vertical(top, bottom):
    column = Image.new("RGB", (1, H))
    for y in range(H):
        t = y / (H - 1)
        column.putpixel((0, y), tuple(round(a + (b - a) * t) for a, b in zip(top, bottom)))
    return column.resize((W, H))


def glow(image, draw_shape, color, blur, strength=1.0):
    """Adds light of one color in the shape drawn by draw_shape, blurred."""
    small = (W // 4, H // 4)
    mask = Image.new("L", small, 0)
    draw_shape(ImageDraw.Draw(mask), 0.25)
    mask = mask.filter(ImageFilter.GaussianBlur(blur / 4)).resize((W, H), Image.BICUBIC)
    mask = mask.point(lambda v: round(v * strength))
    light = Image.composite(Image.new("RGB", (W, H), color), Image.new("RGB", (W, H)), mask)
    return ImageChops.screen(image, light)


def curve(p0, p1, p2, p3, steps=80):
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        yield tuple(u**3 * p0[k] + 3 * u * u * t * p1[k] + 3 * u * t * t * p2[k] + t**3 * p3[k]
                    for k in (0, 1))


def swallowtail():
    """One large wing pair on a 1000 unit grid, mirrored."""
    wings = [
        [((508, 420), (560, 300), (690, 180), (810, 190)),
         ((810, 190), (850, 195), (835, 260), (790, 340)),
         ((790, 340), (730, 440), (620, 455), (508, 455))],
        [((508, 470), (600, 465), (720, 480), (715, 555)),
         ((715, 555), (712, 600), (665, 615), (650, 640)),
         ((650, 640), (665, 690), (700, 730), (672, 742)),
         ((672, 742), (640, 752), (620, 690), (600, 655)),
         ((600, 655), (545, 650), (515, 570), (508, 500))],
    ]
    shapes = []
    for side in (1, -1):
        for wing in wings:
            points = [p for segment in wing for p in curve(*segment)]
            shapes.append([((500 + side * (x - 500)) * 2.4 - 240, y * 2.4 + 300)
                           for x, y in points])
    return shapes


def wing():
    image = vertical((4, 8, 14), (2, 3, 6))
    shapes = swallowtail()

    def fill(draw, scale):
        for shape in shapes:
            draw.polygon([(x * scale, y * scale) for x, y in shape], fill=255)

    image = glow(image, fill, (40, 120, 150), 90, 0.75)
    draw = ImageDraw.Draw(image)
    for shape in shapes:
        draw.line(shape, fill=(120, 225, 190), width=5, joint="curve")
    return image


def veins():
    image = vertical((6, 20, 22), (2, 6, 8))
    draw = ImageDraw.Draw(image)
    rng = random.Random(3)
    root = (-100, H * 0.86)
    for i in range(17):
        end = (W * 1.15, H * (-0.05 + i * 0.062))
        points = list(curve(root, (W * 0.25, H * (0.75 - i * 0.012)),
                            (W * rng.uniform(0.55, 0.75), end[1] + rng.uniform(60, 260)), end))
        shade = 90 + i * 8
        draw.line(points, fill=(shade // 3, shade, shade - 20), width=3 + i % 3, joint="curve")
    return image


def aurora():
    image = vertical((3, 5, 16), (1, 2, 5))
    for color, offset, blur in (((40, 200, 140), 0.30, 110), ((60, 120, 230), 0.46, 150),
                                ((140, 80, 210), 0.62, 180)):
        def band(draw, scale, offset=offset):
            points = [(W * t / 40 * scale,
                       H * (offset + 0.09 * math.sin(t / 40 * 5 + offset * 11) - t / 400) * scale)
                      for t in range(41)]
            draw.line(points, fill=255, width=round(190 * scale), joint="curve")

        image = glow(image, band, color, blur, 0.85)
    return image


def orbits():
    image = vertical((10, 10, 14), (2, 2, 3))
    draw = ImageDraw.Draw(image)
    cx, cy = W * 0.78, H * 0.74
    for i in range(1, 15):
        r = i * 150
        shade = max(40, 190 - i * 10)
        draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(shade, shade, shade + 12), width=3)
        angle = i * 2.4
        x, y = cx + r * math.cos(angle), cy + r * math.sin(angle)
        dot = 10 + (i * 7) % 18
        draw.ellipse([x - dot, y - dot, x + dot, y + dot], fill=(120, 230, 170))
    return image


def dunes():
    image = vertical((238, 186, 140), (120, 80, 120))
    draw = ImageDraw.Draw(image)
    for i, color in enumerate(((190, 120, 120), (150, 90, 115), (105, 66, 102), (68, 46, 82),
                               (38, 28, 56))):
        base = H * (0.55 + i * 0.095)
        points = [(x, base + 110 * math.sin(x / (260 + i * 45) + i * 1.9))
                  for x in range(0, W + 41, 40)]
        draw.polygon(points + [(W, H), (0, H)], fill=color)
    return image


def paper():
    image = vertical((244, 242, 236), (224, 222, 214))
    draw = ImageDraw.Draw(image)
    rng = random.Random(11)
    for i in range(9):
        y = H * (0.52 + i * 0.045)
        points = list(curve((-80, y + rng.uniform(-90, 90)),
                            (W * 0.3, y - rng.uniform(120, 380)),
                            (W * 0.65, y + rng.uniform(120, 380)),
                            (W + 80, y - rng.uniform(40, 200)), 160))
        shade = 40 + i * 14
        draw.line(points, fill=(shade, shade + 8, shade + 16), width=3 + (8 - i), joint="curve")
    return image


def depth(name, background, shapes, decorate):
    """Draws a wallpaper with a subject in front, and the subject's mask."""
    mask = Image.new("L", (W * 2, H * 2), 0)
    draw = ImageDraw.Draw(mask)
    for shape, *points in shapes:
        scaled = [(x * 2, y * 2) for x, y in points]
        if shape == "polygon":
            draw.polygon(scaled, fill=255)
        else:
            draw.ellipse(scaled, fill=255)
    mask = mask.resize((W, H), Image.LANCZOS)
    image = Image.composite(decorate(), background, mask)
    image.save(OUT / f"wall_{name}.jpg", quality=92)
    image.resize(THUMB, Image.LANCZOS).save(OUT / f"wall_{name}_thumb.jpg", quality=88)
    cutout = Image.new("LA", MASK_SIZE, (255, 0))
    cutout.putalpha(mask.resize(MASK_SIZE, Image.LANCZOS))
    cutout.save(MASKS / f"depth_mask_{name}.png", optimize=True)


def peaks():
    ridge = [(0, H * 0.78), (W * 0.2, H * 0.68), (W * 0.33, H * 0.72), (W * 0.52, H * 0.53),
             (W * 0.64, H * 0.64), (W * 0.72, H * 0.6), (W, H * 0.74), (W, H), (0, H)]
    depth("peaks", vertical((20, 32, 70), (232, 150, 120)), [("polygon", *ridge)],
          lambda: vertical((64, 52, 84), (10, 10, 20)))


def planet():
    sky = vertical((3, 4, 12), (8, 10, 26))
    stars = ImageDraw.Draw(sky)
    rng = random.Random(5)
    for _ in range(700):
        x, y, r = rng.uniform(0, W), rng.uniform(0, H), rng.choice((1, 1, 2, 3))
        shade = rng.randint(90, 230)
        stars.ellipse([x - r, y - r, x + r, y + r], fill=(shade, shade, shade))
    box = [(W * 0.05, H * 0.55), (W * 0.95, H * 0.55 + W * 0.9)]

    def surface():
        image = vertical((90, 160, 190), (20, 30, 60))
        draw = ImageDraw.Draw(image)
        for i in range(14):
            y = H * (0.57 + i * 0.033)
            draw.line(list(curve((0, y), (W * 0.3, y + 90), (W * 0.7, y - 60), (W, y + 30))),
                      fill=(60 + i * 3, 110 - i * 3, 150 - i * 4), width=18 + i * 2)
        return image

    depth("planet", sky, [("ellipse", *box)], surface)


def monolith():
    left, right = W * 0.42, W * 0.58
    slab = [(left, H * 0.53), (right, H * 0.51), (right, H), (left, H)]
    depth("monolith", vertical((244, 180, 110), (150, 60, 80)), [("polygon", *slab)],
          lambda: vertical((46, 34, 48), (12, 8, 14)))


if __name__ == "__main__":
    peaks()
    planet()
    monolith()
    for draw_wallpaper in (wing, veins, aurora, orbits, dunes, paper):
        image = draw_wallpaper()
        name = f"wall_{draw_wallpaper.__name__}"
        image.save(OUT / f"{name}.jpg", quality=92)
        image.resize(THUMB, Image.LANCZOS).save(OUT / f"{name}_thumb.jpg", quality=88)
