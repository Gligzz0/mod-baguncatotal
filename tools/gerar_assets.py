#!/usr/bin/env python3
"""Gera texturas (pixel art), modelos, receitas, loot tables e traduções do mod.
Rode na raiz do projeto:  python3 tools/gerar_assets.py   (precisa do Pillow)"""
import json, math, os, random
from PIL import Image

NS = "bagunca_total"
RES = "src/main/resources"
ASSETS = f"{RES}/assets/{NS}"
DATA = f"{RES}/data/{NS}"


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)


# ---------------------------------------------------------------- pixel art
def hexc(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(im, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), c)


def shade(c, f):
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))),
            max(0, min(255, int(c[2] * f))), c[3])


def outline(im, col):
    src = im.copy()
    for y in range(16):
        for x in range(16):
            if src.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and src.getpixel((nx, ny))[3] > 0:
                        im.putpixel((x, y), col)
                        break


def disc(im, cx, cy, r, base):
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if d <= r:
                light = (-(x - cx) - (y - cy)) / (r * 2.0)  # luz vindo de cima-esquerda
                put(im, x, y, shade(base, 1.0 + light * 0.45))


def tex_wand():
    im = new()
    wood, wood_l = hexc("8A5A2B"), hexc("B07A3F")
    for i in range(0, 10):
        x, y = 2 + i, 14 - i
        put(im, x, y, wood)
        put(im, x + 1, y, wood_l)
    disc(im, 11.5, 4.5, 2.7, hexc("E040FB"))
    put(im, 10, 3, hexc("FFFFFF"))
    for (x, y, c) in [(14, 1, "FFFFFF"), (8, 2, "FFE45C"), (15, 6, "FFE45C"),
                      (11, 0, "FFFFFF"), (14, 8, "FFFFFF"), (7, 5, "FFE45C")]:
        put(im, x, y, hexc(c))
    outline(im, hexc("2A1038"))
    return im


def tex_pao():
    im = new()
    disc(im, 7.5, 8.0, 5.8, hexc("E9B04B"))
    for (x, y) in [(5, 6), (9, 5), (10, 9), (6, 10), (8, 8), (4, 9), (10, 6)]:
        put(im, x, y, hexc("C98524"))
        put(im, x + 1, y, hexc("FFD98A"))
    outline(im, hexc("7A4A12"))
    return im


def tex_brigadeiro():
    im = new()
    cup = hexc("E05A47")
    for y in range(10, 14):
        inset = (y - 10) // 2
        for x in range(3 + inset, 13 - inset):
            c = cup if (x % 2 == 0) else shade(cup, 1.2)
            put(im, x, y, c)
    disc(im, 7.5, 7.0, 4.8, hexc("4A2511"))
    rnd = random.Random(7)
    for (x, y) in [(5, 5), (8, 4), (10, 6), (6, 8), (9, 9), (7, 6), (11, 8), (4, 7)]:
        put(im, x, y, hexc(rnd.choice(["FFFFFF", "FFB3D9", "FFE45C", "8FD3FF"])))
    outline(im, hexc("1E0E06"))
    return im


def tex_coxinha():
    im = new()
    base = hexc("E3A642")
    for y in range(2, 14):
        t = (y - 2) / 11.0
        w = 0.8 + 5.4 * (t ** 0.8)
        if t > 0.85:
            w *= math.sqrt(max(0.0, 1 - ((t - 0.85) / 0.15) ** 2))
        cx = 7.5 + (0.4 if y > 7 else 0)
        for x in range(16):
            if abs(x - cx) <= w:
                light = (-(x - cx) / 6.0) * 0.4 - t * 0.15
                put(im, x, y, shade(base, 1.1 + light))
    for (x, y) in [(6, 7), (9, 9), (7, 11), (10, 11), (5, 10), (8, 6)]:
        put(im, x, y, hexc("B97A22"))
    put(im, 7, 3, hexc("F3C46A"))
    outline(im, hexc("8A5513"))
    return im


