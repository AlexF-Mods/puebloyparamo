#!/usr/bin/env python3
"""Genera los 31 bloques añadidos en la 2.1.0: texturas, modelos, estados, ítems, recetas, botín, etiquetas y textos.

Uso, desde la carpeta del mod: python3 tools/build_blocks.py
Las variantes de color y la teja envejecida salen de recolorear las texturas que ya existían. Es determinista.
"""
import json, os, random, struct, zlib

ID = 'puebloyparamo'
RES = 'src/main/resources/'
ASSETS, DATA = f'{RES}assets/{ID}/', f'{RES}data/{ID}/'


# ---------- PNG ----------
def read_png(name):
    raw = open(f'{ASSETS}textures/{name}.png', 'rb').read()
    w, h, depth, kind = struct.unpack('>IIBB', raw[16:26])
    assert (depth, kind) == (8, 6), name
    pos, data = 8, b''
    while pos < len(raw):
        size, tag = struct.unpack('>I4s', raw[pos:pos + 8])
        if tag == b'IDAT':
            data += raw[pos + 8:pos + 8 + size]
        pos += size + 12
    data, stride, prev, rows = zlib.decompress(data), w * 4, bytearray(w * 4), []
    for y in range(h):
        f, line = data[y * (stride + 1)], bytearray(data[y * (stride + 1) + 1:(y + 1) * (stride + 1)])
        for i in range(stride):
            a, b, c = line[i - 4] if i >= 4 else 0, prev[i], prev[i - 4] if i >= 4 else 0
            p = a + b - c
            paeth = min((abs(p - a), 0, a), (abs(p - b), 1, b), (abs(p - c), 2, c))[2]
            line[i] = (line[i] + (0, a, b, (a + b) // 2, paeth)[f]) & 255
        rows.append([tuple(line[i:i + 4]) for i in range(0, stride, 4)])
        prev = line
    return rows


def write_png(name, rows):
    chunk = lambda tag, d: struct.pack('>I', len(d)) + tag + d + struct.pack('>I', zlib.crc32(tag + d))
    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in rows)
    path = f'{ASSETS}textures/{name}.png'
    with open(path, 'wb') as out:
        out.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', len(rows[0]), len(rows), 8, 6, 0, 0, 0))
                  + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


class Canvas:
    def __init__(self, seed, base=None):
        self.rng = random.Random(seed)
        self.px = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
        if base:
            self.rect(0, 0, 16, 16, base)

    def rect(self, x, y, w, h, color, noise=5):
        for j in range(y, y + h):
            for i in range(x, x + w):
                self.dot(i, j, color, noise)

    def dot(self, x, y, color, noise=0):
        if 0 <= x < 16 and 0 <= y < 16:
            d = self.rng.randint(-noise, noise)
            self.px[y][x] = tuple(max(0, min(255, c + d)) for c in color) + (255,)


def recolor(source, target, change):
    write_png(target, [[p if p[3] == 0 else (*change(x, y, *p[:3]), p[3]) for x, p in enumerate(row)]
                       for y, row in enumerate(read_png(source))])


def tint(color):
    """Conserva la luz de cada píxel y cambia su color. La luz se mide sobre el tono medio de la textura."""
    def change(x, y, r, g, b):
        light = max(r, g, b) / 190
        return tuple(max(0, min(255, round(c * light))) for c in color)
    return change


# ---------- Datos ----------
def dump(path, value):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as out:
        out.write(json.dumps(value, indent=2, ensure_ascii=False) + '\n')


def load(path):
    return json.load(open(path, encoding='utf-8'))


def model(name, parent, **textures):
    dump(f'{ASSETS}models/block/{name}.json', {'parent': parent, 'textures': {k: f'{ID}:block/{v}' for k, v in textures.items()}})


def item(name, ref=None):
    dump(f'{ASSETS}items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{ID}:{ref or "block/" + name}'}})


def copy(source, target, *files):
    """Copia un bloque existente cambiándole el nombre."""
    for file in files:
        text = open(f'{RES}{file.format(source)}', encoding='utf-8').read().replace(source, target)
        with open(f'{RES}{file.format(target)}', 'w', encoding='utf-8') as out:
            out.write(text)


def drops_itself(name):
    copy('bahareque', name, f'data/{ID}/loot_table/blocks/{{}}.json')


def shaped(name, count, pattern, **key):
    dump(f'{DATA}recipe/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': pattern,
                                      'key': key, 'result': {'id': f'{ID}:{name}', 'count': count}})


