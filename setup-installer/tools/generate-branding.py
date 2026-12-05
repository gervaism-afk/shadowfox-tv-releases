"""Extend the existing ShadowFox app icon system; artwork is pre-rendered for SDK builds."""
from pathlib import Path
import hashlib, json, shutil, sys
import brand_style as style

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'app/res'
ASSETS = ROOT / 'branding'
SETUP = ('Platinum Setup', 'ShadowFoxTV', ('Platinum', 'Setup'), '#FFD18A', '#9A651D', '#503717',
    '<path d="M50 21V56M36 44L50 58L64 44M25 61V75H75V61" fill="none" stroke="currentColor" stroke-width="8" stroke-linecap="round" stroke-linejoin="round"/>')
VPN = ('Ultimate VPN', 'ShadowFoxTV', ('Ultimate', 'VPN'), '#92C3FF', '#2766AF', '#183459',
    '<path d="M50 19L76 29V48Q76 69 50 82Q24 69 24 48V29Z"/><path d="M37 49L46 58L65 38" fill="none" stroke="ACCENT" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>')

def write(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text('\n'.join(line.rstrip() for line in text.splitlines())+'\n', encoding='utf-8', newline='\n')

square, banner, fire = style.square(SETUP), style.wide(SETUP), style.wide(SETUP, fire=True)
layers = style.adaptive_layers(SETUP)
for name, svg in [('square', square), ('tv-banner', banner), ('fire-tv-tile', fire), *layers.items()]:
    write(ASSETS / (name + '.svg'), svg)
style.export(ASSETS/'setup-icon-512.png', square, (512,512), 'RGBA')
style.export(ASSETS/'setup-tv-banner-1280.png', banner, (1280,720))
style.export(ASSETS/'setup-fire-tv-tile-1280.png', fire, (1280,720))
style.export(RES/'drawable-nodpi/brand.png', square, (192,192), 'RGBA')
style.export(RES/'drawable-nodpi/banner.png', banner, (320,180))
style.export(RES/'drawable-nodpi/setup_fire_tv_tile.png', fire, (640,360))
for density, icon, layer, width in zip(style.DENSITIES,(80,120,160,240,320),(108,162,216,324,432),(160,240,320,480,640)):
    folder=RES/('mipmap-'+density)
    style.export(folder/'setup_icon.png',square,(icon,icon),'RGBA')
    style.export(folder/'setup_banner.png',banner,(width,width*9//16))
    for name, svg in layers.items():
        style.export(folder/('setup_'+name+'.png'),svg,(layer,layer),'RGB' if name=='background' else 'RGBA')
adaptive='''<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
  <background android:drawable="@mipmap/setup_background"/>
  <foreground android:drawable="@mipmap/setup_foreground"/>
{mono}</adaptive-icon>
'''
write(RES/'mipmap-anydpi-v26/setup_icon.xml',adaptive.format(mono=''))
write(RES/'mipmap-anydpi-v33/setup_icon.xml',adaptive.format(mono='  <monochrome android:drawable="@mipmap/setup_monochrome"/>\n'))
write(RES/'mipmap-television-anydpi-v33/setup_icon.xml',adaptive.format(mono=''))
for id, app in zip(('player','movies','cleaner','launcher','vpn'),(*style.APPS,VPN)):
    style.export(RES/('drawable-nodpi/collection_'+id+'.png'),style.square(app),(128,128),'RGBA')
files=sorted(p for p in RES.rglob('*') if p.is_file())
receipt={'description':'Metallic ShadowFox collection design, extended with amber installer badge for Platinum Setup',
         'originalSha256':hashlib.sha256(style.ORIGINAL.read_bytes()).hexdigest(),
         'exports':{str(p.relative_to(RES)):hashlib.sha256(p.read_bytes()).hexdigest() for p in files}}
(ROOT/'branding.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8',newline='\n')
print('Generated matching app, adaptive, themed, TV, Fire TV and collection-card artwork.')
