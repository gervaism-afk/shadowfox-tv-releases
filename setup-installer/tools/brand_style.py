from __future__ import annotations

import base64
import io
import json
import shutil
import sys
from functools import lru_cache
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile



from PIL import Image, ImageDraw, ImageFont, ImageCms
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.ttLib import TTFont
from resvg_py import svg_to_bytes

ROOT = Path("work/Logo-B-Assets")
OUTPUT = Path("outputs")
ORIGINAL = Path(__file__).resolve().parent / "branding-assets" / "metallic-fox.png"
ORIGINAL_DATA = ORIGINAL.read_bytes()
CREST_URI = "data:image/png;base64," + base64.b64encode(ORIGINAL_DATA).decode()
SRGB = ImageCms.ImageCmsProfile(ImageCms.createProfile("sRGB")).tobytes()

APPS = (
    ("Platinum Player", "ShadowFoxTV", ("Platinum", "Player"), "#7FE8FF", "#167FBB", "#123A6F",
     '<path d="M40 29Q37 27 37 31V69Q37 73 41 71L70 53Q75 50 70 47Z"/>'),
    ("Premium Movies and Series", "ShadowFoxTV", ("Premium Movies", "and Series"), "#FF929D", "#A84078", "#592957",
     '<path d="M24 51H76V71Q76 76 71 76H29Q24 76 24 71Z"/><path d="M25 46L22 36Q21 32 25 31L68 20Q72 19 73 23L76 34Z"/><path d="M30 33L38 42M46 28L54 37M62 24L70 32" fill="none" stroke="ACCENT" stroke-width="4.2"/>'),
    ("Ultimate Cache Cleaner", "ShadowFoxTV", ("Ultimate", "Cache Cleaner"), "#70F6C8", "#168E79", "#124D4B",
     '<path d="M66 24L48 50M43 49L57 59" fill="none" stroke="currentColor" stroke-width="7" stroke-linecap="round"/><path d="M40 48L58 61L49 76Q35 76 24 62Z"/><path d="M40 70L45 62" fill="none" stroke="ACCENT" stroke-width="3.5" stroke-linecap="round"/><path d="M71 45L74 51L80 54L74 57L71 63L68 57L62 54L68 51Z"/>'),
    ("Premium Launcher Pro", "ShadowfoxTV", ("Premium", "Launcher Pro"), "#C0ABFF", "#6851BA", "#362C72",
     '<rect x="26" y="26" width="20" height="20" rx="4"/><rect x="26" y="54" width="20" height="20" rx="4"/><rect x="54" y="54" width="20" height="20" rx="4"/><rect x="58" y="25" width="17" height="17" rx="3.5" transform="rotate(38 66.5 33.5)"/>'),
)
DENSITIES = ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
FONT_PATH = "C:/Windows/Fonts/bahnschrift.ttf"
FONT = TTFont(FONT_PATH)
CMAP = FONT.getBestCmap()

def svg(w, h, content, title):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" '
            f'width="{w}" height="{h}" viewBox="0 0 {w} {h}" role="img"><title>{title}</title>{content}</svg>')