def stonecut(source, name, count):
    dump(f'{DATA}recipe/{name}_stonecutting.json', {'type': 'minecraft:stonecutting', 'ingredient': f'{ID}:{source}',
                                                    'result': {'id': f'{ID}:{name}', 'count': count}})


BLOCKSTATE, LOOT = f'assets/{ID}/blockstates/{{}}.json', f'data/{ID}/loot_table/blocks/{{}}.json'
TAGS = {}


def tag(name, *blocks):
    TAGS.setdefault(name, []).extend(f'{ID}:{b}' for b in blocks)


def cube(name, tool):
    model(name, 'minecraft:block/cube_all', all=name)
    dump(f'{ASSETS}blockstates/{name}.json', {'variants': {'': {'model': f'{ID}:block/{name}'}}})
    item(name)
    drops_itself(name)
    tag(f'mineable/{tool}', name)


def stairs_and_slab(name, tool, models=True, stone=False):
    stairs, slab = name + '_stairs', name + '_slab'
    if models:
        for suffix, parent in (('', 'stairs'), ('_inner', 'inner_stairs'), ('_outer', 'outer_stairs')):
            model(stairs + suffix, f'minecraft:block/{parent}', bottom=name, top=name, side=name)
        model(slab, 'minecraft:block/slab', bottom=name, top=name, side=name)
        model(slab + '_top', 'minecraft:block/slab_top', bottom=name, top=name, side=name)
        copy('adoquin_colonial_stairs', stairs, BLOCKSTATE)
        copy('adoquin_colonial', name, f'assets/{ID}/blockstates/{{}}_slab.json')
    copy('adoquin_colonial_stairs', stairs, LOOT)
    copy('adoquin_colonial_slab', slab, LOOT)
    item(stairs)
    item(slab)
    shaped(stairs, 4, ['T  ', 'TT ', 'TTT'], T=f'{ID}:{name}')
    shaped(slab, 6, ['TTT'], T=f'{ID}:{name}')
    if stone:
        stonecut(name, stairs, 1)
        stonecut(name, slab, 2)
    tag(f'mineable/{tool}', stairs, slab)
    tag('stairs', stairs)
    tag('slabs', slab)


def fence(name):
    for suffix in ('post', 'side', 'inventory'):
        model(f'{name}_{suffix}', f'minecraft:block/fence_{suffix}', texture=name)
    copy('balcon_azul', name, BLOCKSTATE, LOOT)
    item(name, f'block/{name}_inventory')
    tag('fences', name)
    tag('mineable/axe', name)


# ---------- Texturas ----------
COLORS = {'azul': (40, 98, 184), 'verde': (46, 122, 74), 'rojo': (184, 46, 46), 'roja': (184, 46, 46),
          'amarillo': (224, 172, 40), 'blanco': (226, 222, 210), 'madera': (120, 74, 40)}


def tapia():
    c = Canvas('tapia')
    layers = [(178, 128, 82), (164, 114, 70), (186, 138, 92), (156, 106, 66)]
    for i, base in enumerate(layers):
        c.rect(0, i * 4, 16, 4, base, 6)
        c.rect(0, i * 4 + 3, 16, 1, tuple(v - 26 for v in base), 5)
    for x, y in ((3, 1), (11, 5), (6, 9), (13, 13), (1, 13), (9, 2), (4, 6), (14, 10)):
        c.dot(x, y, (206, 170, 128), 8)
        c.dot(x + 1, y, (128, 88, 54), 4)
    # Huecos que dejaban los palos del encofrado
    for x, y in ((10, 9),):
        c.rect(x, y, 2, 2, (104, 70, 44), 3)
        c.dot(x, y + 2, (196, 150, 104), 3)
        c.dot(x + 1, y + 2, (196, 150, 104), 3)
    write_png('block/tapia_pisada', c.px)