def tex_confete():
    im = new()
    cols = [hexc("FF4F9A"), hexc("FFD93B"), hexc("3BC8FF")]
    for y in range(16):
        for x in range(16):
            u = ((x - 1) + (14 - y)) / math.sqrt(2)
            v = ((x - 1) - (14 - y)) / math.sqrt(2)
            if 0 <= u <= 12 and abs(v) <= 4.4 * (1 - u / 13.0):
                put(im, x, y, cols[int(u) // 2 % 3])
    rnd = random.Random(3)
    for (x, y) in [(10, 3), (12, 5), (13, 2), (9, 6), (14, 7), (11, 1), (8, 4), (13, 9), (6, 2)]:
        put(im, x, y, hexc(rnd.choice(["FF4F9A", "FFD93B", "3BC8FF", "7CFF6B", "FFFFFF"])))
    outline(im, hexc("3B1A4A"))
    return im


def tex_pena():
    im = new()
    for y in range(16):
        for x in range(16):
            u = ((x - 1) + (14 - y)) / math.sqrt(2)
            v = ((x - 1) - (14 - y)) / math.sqrt(2)
            if 0 <= u <= 18:
                half = 3.4 * (math.sin(math.pi * u / 18.0) ** 0.6)
                if abs(v) <= half:
                    c = hexc("EAF6FF") if v < 0 else hexc("BFE0FA")
                    if abs(v) < 0.6:
                        c = hexc("6A8BAA")
                    put(im, x, y, c)
    outline(im, hexc("3C5470"))
    return im


def tex_bilhete():
    im = new()
    gold, edge = hexc("F5C842"), hexc("B8860B")
    for y in range(4, 12):
        for x in range(1, 15):
            put(im, x, y, gold if (x + y) % 5 else hexc("FFE17A"))
    for (x, y) in [(1, 7), (1, 8), (14, 7), (14, 8), (2, 7), (2, 8), (13, 7), (13, 8)]:
        put(im, x, y, (0, 0, 0, 0))  # picotes laterais
    for x in range(4, 12, 2):
        put(im, x, 5, edge)
        put(im, x, 10, edge)
    for (x, y) in [(7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8), (6, 9), (9, 9)]:
        put(im, x, y, hexc("D63A3A"))  # estrela
    outline(im, edge)
    return im


def tex_nariz():
    im = new()
    disc(im, 7.5, 8.0, 5.0, hexc("E8262B"))
    for (x, y) in [(5, 5), (6, 5), (5, 6)]:
        put(im, x, y, hexc("FFFFFF"))
    outline(im, hexc("5A0A0C"))
    for x in list(range(0, 3)) + list(range(13, 16)):
        put(im, x, 8, hexc("2B2B2B"))  # elástico
    return im


def tex_gelatina():
    im = Image.new("RGBA", (16, 16), hexc("FF7AB8"))
    rnd = random.Random(11)
    for y in range(16):
        for x in range(16):
            if rnd.random() < 0.18:
                put(im, x, y, hexc("FF8DC4"))
            elif rnd.random() < 0.10:
                put(im, x, y, hexc("F25AA4"))
            if x in (0, 15) or y in (0, 15):
                put(im, x, y, hexc("D94A8C"))
    for x in range(2, 6):
        put(im, x, 2, hexc("FFD6EA"))
    put(im, 2, 3, hexc("FFD6EA"))
    for ex in (4, 10):  # olhos
        for dy in range(3):
            put(im, ex, 5 + dy, hexc("2B0A1A"))
            put(im, ex + 1, 5 + dy, hexc("2B0A1A"))
        put(im, ex, 5, hexc("FFFFFF"))
    for (x, y) in [(4, 10), (5, 11), (6, 11), (7, 11), (8, 11), (9, 11), (10, 11), (11, 10)]:  # sorriso
        put(im, x, y, hexc("2B0A1A"))
    return im


def tex_caixa():
    im = Image.new("RGBA", (16, 16), hexc("F5C842"))
    for y in range(16):
        for x in range(16):
            if y % 4 == 3:
                put(im, x, y, hexc("D9A521"))
            if x in (0, 1, 14, 15) or y in (0, 1, 14, 15):
                put(im, x, y, hexc("8A5A12"))
    for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        put(im, x, y, hexc("FFF3B0"))
    glyph = [".###.", "#...#", "....#", "..##.", "..#..", ".....", "..#.."]
    for gy, row in enumerate(glyph):
        for gx, ch in enumerate(row):
            if ch == "#":
                put(im, 6 + gx, 4 + gy + 1, hexc("FFFFFF"))  # sombra
                put(im, 5 + gx, 4 + gy, hexc("7B2FF7"))
    return im


def tex_disco():
    frames = 8
    strip = Image.new("RGBA", (16, 16 * frames), (0, 0, 0, 255))
    palette = [hexc(c) for c in ["FF3B3B", "FF9A3B", "FFE63B", "5BFF3B", "3BFFD9", "3B8CFF", "8A3BFF", "FF3BD9"]]
    for f in range(frames):
        for cy in range(4):
            for cx in range(4):
                col = palette[(cx + cy + f) % len(palette)]
                for y in range(4):
                    for x in range(4):
                        px, py = cx * 4 + x, f * 16 + cy * 4 + y
                        c = col
                        if x == 0 or y == 0:
                            c = shade(col, 0.7)
                        if x == 2 and y == 2:
                            c = shade(col, 1.35)
                        strip.putpixel((px, py), c)
    return strip


# ---------------------------------------------------------------- escrita
def save(im, rel):
    path = f"{ASSETS}/textures/{rel}.png"
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)


items = {  # nome: (função de textura, modelo pai)
    "varinha_do_caos": (tex_wand, "minecraft:item/handheld"),
    "pao_de_queijo": (tex_pao, "minecraft:item/generated"),
    "brigadeiro": (tex_brigadeiro, "minecraft:item/generated"),
    "coxinha": (tex_coxinha, "minecraft:item/generated"),
    "bomba_de_confete": (tex_confete, "minecraft:item/generated"),
    "pena_planadora": (tex_pena, "minecraft:item/generated"),
    "bilhete_dourado": (tex_bilhete, "minecraft:item/generated"),
    "nariz_de_palhaco": (tex_nariz, "minecraft:item/generated"),
}
for name, (fn, parent) in items.items():
    save(fn(), f"item/{name}")
    write_json(f"{ASSETS}/models/item/{name}.json", {"parent": parent, "textures": {"layer0": f"{NS}:item/{name}"}})
    write_json(f"{ASSETS}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}})

blocks = {"gelatina_pula_pula": tex_gelatina, "caixa_misteriosa": tex_caixa, "bloco_disco": tex_disco}
for name, fn in blocks.items():
    save(fn(), f"block/{name}")
    write_json(f"{ASSETS}/models/block/{name}.json",
               {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{name}"}})
    write_json(f"{ASSETS}/blockstates/{name}.json", {"variants": {"": {"model": f"{NS}:block/{name}"}}})
    write_json(f"{ASSETS}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{name}"}})
write_json(f"{ASSETS}/textures/block/bloco_disco.png.mcmeta", {"animation": {"frametime": 6}})

# loot tables
def self_drop(name):
    return {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{name}",
            "pools": [{"rolls": 1, "bonus_rolls": 0,
                       "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]}

write_json(f"{DATA}/loot_table/blocks/gelatina_pula_pula.json", self_drop("gelatina_pula_pula"))
write_json(f"{DATA}/loot_table/blocks/bloco_disco.json", self_drop("bloco_disco"))
# a caixa misteriosa não dropa nada por loot table (o efeito é feito por código)
write_json(f"{DATA}/loot_table/blocks/caixa_misteriosa.json", {"type": "minecraft:block", "pools": []})

# receitas
def shaped(name, pattern, key, result, count=1):
    write_json(f"{DATA}/recipe/{name}.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"id": f"{NS}:{result}", "count": count}})

def shapeless(name, ingredients, result, count=1):
    write_json(f"{DATA}/recipe/{name}.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
        "result": {"id": f"{NS}:{result}", "count": count}})

shaped("gelatina_pula_pula", ["SS", "SS"], {"S": "minecraft:slime_ball"}, "gelatina_pula_pula", 2)
shaped("varinha_do_caos", [" AE", " BA", "B  "],
       {"A": "minecraft:amethyst_shard", "E": "minecraft:ender_pearl", "B": "minecraft:blaze_rod"}, "varinha_do_caos")
shaped("caixa_misteriosa", ["NNN", "NCN", "NNN"],
       {"N": "minecraft:gold_nugget", "C": "minecraft:chest"}, "caixa_misteriosa")
shaped("bloco_disco", ["RGB", "GLG", "BGR"],
       {"R": "minecraft:red_dye", "G": "minecraft:lime_dye", "B": "minecraft:blue_dye", "L": "minecraft:redstone_lamp"},
       "bloco_disco", 2)
shapeless("pao_de_queijo", ["minecraft:wheat", "minecraft:egg", "minecraft:milk_bucket"], "pao_de_queijo", 3)
shapeless("brigadeiro", ["minecraft:cocoa_beans", "minecraft:sugar", "minecraft:milk_bucket"], "brigadeiro", 3)
shapeless("coxinha", ["minecraft:cooked_chicken", "minecraft:wheat", "minecraft:wheat"], "coxinha", 2)
shapeless("bomba_de_confete", ["minecraft:gunpowder", "minecraft:paper", "minecraft:red_dye",
                               "minecraft:blue_dye", "minecraft:yellow_dye"], "bomba_de_confete", 2)
shapeless("pena_planadora", ["minecraft:feather", "minecraft:feather", "minecraft:phantom_membrane"], "pena_planadora")

shapeless("bilhete_dourado", ["minecraft:gold_ingot", "minecraft:paper", f"{NS}:bloco_disco"], "bilhete_dourado")
shaped("nariz_de_palhaco", ["RRR", "RDR", "RRR"], {"R": "minecraft:red_dye", "D": "minecraft:diamond"}, "nariz_de_palhaco")

# dimensão: Reino da Festa (mundo plano com piso de bloco disco)
write_json(f"{DATA}/dimension/reino_da_festa.json", {
    "type": "minecraft:overworld",
    "generator": {"type": "minecraft:flat", "settings": {
        "biome": "minecraft:cherry_grove", "features": False, "lakes": False,
        "structure_overrides": [],
        "layers": [{"block": "minecraft:bedrock", "height": 1},
                   {"block": "minecraft:pink_concrete", "height": 3},
                   {"block": f"{NS}:bloco_disco", "height": 1}]}}})

# traduções
wand_pt = ["Raio no alvo!", "Chuva de galinhas!", "Hora de voar!", "Tudo ficou leve e brilhante!",
           "Fofurização! Hora dos bebês!", "Festa de confete!", "Presente surpresa!", "Teletransporte!",
           "Explosão fofa!"]
wand_en = ["Lightning strike!", "Chicken rain!", "Time to fly!", "Everything is floating and glowing!",
           "Cuteness overload! Baby time!", "Confetti party!", "Surprise gift!", "Teleport!", "Cute explosion!"]
box_pt = ["Jackpot de diamantes!", "Festa de bolo!", "Chuva de galinhas!", "Cuidado, raio!", "Corre, é TNT!",
          "Porquinhos brilhantes e velozes!", "Vacas voadoras!", "Chuva de XP!", "Maçã dourada encantada!",
          "Ovelhas arco-íris!", "Mais caixas misteriosas!", "Confete para todo mundo!"]
box_en = ["Diamond jackpot!", "Cake party!", "Chicken rain!", "Watch out, lightning!", "Run, it's TNT!",
          "Glowing speedy piggies!", "Flying cows!", "XP rain!", "Enchanted golden apple!", "Rainbow sheep!",
          "More mystery boxes!", "Confetti for everyone!"]

extra_pt = {
    f"msg.{NS}.boss.summon": "O Rei Palhaço chegou na festa!",
    f"msg.{NS}.boss.phase2": "O Rei Palhaço ficou furioso! Fase 2!",
    f"msg.{NS}.boss.death": "O Rei Palhaço foi derrotado! A festa é sua!",
    f"msg.{NS}.boss.peaceful": "O Rei Palhaço não aparece no modo Pacífico.",
    f"msg.{NS}.realm.enter": "Bem-vindo ao Reino da Festa!",
    f"msg.{NS}.realm.exit": "De volta ao mundo normal.",
    f"msg.{NS}.realm.missing": "O Reino da Festa não foi encontrado neste mundo.",
}
extra_en = {
    f"msg.{NS}.boss.summon": "The Clown King has joined the party!",
    f"msg.{NS}.boss.phase2": "The Clown King is furious! Phase 2!",
    f"msg.{NS}.boss.death": "The Clown King is defeated! The party is yours!",
    f"msg.{NS}.boss.peaceful": "The Clown King will not appear on Peaceful.",
    f"msg.{NS}.realm.enter": "Welcome to the Party Realm!",
    f"msg.{NS}.realm.exit": "Back in the normal world.",
    f"msg.{NS}.realm.missing": "The Party Realm was not found in this world.",
}

def lang(names, tab, wand, box, extra):
    d = {
        f"item.{NS}.varinha_do_caos": names[0], f"item.{NS}.pao_de_queijo": names[1],
        f"item.{NS}.brigadeiro": names[2], f"item.{NS}.coxinha": names[3],
        f"item.{NS}.bomba_de_confete": names[4], f"item.{NS}.pena_planadora": names[5],
        f"block.{NS}.gelatina_pula_pula": names[6], f"block.{NS}.caixa_misteriosa": names[7],
        f"block.{NS}.bloco_disco": names[8], f"itemGroup.{NS}": tab,
        f"item.{NS}.bilhete_dourado": names[9], f"item.{NS}.nariz_de_palhaco": names[10],
        f"entity.{NS}.rei_palhaco": names[11]}
    d.update(extra)
    for i, t in enumerate(wand):
        d[f"msg.{NS}.wand.{i}"] = t
    for i, t in enumerate(box):
        d[f"msg.{NS}.box.{i}"] = t
    return d

write_json(f"{ASSETS}/lang/pt_br.json", lang(
    ["Varinha do Caos", "Pão de Queijo", "Brigadeiro", "Coxinha", "Bomba de Confete", "Pena Planadora",
     "Gelatina Pula-Pula", "Caixa Misteriosa", "Bloco Disco", "Bilhete Dourado", "Nariz de Palhaço", "Rei Palhaço"],
    "Bagunça Total", wand_pt, box_pt, extra_pt))
write_json(f"{ASSETS}/lang/en_us.json", lang(
    ["Chaos Wand", "Cheese Bread", "Brigadeiro", "Coxinha", "Confetti Bomb", "Gliding Feather",
     "Bouncy Jelly", "Mystery Box", "Disco Block", "Golden Ticket", "Clown Nose", "Clown King"],
    "Total Mayhem", wand_en, box_en, extra_en))

# ícone do mod (128x128)
icon = Image.new("RGBA", (128, 128))
for y in range(128):
    for x in range(128):
        t = (x + y) / 254.0
        icon.putpixel((x, y), (int(70 + 120 * t), int(30 + 40 * t), int(140 + 90 * (1 - t)), 255))
rnd = random.Random(5)
for _ in range(60):
    x, y = rnd.randrange(2, 126), rnd.randrange(2, 126)
    c = hexc(rnd.choice(["FF4F9A", "FFD93B", "3BC8FF", "7CFF6B", "FFFFFF"]))
    for dx in range(3):
        for dy in range(2):
            icon.putpixel((x + dx, y + dy), c)
wand = tex_wand().resize((112, 112), Image.NEAREST)
icon.alpha_composite(wand, (8, 8))
os.makedirs(ASSETS, exist_ok=True)
icon.save(f"{ASSETS}/icon.png")
print("Assets gerados!")
