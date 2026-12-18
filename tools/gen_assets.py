#!/usr/bin/env python3
"""Gera modelos 3D das espadas (elements JSON), paleta, totems (pixel art originais) e overrides de item.
Uso: python3 tools/gen_assets.py   (rodar na raiz do projeto)"""
import json, os, struct, zlib
A = 'src/main/resources/assets'
ROT = -45  # se a espada ficar apontando para o lado errado na mao, troque para 45

def png(path, w, h, px):
    raw = b''.join(b'\x00' + b''.join(bytes(px(x, y)) for x in range(w)) for y in range(h))
    def ch(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + ch(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) + ch(b'IDAT', zlib.compress(raw)) + ch(b'IEND', b''))

# ---------- paleta de materiais (blocos 4x4 numa textura 16x16) ----------
MATS = ['steel', 'light', 'dark', 'gold', 'grip', 'red', 'black', 'brown', 'blue']
COL = {'steel': (201,209,218), 'light': (236,242,248), 'dark': (125,134,146), 'gold': (212,165,42), 'grip': (38,38,43),
       'red': (150,40,255), 'black': (43,47,54), 'brown': (90,58,34), 'blue': (46,91,255)}
def pal(x, y):
    i = (y // 4) * 4 + (x // 4)
    return COL[MATS[i]] + (255,) if i < len(MATS) else (0, 0, 0, 0)
png(f'{A}/luxury/textures/item/sword/palette.png', 16, 16, pal)
def uv(m):
    i = MATS.index(m); c, r = i % 4, i // 4
    return [c * 4 + 1, r * 4 + 1, c * 4 + 3, r * 4 + 3]

DISPLAY = {
 "gui": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
 "ground": {"rotation": [0, 0, 0], "translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
 "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
 "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
 "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
 "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
 "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}

class S:
    def __init__(self): self.e = []
    def b(self, x0, x1, y0, y1, z0, z1, m):
        f = {k: {"uv": uv(m), "texture": "#0"} for k in ("north", "east", "south", "west", "up", "down")}
        self.e.append({"from": [8 + x0, y0, 8 + z0], "to": [8 + x1, y1, 8 + z1],
                       "rotation": {"angle": ROT, "axis": "z", "origin": [8, 8, 8]}, "faces": f})
    def save(self, name):
        d = {"textures": {"0": "luxury:item/sword/palette", "particle": "luxury:item/sword/palette"}, "elements": self.e, "display": DISPLAY}
        os.makedirs(f'{A}/luxury/models/item/sword', exist_ok=True)
        json.dump(d, open(f'{A}/luxury/models/item/sword/{name}.json', 'w'))

def handle(s, y0, y1, w=0.9, mat='grip', pommel='gold'):
    s.b(-w, w, y0, y1, -w, w, mat); s.b(-w - .2, w + .2, y0 - 1, y0, -w - .2, w + .2, pommel)

def bayonet():
    s = S(); handle(s, -2, 3)
    s.b(-1.1, 1.1, 0, .6, -1.1, 1.1, 'gold'); s.b(-3, 3, 3, 4, -1, 1, 'gold')
    s.b(-.8, .8, 4, 12, -.4, .4, 'steel'); s.b(-.3, .3, 4, 12, -.5, .5, 'light'); s.b(-.6, .6, 12, 16, -.35, .35, 'steel'); s.b(-.35, .35, 16, 18, -.3, .3, 'light')
    for i in range(4): s.b(.8, 1.2, 5 + 2 * i, 5.9 + 2 * i, -.3, .3, 'dark')
    return s
def butterfly():
    s = S(); s.b(-1.9, -.9, -3, 7, -.7, .7, 'black'); s.b(.9, 1.9, -3, 7, -.7, .7, 'black')
    s.b(-1.9, 1.9, 6.5, 7.5, -.5, .5, 'gold'); s.b(-1.9, 1.9, -3.5, -2.5, -.5, .5, 'gold')
    s.b(-.7, .7, 7, 15, -.35, .35, 'steel'); s.b(-.4, .4, 15, 18.5, -.3, .3, 'light'); s.b(.7, 1.0, 7, 12, -.2, .2, 'dark')
    return s
def karambit():
    s = S(); s.b(-.9, .9, -2, 4, -.9, .9, 'grip')
    for x0, x1, y in [(-1.3, 1.3, -4), (-1.9, -1.0, -3.5), (1.0, 1.9, -3.5)]: s.b(x0, x1, y, y + (1.5 if y == -4 else 3), -.5, .5, 'gold')
    s.b(-1.2, 1.2, 4, 4.8, -.9, .9, 'gold')
    for x0, x1, y0, y1 in [(-.8, .8, 4.8, 8), (-.4, 1.2, 8, 10.5), (.2, 1.8, 10.5, 12.5), (1.0, 2.4, 12.5, 14), (1.8, 3.0, 14, 15.2), (2.6, 3.4, 15.2, 16)]:
        s.b(x0, x1, y0, y1, -.4, .4, 'steel')
    s.b(-.9, -.6, 4.8, 8, -.2, .2, 'dark')
    return s
def katana():
    s = S(); s.b(-.8, .8, -4, 4.5, -.8, .8, 'black')
    for i in range(7): s.b(-.9, .9, -3.6 + i * 1.2, -3.1 + i * 1.2, -.9, .9, 'red')
    s.b(-1.2, 1.2, -4.5, -4, -1.2, 1.2, 'gold'); s.b(-2.4, 2.4, 4.5, 5.2, -2.4, 2.4, 'gold'); s.b(-.8, .8, 5.2, 6, -.5, .5, 'gold')
    s.b(-.6, .6, 6, 20, -.35, .35, 'steel'); s.b(-.75, -.55, 6, 20, -.4, .4, 'dark'); s.b(.45, .65, 6, 20, -.2, .2, 'light')
    s.b(-.4, .4, 20, 21.5, -.3, .3, 'steel'); s.b(0, .4, 21.5, 22.2, -.25, .25, 'light')
    return s
def stiletto():
    s = S(); handle(s, -2, 3, .7, 'black'); s.b(-2.2, 2.2, 3, 3.8, -.7, .7, 'gold')
    s.b(-.45, .45, 3.8, 14, -.3, .3, 'steel'); s.b(-.15, .15, 3.8, 14, -.4, .4, 'light'); s.b(-.25, .25, 14, 17, -.25, .25, 'steel'); s.b(-.1, .1, 17, 18.5, -.15, .15, 'light')
    return s
def huntsman():
    s = S(); handle(s, -2.5, 3, 1.0, 'brown', 'black')
    s.b(-1.4, 1.4, 3, 4, -1.1, 1.1, 'black')
    s.b(-1.2, 1.2, 4, 11, -.4, .4, 'steel'); s.b(-1.2, -.9, 4, 12, -.5, .5, 'dark'); s.b(-.9, .9, 11, 14, -.35, .35, 'steel'); s.b(-.5, .5, 14, 16.5, -.3, .3, 'light'); s.b(0, .4, 16.5, 17.5, -.25, .25, 'light')
    return s
def bowie():
    s = S(); handle(s, -2.5, 2.5, 1.0, 'brown', 'gold'); s.b(-3.2, 3.2, 2.5, 3.6, -1.1, 1.1, 'gold')
    s.b(-1.5, 1.5, 3.6, 11, -.4, .4, 'steel'); s.b(-1.5, -1.2, 3.6, 13, -.5, .5, 'dark'); s.b(-1.2, 1.2, 11, 13.5, -.35, .35, 'steel')
    s.b(-.8, .8, 13.5, 15.5, -.3, .3, 'light'); s.b(-.4, .4, 15.5, 17, -.25, .25, 'light')
    return s
def dagger():
    s = S(); handle(s, -2, 3, .9, 'grip', 'gold'); s.b(-.9, .9, 0, 1, -1, 1, 'gold')
    s.b(-3, 3, 3, 4.2, -1.1, 1.1, 'gold'); s.b(-1, 1, 4.2, 14, -.4, .4, 'steel'); s.b(-.3, .3, 4.2, 14, -.5, .5, 'light'); s.b(-.6, .6, 14, 16.5, -.3, .3, 'steel'); s.b(-.3, .3, 16.5, 18, -.25, .25, 'light')
    s.b(-.9, .9, 4.4, 6, -.1, .1, 'blue')
    return s
def crescent():
    s = S(); handle(s, -2.5, 4, .9, 'grip', 'gold'); s.b(-1.6, 1.6, 4, 4.8, -1, 1, 'gold')
    s.b(-.9, .9, 4.8, 8, -.4, .4, 'steel'); s.b(-2.2, 2.2, 8, 10, -.4, .4, 'steel')
    s.b(-3.2, -1.8, 10, 12.5, -.35, .35, 'steel'); s.b(1.8, 3.2, 10, 12.5, -.35, .35, 'steel')
    s.b(-3.6, -2.6, 12.5, 15.5, -.3, .3, 'light'); s.b(2.6, 3.6, 12.5, 15.5, -.3, .3, 'light')
    s.b(-3.4, -2.8, 15.5, 17.5, -.25, .25, 'light'); s.b(2.8, 3.4, 15.5, 17.5, -.25, .25, 'light'); s.b(-.4, .4, 8, 10.5, -.3, .3, 'red')
    return s

SWORDS = ['bayonet', 'butterfly', 'karambit', 'katana', 'stiletto', 'huntsman', 'bowie', 'dagger', 'crescent']
for n in SWORDS: globals()[n]().save(n)

# ---------- totems originais (pixel art 16x16, simetricos) ----------
HALF = ["........", "...bbbbb", "..baaaaa", ".baaaaaa", ".baeaaaa", ".baaaaaa", ".baaaamm", "..baaaaa",
        "...bbbbb", ".bbccccc", "bcdddddd", "bcdddgdd", ".bcddddd", "..bcdddd", "...bbbbb", "........"]
ROWS = [h + h[::-1] for h in HALF]
TOTEMS = {  # a=rosto b=contorno c=detalhe d=corpo e=olho m=boca g=gema
 'phantom': dict(a=(205,215,235), b=(40,44,70), c=(110,120,200), d=(70,80,150), e=(20,20,40), m=(60,60,100), g=(255,255,255)),
 'ember':   dict(a=(255,190,120), b=(70,20,10), c=(255,120,20), d=(190,50,20), e=(40,10,5), m=(120,30,10), g=(255,230,80)),
 'frost':   dict(a=(225,245,255), b=(30,70,110), c=(120,200,255), d=(60,140,220), e=(10,40,80), m=(50,100,160), g=(255,255,255)),
 'toxic':   dict(a=(190,235,140), b=(20,60,20), c=(90,200,50), d=(40,130,40), e=(10,30,10), m=(30,90,30), g=(240,255,90)),
 'solar':   dict(a=(255,240,170), b=(90,60,10), c=(255,200,40), d=(230,150,20), e=(60,35,5), m=(150,90,10), g=(255,255,255)),
 'royal':   dict(a=(230,200,255), b=(40,15,80), c=(255,210,60), d=(110,40,200), e=(30,10,60), m=(80,30,140), g=(255,60,120)),
 'shadow':  dict(a=(120,120,130), b=(10,10,14), c=(60,60,70), d=(30,30,38), e=(255,40,60), m=(70,70,80), g=(255,40,60)),
 'sakura':  dict(a=(255,225,235), b=(110,40,70), c=(255,150,190), d=(235,100,150), e=(70,20,40), m=(180,70,110), g=(255,255,255)),
 'oracle':  dict(a=(215,240,230), b=(10,60,60), c=(40,200,190), d=(20,120,130), e=(5,30,35), m=(20,90,95), g=(255,215,80)),
}
for n, p in TOTEMS.items():
    png(f'{A}/luxury/textures/item/totem/{n}.png', 16, 16, lambda x, y, p=p: (p[ROWS[y][x]] + (255,)) if ROWS[y][x] in p else (0, 0, 0, 0))
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"luxury:item/totem/{n}"}}, open(f'{A}/luxury/models/item/totem/{n}.json', 'w'))

# ---------- overrides nos itens vanilla (custom_model_data) ----------
os.makedirs(f'{A}/minecraft/models/item', exist_ok=True)
for t in ['wooden', 'stone', 'iron', 'golden', 'diamond', 'netherite']:
    ov = [{"predicate": {"custom_model_data": i + 1}, "model": f"luxury:item/sword/{n}"} for i, n in enumerate(SWORDS)]
    json.dump({"parent": "minecraft:item/handheld", "textures": {"layer0": f"minecraft:item/{t}_sword"}, "overrides": ov}, open(f'{A}/minecraft/models/item/{t}_sword.json', 'w'), indent=1)
ov = [{"predicate": {"custom_model_data": i + 1}, "model": f"luxury:item/totem/{n}"} for i, n in enumerate(TOTEMS)]
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "minecraft:item/totem_of_undying"}, "overrides": ov}, open(f'{A}/minecraft/models/item/totem_of_undying.json', 'w'), indent=1)
print('ok', len(SWORDS), 'espadas,', len(TOTEMS), 'totems')