def guadua():
    c = Canvas('guadua')
    tones = [(150, 152, 70), (172, 164, 84), (138, 144, 62), (164, 158, 78)]
    for i, base in enumerate(tones):
        x = i * 4
        for dx, d in enumerate((-22, 14, 0, -34)):
            c.rect(x + dx, 0, 1, 16, tuple(v + d for v in base), 4)
        for y in ((3 + i * 5) % 16, (11 + i * 5) % 16):
            c.rect(x, y, 4, 1, (212, 206, 158), 5)
            c.rect(x, (y + 1) % 16, 4, 1, (96, 98, 46), 4)
    write_png('block/guadua', c.px)
    c = Canvas('guadua_top', (112, 106, 56))
    for i in range(4):
        for j in range(4):
            x, y = i * 4, j * 4
            ring = (186, 178, 104) if (i + j) % 2 else (168, 164, 90)
            for dx, dy in ((1, 0), (2, 0), (0, 1), (0, 2), (3, 1), (3, 2), (1, 3), (2, 3)):
                c.dot(x + dx, y + dy, ring, 6)
            c.rect(x + 1, y + 1, 2, 2, (146, 124, 72), 5)
    write_png('block/guadua_top', c.px)
    # Esterilla: la guadua abierta y aplanada, en tiras verticales con nudos y grietas
    c = Canvas('esterilla', (206, 176, 112))
    for x in range(0, 16, 2):
        shade = c.rng.choice((-14, -4, 6, 12))
        c.rect(x, 0, 2, 16, tuple(v + shade for v in (204, 174, 110)), 5)
        top = c.rng.randrange(0, 6)
        c.rect(x + 1, top, 1, 9, (152, 122, 70), 5)
        c.rect(x, (top + 11) % 16, 2, 1, (168, 138, 80), 4)
    write_png('block/esterilla_guadua', c.px)


def weathered(x, y, r, g, b):
    """Teja vieja: apagada, con manchas oscuras de lluvia y musgo en las sombras."""
    fine = random.Random(f'{x}:{y}')
    rng = random.Random(f'{(x + fine.randint(-1, 1)) // 7},{(y + fine.randint(-1, 1)) // 6}')
    grey = (r + g + b) / 3
    r, g, b = (v * 0.55 + grey * 0.45 for v in (r, g, b))
    r, g, b = r * 0.86, g * 0.9, b * 0.9
    patch = rng.random()
    if patch < 0.1:
        r, g, b = r * 0.6 + 14, g * 0.7 + 34, b * 0.55 + 10
    elif patch < 0.3:
        r, g, b = r * 0.8, g * 0.82, b * 0.84
    light = fine.randint(-4, 4)
    return tuple(max(0, min(255, round(v + light))) for v in (r, g, b))


def window(color):
    """Atlas de la ventana: izquierda, tabla de la contraventana; centro, el marco; derecha, los barrotes."""
    base = COLORS[color]
    dark, light = tuple(int(v * .62) for v in base), tuple(min(255, int(v * 1.22) + 8) for v in base)
    c = Canvas('window' + color, base)
    for y0, h in ((0, 6), (6, 6)):
        c.rect(0, y0, 6, h, dark, 3)
        c.rect(1, y0 + 1, 4, h - 2, light, 4)
        c.rect(2, y0 + 2, 3, h - 3, base, 4)
    c.rect(0, 12, 6, 4, dark, 4)
    bars = (226, 218, 200) if color != 'madera' else (156, 104, 62)
    c.rect(8, 0, 4, 16, base, 5)
    c.rect(8, 0, 1, 16, light, 4)
    c.rect(11, 0, 1, 16, dark, 3)
    c.rect(12, 0, 4, 16, bars, 5)
    write_png(f'block/ventana_{color}', c.px)


def flowers(name, petal, heart):
    c = Canvas('flor' + name)
    leaf, dark = (62, 128, 52), (40, 92, 38)
    for x in range(16):
        depth = 10 + c.rng.randint(-3, 4)
        for y in range(5, depth + 1):
            if c.rng.random() < 0.78:
                c.dot(x, y, leaf if c.rng.random() < .6 else dark, 8)
    blooms = ((1, 3), (5, 1), (9, 3), (13, 2), (3, 7), (11, 7), (7, 6), (14, 9))
    for x, y in blooms:
        for stem in range(y, 7):
            c.dot(x, stem, dark, 6)
    for x, y in blooms:
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1)):
            c.dot(x + dx, y + dy, petal, 12)
        c.dot(x, y, heart, 4)
    write_png(f'block/flores_{name}', c.px)


def planter():
    c = Canvas('macetero', (150, 82, 50))
    c.rect(0, 0, 16, 1, (190, 114, 74), 4)
    c.rect(0, 1, 16, 1, (122, 62, 38), 4)
    c.rect(0, 5, 16, 1, (110, 56, 34), 4)
    c.rect(0, 8, 16, 8, (70, 48, 32), 8)
    write_png('block/macetero', c.px)