def put(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(value, bytes):
        path.write_bytes(value)
    else:
        path.write_text(value, encoding="utf-8")

@lru_cache(maxsize=None)
def vector_font(weight, width):
    return FONT.getGlyphSet(location={"wght": weight, "wdth": width})

@lru_cache(maxsize=None)
def letter(char, weight, width):
    glyphs = vector_font(weight, width)
    glyph = glyphs[CMAP[ord(char)]]
    pen = SVGPathPen(glyphs)
    glyph.draw(pen)
    return glyph.width, pen.getCommands()

def outline(text, x, y, size, colour, weight=700, width=100, tracking=0, max_width=9999):
    scale = size / FONT["head"].unitsPerEm
    glyphs = [letter(ch, weight, width) for ch in text]
    natural = sum(advance * scale for advance, _ in glyphs) + (len(glyphs) - 1) * tracking
    fit = min(1, max_width / natural)
    paths = []
    position = 0
    for advance, path in glyphs:
        if path:
            paths.append(f'<path transform="translate({position:.3f} 0)" d="{path}"/>')
        position += advance + tracking / scale
    return (f'<g fill="{colour}" transform="translate({x} {y}) scale({scale * fit:.7f} {-scale * fit:.7f})">'
            + "".join(paths) + "</g>")

def crest(cx, cy, width):
    height = width * 533 / 689
    return (f'<image x="{cx-width/2:.3f}" y="{cy-height/2:.3f}" width="{width:.3f}" height="{height:.3f}" '
            f'xlink:href="{CREST_URI}"/>')

def badge(app, cx, cy, size, mono=False):
    accent = "#000000" if mono else app[3]
    icon = "#FFFFFF" if mono else "#071124"
    symbol = app[-1].replace("ACCENT", accent)
    return (f'<g transform="translate({cx-size/2} {cy-size/2}) scale({size/100})" fill="{icon}" color="{icon}">'
            f'<circle cx="50" cy="50" r="48" fill="{accent}"/>{symbol}</g>')

def background(app, w, h, wide=False):
    _, _, _, accent, vivid, deep, _ = app
    if wide:
        panels = f'''
        <path d="M0 0H600L253 720H0Z" fill="{deep}" opacity=".33"/>
        <path d="M0 0H525L178 720H0Z" fill="{vivid}" opacity=".13"/>
        <path d="M212 720L558 0M227 720L573 0" stroke="{accent}" stroke-opacity=".15" stroke-width="2"/>
        <path d="M0 560L200 145M0 583L200 168M1130 720L1280 408M1170 720L1280 491" stroke="{accent}" stroke-opacity=".18" stroke-width="2"/>
        <path d="M0 653L126 391M1248 720L1280 654" stroke="{accent}" stroke-opacity=".48" stroke-width="4"/>
        '''
    else:
        panels = f'''
        <path d="M0 0H805L315 1024H0Z" fill="{vivid}" opacity=".21"/>
        <path d="M0 0H660L170 1024H0Z" fill="{vivid}" opacity=".14"/>
        <path d="M230 1024L721 0M248 1024L739 0M822 1024L1024 603" fill="none" stroke="{accent}" stroke-width="3" stroke-opacity=".19"/>
        <path d="M0 480L230 0M907 1024L1024 780" fill="none" stroke="{accent}" stroke-width="5" stroke-opacity=".38"/>
        '''
    return f'''
      <defs>
        <linearGradient id="base" x1="0" y1="0" x2="1" y2="1" gradientUnits="objectBoundingBox">
          <stop stop-color="{deep}"/><stop offset=".62" stop-color="#11182D"/><stop offset="1" stop-color="#080E1E"/>
        </linearGradient>
        <radialGradient id="light" cx="{'.29' if wide else '.46'}" cy=".39" r=".63">
          <stop stop-color="{vivid}" stop-opacity=".70"/><stop offset="1" stop-color="{vivid}" stop-opacity="0"/>
        </radialGradient>
      </defs>
      <rect width="{w}" height="{h}" fill="url(#base)"/>
      <rect width="{w}" height="{h}" fill="url(#light)"/>
      {panels}
    '''

def square_foreground(app):
    return crest(512, 400, 652) + badge(app, 512, 829, 214)

def square(app):
    return svg(1024, 1024, background(app, 1024, 1024) + square_foreground(app), app[1] + " " + app[0])

def adaptive_layers(app):
    foreground = '<g transform="translate(512 512) scale(.68) translate(-512 -512)">' + square_foreground(app) + '</g>'
    # Standalone symbol remains readable after Android applies the theme tint.
    mono = app[-1].replace('stroke="ACCENT"', 'stroke="#000000"')
    mono = f'<g transform="translate(192 192) scale(6.4)" fill="white" color="white">{mono}</g>'
    # Use a luminance mask so internal decoration is transparent after tinting.
    mono = f'<defs><mask id="mono-cut" mask-type="luminance">{mono}</mask></defs><rect width="1024" height="1024" fill="white" mask="url(#mono-cut)"/>'
    return {
        "foreground": svg(1024, 1024, foreground, app[0] + " adaptive foreground"),
        "background": svg(1024, 1024, background(app, 1024, 1024), app[0] + " adaptive background"),
        "monochrome": svg(1024, 1024, mono, app[0] + " themed launcher symbol"),
    }

def wide(app, fire=False):
    name, brand, lines, accent, *_ = app
    if fire:
        crest_x, crest_width, text_x, title_size, max_width = 384, 349, 592, 77, 480
    else:
        crest_x, crest_width, text_x, title_size, max_width = 328, 408, 568, 89, 607
    content = background(app, 1280, 720, wide=True)
    content += crest(crest_x, 360, crest_width)
    content += badge(app, text_x + 23, 248, 48)
    content += outline(brand, text_x + 64, 260, 37, accent, 600, 100, .6)
    content += outline(lines[0], text_x, 367, title_size, "#F6F9FF", 700, 88, -.7, max_width)
    content += outline(lines[1], text_x, 367 + title_size * .94, title_size, "#F6F9FF", 700, 88, -.7, max_width)
    return svg(1280, 720, content, brand + " " + name)

def render(source, dimensions, mode):
    w, h = dimensions
    # Supersample low-resolution exports for clean small-scale edges.
    oversample = 3 if w <= 640 else 2
    pixels = svg_to_bytes(svg_string=source, width=w * oversample, height=h * oversample)
    with Image.open(io.BytesIO(pixels)) as result:
        return result.convert(mode).resize(dimensions, Image.Resampling.LANCZOS)

def export(path, source, dimensions, mode="RGB"):
    result = render(source, dimensions, mode)
    path.parent.mkdir(parents=True, exist_ok=True)
    result.save(path, optimize=True, icc_profile=SRGB)
    return result

ADAPTIVE_XML = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/shadowfoxtv_background"/>
    <foreground android:drawable="@mipmap/shadowfoxtv_foreground"/>
{monochrome}</adaptive-icon>
'''
MONO_XML = '    <monochrome android:drawable="@mipmap/shadowfoxtv_monochrome"/>\n'