# ---------- Modelos propios ----------
def box(frm, to, tex, uvs=None, faces='north south east west up down', **extra):
    return {'from': frm, 'to': to, **extra,
            'faces': {f: {'uv': (uvs or {}).get(f) or uvs['*'], 'texture': '#' + tex} for f in faces.split()}}


def window_model(color, opened):
    frame, leaf, edge = {'*': [8, 0, 12, 16]}, [0, 0, 6, 12], [0, 12, 6, 13]
    bar = {'*': [13, 1, 14, 15]}
    parts = [box([0, 0, 1], [2, 16, 5], 'all', frame), box([14, 0, 1], [16, 16, 5], 'all', frame),
             box([2, 0, 0], [14, 2, 5], 'all', frame), box([2, 14, 0], [14, 16, 5], 'all', frame),
             box([2, 7.5, 1.75], [14, 8.5, 2.75], 'all', bar, 'north south up down')]
    parts += [box([x, 2, 1.5], [x + 1, 14, 2.5], 'all', bar, 'north south east west') for x in (4, 6.25, 8.75, 11)]
    if opened:
        side = {'*': edge, 'east': leaf, 'west': leaf}
        parts += [box([2, 2, 4], [3, 14, 10], 'all', side), box([13, 2, 4], [14, 14, 10], 'all', side)]
    else:
        side = {'*': edge, 'north': leaf, 'south': leaf}
        parts += [box([2, 2, 4], [8, 14, 5], 'all', side), box([8, 2, 4], [14, 14, 5], 'all', {**side, 'north': [6, 0, 0, 12], 'south': [6, 0, 0, 12]})]
    name = f'ventana_{color}' + ('_open' if opened else '')
    dump(f'{ASSETS}models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': {
        'particle': f'{ID}:block/ventana_{color}', 'all': f'{ID}:block/ventana_{color}'}, 'elements': parts})


def planter_model(name):
    clay = {'*': [0, 0, 16, 6], 'up': [0, 8, 16, 14], 'down': [0, 2, 16, 6]}
    side = {'*': [2, 0, 7, 6]}
    parts = [box([1, 2, 10], [15, 8, 16], 'pot', {**clay, 'east': side['*'], 'west': side['*']})]
    for z in (9.5, 12.5):
        up = z > 10
        frm, to = [0, 6 if up else 0, z], [16, 16 if up else 10, z]
        uv = [0, 0, 16, 10] if up else [0, 1, 16, 11]
        parts.append(box(frm, to, 'flower', {'north': uv, 'south': uv, '*': uv}, 'north south', shade=False))
    parts.append(box([0, 6, 14.5], [16, 14, 14.5], 'flower', {'*': [16, 1, 0, 9]}, 'north south', shade=False))
    dump(f'{ASSETS}models/block/maceta_{name}.json', {'parent': 'minecraft:block/block', 'gui_light': 'front', 'textures': {
        'particle': f'{ID}:block/macetero', 'pot': f'{ID}:block/macetero', 'flower': f'{ID}:block/flores_{name}'}, 'elements': parts})


# Letreros de tienda: dibujos de 12x12. '.' es el fondo; los demás colores salen de INK
INK = {'o': (52, 32, 22), 'w': (244, 236, 214), 'r': (196, 52, 44), 'g': (74, 138, 62), 'y': (232, 180, 62), 'b': (140, 86, 44),
       's': (150, 158, 166), 'S': (206, 212, 218), 'k': (40, 40, 44), 't': (222, 190, 132), 'c': (176, 84, 48)}
SIGNS = {
    'tienda': ((44, 98, 160), 'minecraft:apple', 'Letrero de tienda', 'Shop Sign', [
        '............', '......og....', '..rr.ogg.yy.', '.rrrror.yyy.', '.rwrrrryyy..', '.rrrrrryyyo.', 'obbbbbbbbbbo', 'otbtbtbtbtbo',
        '.obtbtbtbbo.', '.otbtbtbtbo.', '..oooooooo..', '............']),
    'taller': ((222, 176, 58), 'minecraft:iron_ingot', 'Letrero de taller', 'Workshop Sign', [
        '............', '.oo.oo......', '.oSooSo.....', '.osSSso.....', '..osSSo.....', '...osSSo....', '....osSSo...', '.....osSSoo.',
        '......osSSso', '......oSooSo', '.......oo.oo', '............']),
    'fonda': ((58, 124, 84), 'minecraft:bowl', 'Letrero de fonda', 'Eatery Sign', [
        '...w...w....', '....w...w...', '...w...w....', '............', '.oooooooooo.', 'occcccccccco', 'o.occcccco.o', 'ooccccccccoo',
        '..occcccco..', '..obccccbo..', '...oooooo...', '............']),
    'panaderia': ((176, 62, 52), 'minecraft:bread', 'Letrero de panadería', 'Bakery Sign', [
        '............', '............', '...oooooo...', '..oyyyyyyo..', '.oywyywyyyo.', 'oyywyywyywyo', 'oyyywyywyywo', 'obyyyyyyyybo',
        '.obbbbbbbbo.', '..oooooooo..', '............', '............']),
    'sombreros': ((92, 60, 128), 'minecraft:wheat', 'Letrero de sombrerería', 'Hatter Sign', [
        '............', '............', '....oooo....', '...ottttt...', '...okkkko...', '...otttto...', '...okkkko...', 'ooottttttooo',
        'otktktktktko', '.otttttttto.', '..oooooooo..', '............']),
    'musica': ((36, 118, 130), 'minecraft:note_block', 'Letrero de música', 'Music Sign', [
        '............', '.ooo....ooo.', '.orrowowrro.', '.orwowowrwo.', '.orrowowrro.', '.orwowowrwo.', '.orrowowrro.', '.orwowowrwo.',
        '.orrowowrro.', '.ooo....ooo.', '............', '............']),
}


def sign(kind, paint, art):
    """Tabla pintada que cuelga de un soporte de hierro, perpendicular a la pared: se ve por las dos caras."""
    wood, iron = (112, 72, 42), (58, 60, 66)
    rows = [[(0, 0, 0, 0)] * 16 for _ in range(16)]
    for y in range(12):
        for x in range(12):
            if x in (0, 11) or y in (0, 11):
                shade = 18 if x == 0 or y == 0 else -16
                color = tuple(c + shade for c in wood)
            else:
                speck = ((x * 7 + y * 13) % 5 - 2) * 2
                color = tuple(max(0, min(255, c + speck)) for c in paint)
            if art[y][x] != '.':
                color = INK[art[y][x]]
            rows[y][x] = (*color, 255)
    for y in range(16):
        for x in range(12, 16):
            rows[y][x] = (*(c + (x - 13) * 8 for c in wood), 255)
    for y in range(12, 16):
        for x in range(12):
            rows[y][x] = (*(c + (14 - y) * 10 for c in iron), 255)
    write_png(f'block/letrero_{kind}', rows)
    face, edge, metal = [0, 0, 12, 12], [12, 0, 14, 12], [0, 12, 12, 13]
    dump(f'{ASSETS}models/block/letrero_{kind}.json', {'parent': 'minecraft:block/block', 'gui_light': 'front', 'display': {
        'gui': {'rotation': [0, 90, 0], 'scale': [1.1, 1.1, 1.1]}}, 'textures': {
        'particle': f'{ID}:block/letrero_{kind}', 'sign': f'{ID}:block/letrero_{kind}'}, 'elements': [
            box([7, 1, 2], [9, 13, 14], 'sign', {'east': face, 'west': face, '*': edge}),
            box([7.5, 14, 1], [8.5, 15, 16], 'sign', {'*': metal}),
            box([7.5, 13, 4], [8.5, 14, 5], 'sign', {'*': [0, 12, 1, 13]}, 'north south east west'),
            box([7.5, 13, 11], [8.5, 14, 12], 'sign', {'*': [0, 12, 1, 13]}, 'north south east west'),
            box([6.5, 12, 15], [9.5, 16, 16], 'sign', {'*': [0, 12, 3, 16]})]})


def shutter(block, paint):
    """Lámina de listones acanalados que se repite sin costuras; la fila de abajo de la textura es la tapa del rollo."""
    rows = []
    for y in range(16):
        shade = (26, 8, -8, -34)[y % 4]
        rows.append([(*(max(0, min(255, c + shade + ((x * 5 + y * 11) % 7 - 3))) for c in paint), 255) for x in range(16)])
    write_png(f'block/{block}', rows)
    rows = []
    for y in range(16):
        for_roll = (30, 14, 0, -14, -30, -44)[min(5, y)]
        rows.append([(*(max(0, min(255, (c + 70) // 2 + for_roll - (24 if x in (0, 15) else 0))) for c in paint), 255) for x in range(16)])
    write_png(f'block/{block}_rollo', rows)
    textures = {'particle': f'{ID}:block/{block}', 'slats': f'{ID}:block/{block}', 'roll': f'{ID}:block/{block}_rollo'}
    panel = box([0, 0, 7], [16, 16, 9], 'slats', {'north': [0, 0, 16, 16], 'south': [0, 0, 16, 16], '*': [0, 0, 2, 16],
                                                  'up': [0, 0, 16, 2], 'down': [0, 12, 16, 14]})
    roll = box([0, 11, 5], [16, 16, 11], 'roll', {'north': [0, 0, 16, 5], 'south': [0, 0, 16, 5], '*': [0, 0, 6, 5],
                                                  'up': [0, 0, 16, 3], 'down': [0, 4, 16, 7]})
    for suffix, elements in (('', [panel]), ('_top', [panel, roll]), ('_open_top', [roll]), ('_open', [])):
        dump(f'{ASSETS}models/block/{block}{suffix}.json', {'parent': 'minecraft:block/block', 'textures': textures, 'elements': elements})
    dump(f'{ASSETS}blockstates/{block}.json', {'variants': {
        f'facing={facing},open={str(opened).lower()},top={str(top).lower()}': {
            'model': f'{ID}:block/{block}' + ('_open' if opened else '') + ('_top' if top else ''), **({'y': y} if y else {})}
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))
        for opened in (False, True) for top in (False, True)}})


def facing_variants(name, opens):
    variants = {}
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for state in ((False, True) if opens else (None,)):
            key = f'facing={facing}' + ('' if state is None else f',open={str(state).lower()}')
            variants[key] = {'model': f'{ID}:block/{name}' + ('_open' if state else ''), **({'y': y} if y else {})}
    dump(f'{ASSETS}blockstates/{name}.json', {'variants': variants})


# ---------- Bloques ----------
NAMES = {}


def name(block, es, en):
    NAMES[block] = (es, en)


def build():
    for base, es, en, tool in (('bahareque', 'bahareque', 'Bahareque', 'axe'),
                               ('bahareque_encalado', 'bahareque encalado', 'Whitewashed Bahareque', 'pickaxe')):
        stairs_and_slab(base, tool)
        name(base + '_stairs', f'Escaleras de {es}', f'{en} Stairs')
        name(base + '_slab', f'Losa de {es}', f'{en} Slab')

    tapia()
    cube('tapia_pisada', 'pickaxe')
    stairs_and_slab('tapia_pisada', 'pickaxe', stone=True)
    copy('adoquin_colonial', 'tapia_pisada', *(f'assets/{ID}/models/block/{{}}_wall_{s}.json' for s in ('post', 'side', 'side_tall', 'inventory')),
         f'assets/{ID}/blockstates/{{}}_wall.json', f'data/{ID}/loot_table/blocks/{{}}_wall.json', f'assets/{ID}/items/{{}}_wall.json')
    shaped('tapia_pisada', 4, ['DG', 'GD'], D='minecraft:packed_mud', G='minecraft:gravel')
    shaped('tapia_pisada_wall', 6, ['AAA', 'AAA'], A=f'{ID}:tapia_pisada')
    stonecut('tapia_pisada', 'tapia_pisada_wall', 1)
    tag('mineable/pickaxe', 'tapia_pisada_wall')
    tag('walls', 'tapia_pisada_wall')
    name('tapia_pisada', 'Tapia pisada', 'Rammed Earth')
    name('tapia_pisada_stairs', 'Escaleras de tapia pisada', 'Rammed Earth Stairs')
    name('tapia_pisada_slab', 'Losa de tapia pisada', 'Rammed Earth Slab')
    name('tapia_pisada_wall', 'Muro de tapia pisada', 'Rammed Earth Wall')

    old = 'teja_envejecida'
    for part in ('', '_bottom', '_side_edge', '_side_front'):
        recolor(f'block/teja_barro{part}', f'block/{old}{part}', weathered)
    for part in ('', '_stairs', '_stairs_inner', '_stairs_outer', '_slab', '_slab_top'):
        copy('teja_barro', old, f'assets/{ID}/models/block/{{}}{part}.json')
    for part in ('', '_stairs', '_slab'):
        copy('teja_barro', old, f'assets/{ID}/blockstates/{{}}{part}.json')
    item(old)
    drops_itself(old)
    tag('mineable/pickaxe', old)
    stairs_and_slab(old, 'pickaxe', models=False, stone=True)
    shaped(old, 8, ['TTT', 'TMT', 'TTT'], T=f'{ID}:teja_barro', M='minecraft:moss_block')
    name(old, 'Teja envejecida', 'Aged Clay Roof Tile')
    name(old + '_stairs', 'Escaleras de teja envejecida', 'Aged Clay Roof Tile Stairs')
    name(old + '_slab', 'Losa de teja envejecida', 'Aged Clay Roof Tile Slab')

    guadua()
    for suffix, parent in (('', 'cube_column'), ('_horizontal', 'cube_column_horizontal')):
        model('guadua' + suffix, f'minecraft:block/{parent}', end='guadua_top', side='guadua')
    dump(f'{ASSETS}blockstates/guadua.json', {'variants': {
        'axis=x': {'model': f'{ID}:block/guadua_horizontal', 'x': 90, 'y': 90}, 'axis=y': {'model': f'{ID}:block/guadua'},
        'axis=z': {'model': f'{ID}:block/guadua_horizontal', 'x': 90}}})
    item('guadua')
    drops_itself('guadua')
    tag('mineable/axe', 'guadua')
    shaped('guadua', 2, ['BBB', 'B B', 'BBB'], B='minecraft:bamboo')
    cube('esterilla_guadua', 'axe')
    stairs_and_slab('esterilla_guadua', 'axe')
    shaped('esterilla_guadua', 4, ['GG', 'GG'], G=f'{ID}:guadua')
    for suffix in ('post', 'side', 'inventory'):
        model(f'cerca_guadua_{suffix}', f'minecraft:block/fence_{suffix}', texture='guadua')
    copy('balcon_azul', 'cerca_guadua', BLOCKSTATE, LOOT)
    item('cerca_guadua', 'block/cerca_guadua_inventory')
    tag('fences', 'cerca_guadua')
    tag('mineable/axe', 'cerca_guadua')
    shaped('cerca_guadua', 6, ['GSG', 'GSG'], G=f'{ID}:guadua', S='minecraft:stick')
    name('guadua', 'Haz de guadua', 'Guadua Bundle')
    name('esterilla_guadua', 'Esterilla de guadua', 'Guadua Matting')
    name('esterilla_guadua_stairs', 'Escaleras de esterilla de guadua', 'Guadua Matting Stairs')
    name('esterilla_guadua_slab', 'Losa de esterilla de guadua', 'Guadua Matting Slab')
    name('cerca_guadua', 'Cerca de guadua', 'Guadua Fence')

    dyes = {'rojo': 'red', 'roja': 'red', 'verde': 'green', 'amarillo': 'yellow', 'azul': 'blue', 'blanco': 'white'}
    english = {'rojo': 'Red', 'roja': 'Red', 'verde': 'Green', 'amarillo': 'Yellow', 'azul': 'Blue', 'blanco': 'White'}
    for color, stripe in (('rojo', 'amarillo'), ('verde', 'amarillo'), ('amarillo', 'azul')):
        block = f'zocalo_{color}'

        def paint(x, y, r, g, b, color=color, stripe=stripe):
            if y < 8:
                return r, g, b
            return tuple(max(0, min(255, round(c * (max(r, g, b) / 170)))) for c in COLORS[stripe if y == 8 else color])
        recolor('block/zocalo_colonial', f'block/{block}', paint)
        cube(block, 'pickaxe')
        shaped(block, 4, ['EEE', 'EAE'], E=f'{ID}:bahareque_encalado', A=f'minecraft:{dyes[color]}_dye')
        name(block, f'Zócalo colonial {color}', f'{english[color]} Colonial Baseboard')

    for color in ('verde', 'blanco'):
        block = f'balcon_{color}'
        recolor('block/balcon_azul', f'block/{block}', tint(COLORS[color]))
        fence(block)
        shaped(block, 4, ['PDP', 'P P'], P='#minecraft:planks', D=f'minecraft:{dyes[color]}_dye')
        name(block, f'Balcón colonial {color}', f'{english[color]} Colonial Balcony')

    for color in ('azul', 'verde', 'roja'):
        block = f'puerta_{color}'

        def paint(x, y, r, g, b, color=color):
            if r - b > 85 or max(r, g, b) < 58 and r - b < 18:  # herrajes dorados y ventanilla
                return r, g, b
            light = 0.35 + max(r, g, b) / 170
            return tuple(max(0, min(255, round(c * light))) for c in COLORS[color])
        for texture in ('block/{}_bottom', 'block/{}_top', 'item/{}'):
            recolor(texture.format('puerta_tallada'), texture.format(block), paint)
        copy('puerta_tallada', block, BLOCKSTATE, LOOT, f'assets/{ID}/items/{{}}.json', f'assets/{ID}/models/item/{{}}.json',
             *(f'assets/{ID}/models/block/{{}}_{half}_{side}{opened}.json' for half in ('top', 'bottom') for side in ('left', 'right') for opened in ('', '_open')))
        shaped(block, 1, ['D', 'P'], D=f'minecraft:{dyes[color]}_dye', P=f'{ID}:puerta_tallada')
        tag('wooden_doors', block)
        tag('mineable/axe', block)
        name(block, f'Puerta colonial {color}', f'{english[color]} Colonial Door')

    for color in ('madera', 'azul', 'verde', 'roja'):
        block = f'ventana_{color}'
        window(color)
        window_model(color, False)
        window_model(color, True)
        facing_variants(block, True)
        item(block)
        drops_itself(block)
        tag('mineable/axe', block)
        if color == 'madera':
            shaped(block, 3, ['PSP', 'TST', 'PSP'], P='#minecraft:planks', S='minecraft:stick', T='#minecraft:wooden_trapdoors')
            name(block, 'Ventana colonial', 'Colonial Window')
        else:
            shaped(block, 1, ['D', 'V'], D=f'minecraft:{dyes[color]}_dye', V=f'{ID}:ventana_madera')
            name(block, f'Ventana colonial {color}', f'{english[color]} Colonial Window')

    planter()
    for plant, petal, heart, flower, es, en in (
            ('geranios', (206, 44, 52), (250, 150, 120), 'minecraft:poppy', 'Maceta de geranios', 'Geranium Flower Box'),
            ('novios', (226, 116, 164), (255, 214, 226), 'minecraft:pink_tulip', 'Maceta de novios', 'Pink Geranium Flower Box'),
            ('margaritas', (240, 238, 226), (240, 190, 50), 'minecraft:oxeye_daisy', 'Maceta de margaritas', 'Daisy Flower Box')):
        block = f'maceta_{plant}'
        flowers(plant, petal, heart)
        planter_model(plant)
        facing_variants(block, False)
        item(block)
        drops_itself(block)
        tag('mineable/pickaxe', block)
        shaped(block, 2, ['FFF', 'BDB', ' B '], F=flower, B='minecraft:brick', D='minecraft:dirt')
        name(block, es, en)

    for kind, (paint, extra, es, en, art) in SIGNS.items():
        block = f'letrero_{kind}'
        sign(kind, paint, art)
        facing_variants(block, False)
        item(block)
        drops_itself(block)
        tag('mineable/axe', block)
        shaped(block, 2, ['NNN', 'PXP', 'PPP'], N='minecraft:iron_nugget', P='#minecraft:planks', X=extra)
        name(block, es, en)

    for color, paint in (('', (150, 154, 160)), ('azul', COLORS['azul']), ('verde', COLORS['verde']), ('roja', COLORS['roja'])):
        block = 'cortina_metalica' + ('_' + color if color else '')
        shutter(block, paint)
        item(block, f'block/{block}_top')
        drops_itself(block)
        tag('mineable/pickaxe', block)
        if color:
            shaped(block, 1, ['D', 'C'], D=f'minecraft:{dyes[color]}_dye', C=f'{ID}:cortina_metalica')
            name(block, f'Cortina metálica {color}', f'{english[color]} Rolling Shutter')
        else:
            shaped(block, 6, ['NIN', 'NIN', 'NRN'], N='minecraft:iron_nugget', I='minecraft:iron_ingot', R='minecraft:redstone')
            name(block, 'Cortina metálica', 'Rolling Shutter')

    tag('stairs', 'teja_barro_stairs', 'adoquin_colonial_stairs')
    tag('slabs', 'teja_barro_slab', 'adoquin_colonial_slab')
    for key, blocks in TAGS.items():
        path = f'{RES}data/minecraft/tags/block/{key}.json'
        values = load(path)['values'] if os.path.exists(path) else []
        dump(path, {'replace': False, 'values': values + [b for b in blocks if b not in values]})
    for lang in ('en_us', 'es_co', 'es_es', 'es_ar', 'es_mx'):
        path = f'{ASSETS}lang/{lang}.json'
        texts = load(path)
        texts.update({f'block.{ID}.{b}': pair[lang == 'en_us'] for b, pair in NAMES.items()})
        dump(path, texts)
    print(len(NAMES), 'bloques:', ' '.join(NAMES))


if __name__ == '__main__':
    build()
